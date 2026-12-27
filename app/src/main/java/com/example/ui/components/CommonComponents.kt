package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingFlat
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.ALGrade
import com.example.data.model.DateUtils
import com.example.data.model.MathsSection
import com.example.data.model.PaperEntry
import com.example.data.model.Subject
import com.example.data.model.TrendDirection
import com.example.data.model.formatPct
import com.example.data.model.formatScore
import com.example.ui.theme.LocalSubjectPalette
import com.example.ui.theme.NumericScoreMedium

@Composable
fun subjectColor(subject: Subject, mathsSection: MathsSection? = null): Color {
    val palette = LocalSubjectPalette.current
    return when {
        subject == Subject.PHYSICS -> palette.physics
        subject == Subject.CHEMISTRY -> palette.chemistry
        mathsSection == MathsSection.APPLIED -> palette.applied
        else -> palette.maths
    }
}

@Composable
fun subjectContainerColor(subject: Subject, mathsSection: MathsSection? = null): Color {
    val palette = LocalSubjectPalette.current
    return when {
        subject == Subject.PHYSICS -> palette.physicsContainer
        subject == Subject.CHEMISTRY -> palette.chemistryContainer
        mathsSection == MathsSection.APPLIED -> palette.appliedContainer
        else -> palette.mathsContainer
    }
}

fun subjectIcon(subject: Subject): ImageVector = when (subject) {
    Subject.PHYSICS -> Icons.Rounded.Speed
    Subject.CHEMISTRY -> Icons.Rounded.Science
    Subject.COMBINED_MATHS -> Icons.Rounded.Calculate
}

@Composable
fun gradeColor(grade: ALGrade): Color {
    val palette = LocalSubjectPalette.current
    return when (grade) {
        ALGrade.A -> palette.gradeA
        ALGrade.B -> palette.gradeB
        ALGrade.C -> palette.gradeC
        ALGrade.S -> palette.gradeS
        ALGrade.F -> palette.gradeF
    }
}

@Composable
fun GradeBadge(
    grade: ALGrade,
    modifier: Modifier = Modifier,
) {
    val color = gradeColor(grade)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.30f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = grade.letter,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
            ),
            color = color,
        )
    }
}

@Composable
fun TrendPill(
    trend: TrendDirection,
    deltaText: String? = null,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSubjectPalette.current
    val (color, icon) = when (trend) {
        TrendDirection.IMPROVING -> palette.gradeA to Icons.AutoMirrored.Rounded.TrendingUp
        TrendDirection.DECLINING -> palette.gradeF to Icons.AutoMirrored.Rounded.TrendingDown
        TrendDirection.STABLE -> MaterialTheme.colorScheme.onSurfaceVariant to Icons.AutoMirrored.Rounded.TrendingFlat
        TrendDirection.INSUFFICIENT -> MaterialTheme.colorScheme.onSurfaceVariant to Icons.AutoMirrored.Rounded.TrendingFlat
    }
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.11f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = trend.label,
            tint = color,
            modifier = Modifier.size(13.dp),
        )
        Text(
            text = deltaText ?: trend.label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = color,
        )
    }
}

@Composable
fun PaperRowCard(
    paper: PaperEntry,
    onClick: () -> Unit,
    trailing: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSubjectPalette.current
    val color = subjectColor(paper.subjectEnum, paper.mathsSectionEnum)
    val container = subjectContainerColor(paper.subjectEnum, paper.mathsSectionEnum)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, palette.subtleBorder, MaterialTheme.shapes.medium)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(container),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = subjectIcon(paper.subjectEnum),
                    contentDescription = paper.subjectEnum.label,
                    tint = color,
                    modifier = Modifier.size(20.dp),
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = paper.displayTitle,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = paper.mathsSectionEnum?.label ?: paper.subjectEnum.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = color,
                    )
                    Text(
                        text = "·",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = paper.sourceBadgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                val breakdownText = buildString {
                    append(DateUtils.formatRelative(paper.dateIso))
                    if (paper.subjectEnum.hasMcqEssay) {
                        paper.mcqMarks?.let { append("  ·  MCQ ${it.formatScore()}/${(paper.mcqMax ?: 50.0).formatScore()}") }
                        paper.essayMarks?.let { append(" · Essay ${it.formatScore()}/${(paper.essayMax ?: 50.0).formatScore()}") }
                    } else {
                        paper.paperMarks?.let { append("  ·  ${it.formatScore()}/${(paper.paperMax ?: 100.0).formatScore()}") }
                    }
                    paper.durationMinutes?.takeIf { it > 0 }?.let {
                        append(" · ${DateUtils.formatDuration(it)}")
                    }
                }
                Text(
                    text = breakdownText,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = paper.totalPercentage.formatPct(),
                    style = NumericScoreMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(3.dp))
                GradeBadge(grade = paper.grade)
            }

            if (trailing != null) {
                trailing()
            }
        }
    }
}

@Composable
fun FirstLaunchEmptyState(
    onLogFirstPaper: () -> Unit,
    onLoadSampleData: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSubjectPalette.current
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_study_empty_1798362556766)
    } else null

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, palette.subtleBorder, MaterialTheme.shapes.extraLarge),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AsyncImage(
                model = R.drawable.img_study_empty_1798362556766,
                contentDescription = stringResource(R.string.cd_empty_illustration),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(MaterialTheme.shapes.large),
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = stringResource(R.string.empty_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.empty_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onLogFirstPaper,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("empty_log_first_paper_button"),
                shape = MaterialTheme.shapes.medium,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.empty_cta_primary),
                    style = MaterialTheme.typography.labelLarge,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onLoadSampleData,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("empty_load_sample_button"),
                shape = MaterialTheme.shapes.medium,
            ) {
                Text(
                    text = stringResource(R.string.empty_cta_sample),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
