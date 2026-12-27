package com.example.ui.analytics

import com.example.data.model.ALGrade
import com.example.data.model.AnalyticsFilterMode
import com.example.data.model.DateUtils
import com.example.data.model.MathsSection
import com.example.data.model.PaperCategory
import com.example.data.model.PaperEntry
import com.example.data.model.Subject
import com.example.data.model.TrendDirection
import com.example.data.model.formatPct
import kotlin.math.abs

data class ChartPoint(
    val dateIso: String,
    val label: String,
    val value: Double,
    val title: String,
    val source: String,
)

data class SubjectSummary(
    val subject: Subject,
    val count: Int,
    val average: Double?,
    val highest: Double?,
    val latest: Double?,
    val deltaVsPrevious: Double?,
    val trend: TrendDirection,
    val grade: ALGrade?,
    val sparkline: List<Double>,
    val subLeftLabel: String,
    val subLeftAvg: Double?,
    val subRightLabel: String,
    val subRightAvg: Double?,
)

data class AreaBreakdown(
    val key: String,
    val label: String,
    val subject: Subject,
    val count: Int,
    val average: Double,
    val highest: Double,
    val lowest: Double,
    val trend: TrendDirection,
    val trendDelta: Double,
)

data class HeatmapDay(
    val dateIso: String,
    val count: Int,
    val avgPct: Double?,
)

data class DashboardStats(
    val totalPapers: Int,
    val overallAverage: Double?,
    val overallGrade: ALGrade?,
    val currentStreakDays: Int,
    val longestStreakDays: Int,
    val totalMinutes: Int,
    val papersLast7Days: Int,
    val subjectSummaries: List<SubjectSummary>,
    val recentPapers: List<PaperEntry>,
    val heatmapWeeks: List<List<HeatmapDay>>,
)

data class AnalyticsSnapshot(
    val filteredCount: Int,
    val physicsSeries: List<ChartPoint>,
    val chemistrySeries: List<ChartPoint>,
    val mathsSeries: List<ChartPoint>,
    val physicsMcqSeries: List<ChartPoint>,
    val physicsEssaySeries: List<ChartPoint>,
    val chemistryMcqSeries: List<ChartPoint>,
    val chemistryEssaySeries: List<ChartPoint>,
    val pureMathsSeries: List<ChartPoint>,
    val appliedMathsSeries: List<ChartPoint>,
    val areaBreakdowns: List<AreaBreakdown>,
    val weakestArea: AreaBreakdown?,
    val insights: List<String>,
)

object AnalyticsEngine {

    fun filterPapers(
        papers: List<PaperEntry>,
        mode: AnalyticsFilterMode,
        teacherName: String?,
    ): List<PaperEntry> {
        return papers.filter { p ->
            when (mode) {
                AnalyticsFilterMode.ALL -> {
                    if (!teacherName.isNullOrBlank()) {
                        p.teacherName.equals(teacherName, ignoreCase = true)
                    } else true
                }
                AnalyticsFilterMode.PAST_PAPERS -> p.categoryEnum == PaperCategory.PAST_PAPER
                AnalyticsFilterMode.TEACHER_PAPERS -> {
                    if (p.categoryEnum != PaperCategory.TEACHER_PAPER) false
                    else if (!teacherName.isNullOrBlank()) {
                        p.teacherName.equals(teacherName, ignoreCase = true)
                    } else true
                }
            }
        }
    }

