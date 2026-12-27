package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserPreferences
import com.example.data.model.DateUtils
import com.example.data.model.PaperEntry
import com.example.data.model.Subject
import com.example.data.model.formatPct
import com.example.ui.analytics.DashboardStats
import com.example.ui.analytics.SubjectSummary
import com.example.ui.components.ConsistencyHeatmapCard
import com.example.ui.components.FirstLaunchEmptyState
import com.example.ui.components.GradeBadge
import com.example.ui.components.MiniSparkline
import com.example.ui.components.PaperRowCard
import com.example.ui.components.TrendPill
import com.example.ui.components.subjectColor
import com.example.ui.components.subjectContainerColor
import com.example.ui.components.subjectIcon
import com.example.ui.theme.LocalSubjectPalette
import com.example.ui.theme.NumericScoreLarge
import com.example.ui.theme.NumericScoreMedium
import com.example.ui.theme.NumericScoreSmall

@Composable
fun DashboardScreen(
    stats: DashboardStats,
    prefs: UserPreferences,
    onLogPaper: (Subject?) -> Unit,
    onEditPaper: (PaperEntry) -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenHistory: () -> Unit,
    onLoadSampleData: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
            if (stats.totalPapers == 0) {
                item {
                    FirstLaunchEmptyState(
                        onLogFirstPaper = { onLogPaper(null) },
                        onLoadSampleData = onLoadSampleData,
                    )
                }
            } else {
                // Hero Overview KPI Strip
                item {
                    OverallHeroCard(
                        stats = stats,
                        targetOverall = prefs.targetOverall,
                        onOpenAnalytics = onOpenAnalytics,
                    )
                }

                // Quick Metrics Row
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        MiniStatTile(
                            label = "Papers",
                            value = stats.totalPapers.toString(),
                            sublabel = "${stats.papersLast7Days} this week",
                            icon = Icons.Rounded.Description,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f),
                        )
                        MiniStatTile(
                            label = "Streak",
                            value = "${stats.currentStreakDays}d",
                            sublabel = "Best ${stats.longestStreakDays}d",
                            icon = Icons.Rounded.LocalFireDepartment,
                            tint = LocalSubjectPalette.current.applied,
                            modifier = Modifier.weight(1f),
                        )
                        MiniStatTile(
                            label = "Timed",
                            value = if (stats.totalMinutes >= 60) "${stats.totalMinutes / 60}h" else "${stats.totalMinutes}m",
                            sublabel = if (stats.totalMinutes > 0) DateUtils.formatDuration(stats.totalMinutes) else "Optional",
                            icon = Icons.Rounded.Timer,
                            tint = LocalSubjectPalette.current.chemistry,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                // Section Title: Subjects
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Subjects",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        TextButton(
                            onClick = onOpenAnalytics,
                            modifier = Modifier.testTag("dashboard_view_analytics_button"),
                        ) {
                            Text("Analytics", style = MaterialTheme.typography.labelLarge)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }

                // Color-coded Subject Summary Cards
                items(stats.subjectSummaries, key = { it.subject.name }) { summary ->
                    SubjectSummaryCard(
                        summary = summary,
                        targetScore = prefs.targetFor(summary.subject),
                        onClick = { onLogPaper(summary.subject) },
                    )
                }

                // Practice Consistency Heatmap
                item {
                    Spacer(modifier = Modifier.height(2.dp))
                    ConsistencyHeatmapCard(
                        weeks = stats.heatmapWeeks,
                        currentStreak = stats.currentStreakDays,
                        longestStreak = stats.longestStreakDays,
                    )
                }

                // Recent Activity Header
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Recent Activity",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        TextButton(
                            onClick = onOpenHistory,
                            modifier = Modifier.testTag("dashboard_view_history_button"),
                        ) {
                            Text("See all", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                items(stats.recentPapers, key = { "recent_${it.id}" }) { paper ->
                    PaperRowCard(
                        paper = paper,
                        onClick = { onEditPaper(paper) },
                    )
                }
            }
        }
    }
}

