package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserPreferences
import com.example.data.model.AnalyticsFilterMode
import com.example.data.model.Subject
import com.example.data.model.formatPct
import com.example.ui.analytics.AnalyticsSnapshot
import com.example.ui.analytics.AreaBreakdown
import com.example.ui.components.ChartSeries
import com.example.ui.components.TrendLineChartCard
import com.example.ui.components.TrendPill
import com.example.ui.components.subjectColor
import com.example.ui.theme.LocalSubjectPalette
import com.example.ui.theme.NumericScoreMedium
import com.example.ui.theme.NumericScoreSmall

@Composable
fun AnalyticsScreen(
    snapshot: AnalyticsSnapshot,
    prefs: UserPreferences,
    filterMode: AnalyticsFilterMode,
    selectedTeacher: String?,
    availableTeachers: List<String>,
    onFilterModeChange: (AnalyticsFilterMode) -> Unit,
    onTeacherSelect: (String?) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val palette = LocalSubjectPalette.current
    var showTeacherMenu by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Comparison Filter Bar
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AnalyticsFilterMode.entries.forEach { mode ->
                            FilterChip(
                                selected = filterMode == mode,
                                onClick = {
                                    onFilterModeChange(mode)
                                    if (mode == AnalyticsFilterMode.PAST_PAPERS) {
                                        onTeacherSelect(null)
                                    }
                                },
                                label = { Text(mode.label) },
                                modifier = Modifier.testTag("analytics_filter_${mode.name.lowercase()}"),
                            )
                        }

                        if (availableTeachers.isNotEmpty() && filterMode != AnalyticsFilterMode.PAST_PAPERS) {
                            Box {
                                FilterChip(
                                    selected = selectedTeacher != null,
                                    onClick = { showTeacherMenu = true },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Person,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    },
                                    trailingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.ArrowDropDown,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    },
                                    label = { Text(selectedTeacher ?: "Teacher") },
                                    modifier = Modifier.testTag("analytics_teacher_dropdown"),
                                )
                                DropdownMenu(
                                    expanded = showTeacherMenu,
                                    onDismissRequest = { showTeacherMenu = false },
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("All teachers") },
                                        onClick = {
                                            onTeacherSelect(null)
                                            showTeacherMenu = false
                                        },
                                    )
                                    availableTeachers.forEach { teacher ->
                                        DropdownMenuItem(
                                            text = { Text(teacher) },
                                            onClick = {
                                                onTeacherSelect(teacher)
                                                if (filterMode == AnalyticsFilterMode.ALL) {
                                                    onFilterModeChange(AnalyticsFilterMode.TEACHER_PAPERS)
                                                }
                                                showTeacherMenu = false
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Text(
                        text = "Showing ${snapshot.filteredCount} paper${if (snapshot.filteredCount == 1) "" else "s"} · Tap any point on a graph for details",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (snapshot.filteredCount == 0) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, palette.subtleBorder, MaterialTheme.shapes.large),
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ShowChart,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(44.dp),
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No matching data yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Try switching the filter or log a new exam paper to see trends and weak areas.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                // Weakness Finder Spotlight Card
                if (snapshot.insights.isNotEmpty()) {
                    item {
                        WeaknessSpotlightCard(
                            weakest = snapshot.weakestArea,
                            insights = snapshot.insights,
                        )
                    }
                }

                // 1. Overall 3-Subject Comparison Trend Graph
                item {
                    TrendLineChartCard(
                        title = "Overall Subject Progression",
                        subtitle = "Physics, Chemistry & Combined Maths total %",
                        seriesList = listOf(
                            ChartSeries("Physics", palette.physics, snapshot.physicsSeries, fillArea = false),
                            ChartSeries("Chemistry", palette.chemistry, snapshot.chemistrySeries, fillArea = false),
                            ChartSeries("Combined Maths", palette.maths, snapshot.mathsSeries, fillArea = false),
                        ),
                        targetScore = prefs.targetOverall,
                    )
                }

                // 2. Physics MCQ vs Essay Trend Graph
                item {
                    TrendLineChartCard(
                        title = "Physics: MCQ vs Essay",
                        subtitle = "Normalized percentage per component",
                        seriesList = listOf(
                            ChartSeries("MCQ", palette.physics, snapshot.physicsMcqSeries, fillArea = true),
                            ChartSeries("Essay", palette.essayAccent, snapshot.physicsEssaySeries, fillArea = false),
                        ),
                        targetScore = prefs.targetPhysics,
                    )
                }

                // 3. Chemistry MCQ vs Essay Trend Graph
                item {
                    TrendLineChartCard(
                        title = "Chemistry: MCQ vs Essay",
                        subtitle = "Normalized percentage per component",
                        seriesList = listOf(
                            ChartSeries("MCQ", palette.chemistry, snapshot.chemistryMcqSeries, fillArea = true),
                            ChartSeries("Essay", palette.essayAccent, snapshot.chemistryEssaySeries, fillArea = false),
                        ),
                        targetScore = prefs.targetChemistry,
                    )
                }

                // 4. Combined Maths Pure vs Applied Trend Graph
                item {
                    TrendLineChartCard(
                        title = "Combined Maths: Pure vs Applied",
                        subtitle = "Separate progression for each Maths paper",
                        seriesList = listOf(
                            ChartSeries("Pure Maths", palette.maths, snapshot.pureMathsSeries, fillArea = true),
                            ChartSeries("Applied Maths", palette.applied, snapshot.appliedMathsSeries, fillArea = false),
                        ),
                        targetScore = prefs.targetMaths,
                    )
                }

                // Weakness Tracker Detailed Section List
                if (snapshot.areaBreakdowns.isNotEmpty()) {
                    item {
                        Column(modifier = Modifier.padding(top = 6.dp)) {
                            Text(
                                text = "Weakness Tracker Breakdown",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = "Ranked from lowest average to highest",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    items(snapshot.areaBreakdowns, key = { it.key }) { breakdown ->
                        AreaBreakdownCard(
                            breakdown = breakdown,
                            isWeakest = breakdown.key == snapshot.weakestArea?.key,
                            targetScore = prefs.targetFor(breakdown.subject),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeaknessSpotlightCard(
    weakest: AreaBreakdown?,
    insights: List<String>,
) {
    val palette = LocalSubjectPalette.current
    val highlight = palette.applied

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, highlight.copy(alpha = 0.35f), MaterialTheme.shapes.large),
        shape = MaterialTheme.shapes.large,
        color = highlight.copy(alpha = if (palette.isDark) 0.12f else 0.08f),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(highlight.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = "Weakness finder",
                        tint = highlight,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Column {
                    Text(
                        text = "Weakness Finder",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (weakest != null) {
                        Text(
                            text = "Focus next: ${weakest.label} (${weakest.average.formatPct()})",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = highlight,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                insights.forEach { msg ->
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(15.dp),
                        )
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AreaBreakdownCard(
    breakdown: AreaBreakdown,
    isWeakest: Boolean,
    targetScore: Double,
) {
    val palette = LocalSubjectPalette.current
    val accent = when {
        breakdown.key == "mat_applied" -> palette.applied
        breakdown.key.endsWith("_essay") -> palette.essayAccent
        else -> subjectColor(breakdown.subject)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (isWeakest) palette.applied.copy(alpha = 0.45f) else palette.subtleBorder,
                shape = MaterialTheme.shapes.medium,
            ),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(accent)
                    )
                    Text(
                        text = breakdown.label,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (isWeakest) {
                        Surface(
                            shape = CircleShape,
                            color = palette.applied.copy(alpha = 0.14f),
                        ) {
                            Text(
                                text = "Lowest",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = palette.applied,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Text(
                    text = breakdown.average.formatPct(),
                    style = NumericScoreMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold),
                    color = accent,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { (breakdown.average / 100.0).coerceIn(0.0, 1.0).toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = accent,
                trackColor = accent.copy(alpha = 0.14f),
                strokeCap = StrokeCap.Round,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = "High ${breakdown.highest.formatPct()}",
                        style = NumericScoreSmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "${breakdown.count} paper${if (breakdown.count == 1) "" else "s"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    val gap = breakdown.average - targetScore
                    Text(
                        text = if (gap >= 0) "Goal met" else "${(-gap).formatPct()} to goal",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (gap >= 0) palette.gradeA else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                val sign = if (breakdown.trendDelta >= 0) "+" else ""
                val trendText = if (breakdown.count >= 2) "$sign${breakdown.trendDelta.formatPct()}" else "Need 2+"
                TrendPill(trend = breakdown.trend, deltaText = trendText)
            }
        }
    }
}