    fun computeDashboard(papers: List<PaperEntry>): DashboardStats {
        val sortedDesc = papers.sortedWith(
            compareByDescending<PaperEntry> { it.dateIso }.thenByDescending { it.createdAtMillis }
        )
        val sortedAsc = papers.sortedWith(
            compareBy<PaperEntry> { it.dateIso }.thenBy { it.createdAtMillis }
        )

        val validScores = papers.map { it.totalPercentage }
        val overallAvg = validScores.takeIf { it.isNotEmpty() }?.average()
        val overallGrade = overallAvg?.let { ALGrade.fromPercentage(it) }

        val today = DateUtils.todayIso()
        val sevenDaysAgo = DateUtils.addDays(today, -6)
        val papersLast7 = papers.count { it.dateIso in sevenDaysAgo..today }
        val totalMinutes = papers.sumOf { it.durationMinutes ?: 0 }

        val uniqueDatesDesc = papers.map { it.dateIso }.toSet().sortedDescending()
        val (currentStreak, longestStreak) = computeStreaks(uniqueDatesDesc, today)

        val summaries = Subject.entries.map { subject ->
            val subAsc = sortedAsc.filter { it.subjectEnum == subject }
            val scores = subAsc.map { it.totalPercentage }
            val avg = scores.takeIf { it.isNotEmpty() }?.average()
            val highest = scores.maxOrNull()
            val latest = scores.lastOrNull()
            val delta = if (scores.size >= 2) scores.last() - scores[scores.size - 2] else null
            val (trend, _) = computeTrend(scores)

            val (leftLabel, leftAvg, rightLabel, rightAvg) = if (subject.hasMcqEssay) {
                val mcqAvg = subAsc.mapNotNull { it.mcqPercentage }.takeIf { it.isNotEmpty() }?.average()
                val essayAvg = subAsc.mapNotNull { it.essayPercentage }.takeIf { it.isNotEmpty() }?.average()
                Quad("MCQ", mcqAvg, "Essay", essayAvg)
            } else {
                val pureAvg = subAsc.filter { it.mathsSectionEnum == MathsSection.PURE }
                    .map { it.totalPercentage }.takeIf { it.isNotEmpty() }?.average()
                val appAvg = subAsc.filter { it.mathsSectionEnum == MathsSection.APPLIED }
                    .map { it.totalPercentage }.takeIf { it.isNotEmpty() }?.average()
                Quad("Pure", pureAvg, "Applied", appAvg)
            }

            SubjectSummary(
                subject = subject,
                count = subAsc.size,
                average = avg,
                highest = highest,
                latest = latest,
                deltaVsPrevious = delta,
                trend = trend,
                grade = avg?.let { ALGrade.fromPercentage(it) },
                sparkline = scores.takeLast(8),
                subLeftLabel = leftLabel,
                subLeftAvg = leftAvg,
                subRightLabel = rightLabel,
                subRightAvg = rightAvg,
            )
        }

        val heatmapWeeks = buildHeatmapWeeks(papers, today, weeks = 12)

        return DashboardStats(
            totalPapers = papers.size,
            overallAverage = overallAvg,
            overallGrade = overallGrade,
            currentStreakDays = currentStreak,
            longestStreakDays = longestStreak,
            totalMinutes = totalMinutes,
            papersLast7Days = papersLast7,
            subjectSummaries = summaries,
            recentPapers = sortedDesc.take(5),
            heatmapWeeks = heatmapWeeks,
        )
    }