@Composable
private fun OverallHeroCard(
    stats: DashboardStats,
    targetOverall: Double,
    onOpenAnalytics: () -> Unit,
) {
    val palette = LocalSubjectPalette.current
    val overallAvg = stats.overallAverage ?: 0.0
    val gapToGoal = overallAvg - targetOverall
    val gradientStart = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (palette.isDark) 0.55f else 0.72f)
    val gradientEnd = MaterialTheme.colorScheme.surface

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, palette.subtleBorder, MaterialTheme.shapes.extraLarge)
            .clip(MaterialTheme.shapes.extraLarge)
            .clickable(onClick = onOpenAnalytics)
            .testTag("dashboard_hero_card"),
        shape = MaterialTheme.shapes.extraLarge,
        color = Color.Transparent,
    ) {
        Box(
            modifier = Modifier
                .background(Brush.linearGradient(listOf(gradientStart, gradientEnd)))
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "OVERALL AVERAGE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.1.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = overallAvg.formatPct(),
                            style = NumericScoreLarge.copy(fontSize = 34.sp),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        stats.overallGrade?.let { grade ->
                            Spacer(modifier = Modifier.width(10.dp))
                            GradeBadge(grade = grade)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    val goalMsg = if (gapToGoal >= 0) {
                        "${gapToGoal.formatPct()} above your ${targetOverall.formatPct()} goal"
                    } else {
                        "${(-gapToGoal).formatPct()} away from your ${targetOverall.formatPct()} goal"
                    }
                    Text(
                        text = goalMsg,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = if (gapToGoal >= 0) palette.gradeA else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                // Target progress ring badge
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
                        .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Goal",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "${targetOverall.toInt()}%",
                            style = NumericScoreSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStatTile(
    label: String,
    value: String,
    sublabel: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSubjectPalette.current
    Surface(
        modifier = modifier.border(1.dp, palette.subtleBorder, MaterialTheme.shapes.medium),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = NumericScoreMedium.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = sublabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SubjectSummaryCard(
    summary: SubjectSummary,
    targetScore: Double,
    onClick: () -> Unit,
) {
    val palette = LocalSubjectPalette.current
    val accent = subjectColor(summary.subject)
    val container = subjectContainerColor(summary.subject)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, palette.subtleBorder, MaterialTheme.shapes.large)
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .testTag("subject_card_${summary.subject.name.lowercase()}"),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(container),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = subjectIcon(summary.subject),
                        contentDescription = summary.subject.label,
                        tint = accent,
                        modifier = Modifier.size(22.dp),
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = summary.subject.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (summary.count == 0) "No papers logged yet" else "${summary.count} paper${if (summary.count == 1) "" else "s"} · Goal ${targetScore.toInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (summary.average != null) {
                    Column(horizontalAlignment = Alignment.End) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = summary.average.formatPct(),
                                style = NumericScoreMedium.copy(fontWeight = FontWeight.Bold),
                                color = accent,
                            )
                            summary.grade?.let {
                                Spacer(modifier = Modifier.width(6.dp))
                                GradeBadge(grade = it)
                            }
                        }
                        summary.deltaVsPrevious?.let { delta ->
                            Spacer(modifier = Modifier.height(3.dp))
                            val sign = if (delta >= 0) "+" else ""
                            TrendPill(
                                trend = summary.trend,
                                deltaText = "$sign${delta.formatPct()} last",
                            )
                        }
                    }
                } else {
                    Surface(
                        shape = CircleShape,
                        color = container,
                    ) {
                        Text(
                            text = "+ Log",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = accent,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
            }

            if (summary.count > 0) {
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Sub-section pills (MCQ/Essay or Pure/Applied)
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SubMetricChip(
                            label = summary.subLeftLabel,
                            value = summary.subLeftAvg?.formatPct() ?: "—",
                            color = accent,
                            modifier = Modifier.weight(1f),
                        )
                        SubMetricChip(
                            label = summary.subRightLabel,
                            value = summary.subRightAvg?.formatPct() ?: "—",
                            color = if (summary.subject == Subject.COMBINED_MATHS) palette.applied else palette.essayAccent,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    // Sparkline
                    MiniSparkline(
                        values = summary.sparkline,
                        color = accent,
                        targetScore = targetScore,
                        modifier = Modifier
                            .width(84.dp)
                            .height(34.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SubMetricChip(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = color.copy(alpha = 0.08f),
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = NumericScoreSmall.copy(fontWeight = FontWeight.Bold),
                color = color,
            )
        }
    }
}