    fun computeAnalytics(
        allPapers: List<PaperEntry>,
        mode: AnalyticsFilterMode,
        teacherName: String?,
    ): AnalyticsSnapshot {
        val filtered = filterPapers(allPapers, mode, teacherName)
            .sortedWith(compareBy<PaperEntry> { it.dateIso }.thenBy { it.createdAtMillis })

        fun toPoints(list: List<PaperEntry>, valueSelector: (PaperEntry) -> Double?): List<ChartPoint> {
            return list.mapNotNull { p ->
                val v = valueSelector(p) ?: return@mapNotNull null
                ChartPoint(
                    dateIso = p.dateIso,
                    label = DateUtils.formatShort(p.dateIso),
                    value = v.coerceIn(0.0, 100.0),
                    title = p.displayTitle,
                    source = p.sourceBadgeText,
                )
            }
        }

        val phy = filtered.filter { it.subjectEnum == Subject.PHYSICS }
        val chm = filtered.filter { it.subjectEnum == Subject.CHEMISTRY }
        val mat = filtered.filter { it.subjectEnum == Subject.COMBINED_MATHS }
        val pure = mat.filter { it.mathsSectionEnum == MathsSection.PURE }
        val applied = mat.filter { it.mathsSectionEnum == MathsSection.APPLIED }

        val phySeries = toPoints(phy) { it.totalPercentage }
        val chmSeries = toPoints(chm) { it.totalPercentage }
        val matSeries = toPoints(mat) { it.totalPercentage }
        val phyMcqSeries = toPoints(phy) { it.mcqPercentage }
        val phyEssaySeries = toPoints(phy) { it.essayPercentage }
        val chmMcqSeries = toPoints(chm) { it.mcqPercentage }
        val chmEssaySeries = toPoints(chm) { it.essayPercentage }
        val pureSeries = toPoints(pure) { it.totalPercentage }
        val appliedSeries = toPoints(applied) { it.totalPercentage }

        fun makeBreakdown(
            key: String,
            label: String,
            subject: Subject,
            values: List<Double>,
        ): AreaBreakdown? {
            if (values.isEmpty()) return null
            val (trend, delta) = computeTrend(values)
            return AreaBreakdown(
                key = key,
                label = label,
                subject = subject,
                count = values.size,
                average = values.average(),
                highest = values.maxOrNull() ?: 0.0,
                lowest = values.minOrNull() ?: 0.0,
                trend = trend,
                trendDelta = delta,
            )
        }

        val breakdowns = listOfNotNull(
            makeBreakdown("phy_mcq", "Physics MCQ", Subject.PHYSICS, phyMcqSeries.map { it.value }),
            makeBreakdown("phy_essay", "Physics Essay", Subject.PHYSICS, phyEssaySeries.map { it.value }),
            makeBreakdown("chm_mcq", "Chemistry MCQ", Subject.CHEMISTRY, chmMcqSeries.map { it.value }),
            makeBreakdown("chm_essay", "Chemistry Essay", Subject.CHEMISTRY, chmEssaySeries.map { it.value }),
            makeBreakdown("mat_pure", "Pure Maths", Subject.COMBINED_MATHS, pureSeries.map { it.value }),
            makeBreakdown("mat_applied", "Applied Maths", Subject.COMBINED_MATHS, appliedSeries.map { it.value }),
        ).sortedBy { it.average }

        val weakest = breakdowns.firstOrNull()

        val insights = buildList {
            if (weakest != null) {
                add("Weakest area: ${weakest.label} (${weakest.average.formatPct()} avg across ${weakest.count} paper${if (weakest.count == 1) "" else "s"}). Prioritize targeted revision here.")
            }
            val pureB = breakdowns.find { it.key == "mat_pure" }
            val appB = breakdowns.find { it.key == "mat_applied" }
            if (pureB != null && appB != null) {
                val diff = pureB.average - appB.average
                if (abs(diff) >= 2.0) {
                    val lower = if (diff > 0) "Applied Maths" else "Pure Maths"
                    val higher = if (diff > 0) "Pure Maths" else "Applied Maths"
                    add("$lower average is ${abs(diff).formatPct()} lower than $higher.")
                }
            }
            val phyM = breakdowns.find { it.key == "phy_mcq" }
            val phyE = breakdowns.find { it.key == "phy_essay" }
            if (phyM != null && phyE != null) {
                val diff = phyM.average - phyE.average
                if (abs(diff) >= 3.0) {
                    val weakerPart = if (diff > 0) "Essay" else "MCQ"
                    val strongerPart = if (diff > 0) "MCQ" else "Essay"
                    add("Physics $weakerPart trails $strongerPart by ${abs(diff).formatPct()}.")
                }
            }
            val chmM = breakdowns.find { it.key == "chm_mcq" }
            val chmE = breakdowns.find { it.key == "chm_essay" }
            if (chmM != null && chmE != null) {
                val diff = chmM.average - chmE.average
                if (abs(diff) >= 3.0) {
                    val weakerPart = if (diff > 0) "Essay" else "MCQ"
                    val strongerPart = if (diff > 0) "MCQ" else "Essay"
                    add("Chemistry $weakerPart trails $strongerPart by ${abs(diff).formatPct()}.")
                }
            }
            val fastestImproving = breakdowns
                .filter { it.trend == TrendDirection.IMPROVING }
                .maxByOrNull { it.trendDelta }
            if (fastestImproving != null && size < 4) {
                add("Best momentum: ${fastestImproving.label} is up +${fastestImproving.trendDelta.formatPct()}.")
            }
        }

        return AnalyticsSnapshot(
            filteredCount = filtered.size,
            physicsSeries = phySeries,
            chemistrySeries = chmSeries,
            mathsSeries = matSeries,
            physicsMcqSeries = phyMcqSeries,
            physicsEssaySeries = phyEssaySeries,
            chemistryMcqSeries = chmMcqSeries,
            chemistryEssaySeries = chmEssaySeries,
            pureMathsSeries = pureSeries,
            appliedMathsSeries = appliedSeries,
            areaBreakdowns = breakdowns,
            weakestArea = weakest,
            insights = insights,
        )
    }

    private fun computeTrend(values: List<Double>): Pair<TrendDirection, Double> {
        if (values.size < 2) return TrendDirection.INSUFFICIENT to 0.0
        val split = values.size / 2
        val olderAvg = values.subList(0, split).average()
        val newerAvg = values.subList(split, values.size).average()
        val delta = newerAvg - olderAvg
        val dir = when {
            delta >= 2.0 -> TrendDirection.IMPROVING
            delta <= -2.0 -> TrendDirection.DECLINING
            else -> TrendDirection.STABLE
        }
        return dir to delta
    }

    private fun computeStreaks(uniqueDatesDesc: List<String>, todayIso: String): Pair<Int, Int> {
        if (uniqueDatesDesc.isEmpty()) return 0 to 0

        val yesterdayIso = DateUtils.addDays(todayIso, -1)
        val current = if (uniqueDatesDesc.first() == todayIso || uniqueDatesDesc.first() == yesterdayIso) {
            var count = 1
            for (i in 0 until uniqueDatesDesc.size - 1) {
                val expectedPrev = DateUtils.addDays(uniqueDatesDesc[i], -1)
                if (uniqueDatesDesc[i + 1] == expectedPrev) count++ else break
            }
            count
        } else 0

        var longest = 1
        var running = 1
        for (i in 0 until uniqueDatesDesc.size - 1) {
            val expectedPrev = DateUtils.addDays(uniqueDatesDesc[i], -1)
            if (uniqueDatesDesc[i + 1] == expectedPrev) {
                running++
                if (running > longest) longest = running
            } else {
                running = 1
            }
        }
        return current to longest
    }

    private fun buildHeatmapWeeks(
        papers: List<PaperEntry>,
        todayIso: String,
        weeks: Int,
    ): List<List<HeatmapDay>> {
        val totalDays = weeks * 7
        val startIso = DateUtils.addDays(todayIso, -(totalDays - 1))
        val byDate = papers.groupBy { it.dateIso }
        val days = (0 until totalDays).map { offset ->
            val iso = DateUtils.addDays(startIso, offset)
            val entries = byDate[iso].orEmpty()
            HeatmapDay(
                dateIso = iso,
                count = entries.size,
                avgPct = entries.takeIf { it.isNotEmpty() }?.map { it.totalPercentage }?.average(),
            )
        }
        return days.chunked(7)
    }

    private data class Quad(
        val firstLabel: String,
        val firstAvg: Double?,
        val secondLabel: String,
        val secondAvg: Double?,
    )
}
