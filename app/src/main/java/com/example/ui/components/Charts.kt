package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DateUtils
import com.example.data.model.formatPct
import com.example.ui.analytics.ChartPoint
import com.example.ui.analytics.HeatmapDay
import com.example.ui.theme.LocalSubjectPalette
import com.example.ui.theme.NumericScoreSmall
import kotlin.math.abs

data class ChartSeries(
    val name: String,
    val color: Color,
    val points: List<ChartPoint>,
    val fillArea: Boolean = false,
)

@Composable
fun TrendLineChartCard(
    title: String,
    subtitle: String,
    seriesList: List<ChartSeries>,
    targetScore: Double?,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSubjectPalette.current
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val targetLineColor = palette.gradeA.copy(alpha = 0.85f)

    // Collect sorted distinct dates across all series for clean X-axis alignment
    val allDates = remember(seriesList) {
        seriesList.flatMap { s -> s.points.map { it.dateIso } }.distinct().sorted()
    }
    var selectedDateIso by remember(seriesList) { mutableStateOf<String?>(null) }

    val progress = remember(seriesList) { Animatable(0f) }
    LaunchedEffect(seriesList) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(durationMillis = 550, easing = FastOutSlowInEasing))
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, palette.subtleBorder, MaterialTheme.shapes.large),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (targetScore != null) {
                    Surface(
                        shape = CircleShape,
                        color = palette.gradeA.copy(alpha = 0.12f),
                    ) {
                        Text(
                            text = "Goal ${targetScore.formatPct()}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.gradeA,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Legend row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                seriesList.forEach { s ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(s.color)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = s.name,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        s.points.lastOrNull()?.let { latest ->
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = latest.value.formatPct(),
                                style = NumericScoreSmall.copy(fontSize = 11.sp),
                                color = s.color,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (allDates.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "No papers match this filter yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                // Interactive tooltip strip for selected date
                val activeDate = selectedDateIso ?: allDates.lastOrNull()
                if (activeDate != null) {
                    val activePoints = seriesList.mapNotNull { s ->
                        s.points.lastOrNull { it.dateIso == activeDate }?.let { Triple(s.name, s.color, it) }
                    }
                    if (activePoints.isNotEmpty() && selectedDateIso != null) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                Text(
                                    text = DateUtils.formatFull(activeDate),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                activePoints.forEach { (name, color, pt) ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            Box(
                                                modifier = Modifier
                                                    .size(7.dp)
                                                    .clip(CircleShape)
                                                    .background(color)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "$name · ${pt.title}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                            )
                                        }
                                        Text(
                                            text = pt.value.formatPct(),
                                            style = NumericScoreSmall.copy(fontWeight = FontWeight.Bold),
                                            color = color,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Canvas graph with Y-axis labels
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier
                            .width(34.dp)
                            .height(170.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        listOf("100", "75", "50", "25", "0").forEach { lbl ->
                            Text(
                                text = lbl,
                                style = NumericScoreSmall.copy(fontSize = 10.sp),
                                color = labelColor.copy(alpha = 0.75f),
                            )
                        }
                    }

                    Canvas(
                        modifier = Modifier
                            .weight(1f)
                            .height(170.dp)
                            .pointerInput(allDates) {
                                detectTapGestures { tapOffset ->
                                    val padX = 12.dp.toPx()
                                    val usableW = (size.width - padX * 2).coerceAtLeast(1f)
                                    val nearest = allDates.indices.minByOrNull { idx ->
                                        val x = if (allDates.size == 1) size.width / 2f
                                        else padX + (idx.toFloat() / (allDates.size - 1)) * usableW
                                        abs(tapOffset.x - x)
                                    }
                                    if (nearest != null) {
                                        val clicked = allDates[nearest]
                                        selectedDateIso = if (selectedDateIso == clicked) null else clicked
                                    }
                                }
                            }
                    ) {
                        val padX = 12.dp.toPx()
                        val padY = 8.dp.toPx()
                        val usableW = (size.width - padX * 2).coerceAtLeast(1f)
                        val usableH = (size.height - padY * 2).coerceAtLeast(1f)

                        fun xForDate(dateIso: String): Float {
                            val idx = allDates.indexOf(dateIso).coerceAtLeast(0)
                            return if (allDates.size == 1) size.width / 2f
                            else padX + (idx.toFloat() / (allDates.size - 1)) * usableW
                        }

                        fun yForValue(v: Double): Float {
                            val clamped = v.coerceIn(0.0, 100.0).toFloat()
                            return padY + (1f - clamped / 100f) * usableH
                        }

                        // Horizontal subtle gridlines
                        listOf(0.0, 25.0, 50.0, 75.0, 100.0).forEach { tick ->
                            val y = yForValue(tick)
                            drawLine(
                                color = gridColor.copy(alpha = 0.7f),
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 1.dp.toPx(),
                            )
                        }

                        // Target Goal horizontal dashed line
                        if (targetScore != null) {
                            val targetY = yForValue(targetScore)
                            drawLine(
                                color = targetLineColor,
                                start = Offset(0f, targetY),
                                end = Offset(size.width, targetY),
                                strokeWidth = 1.5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f),
                            )
                        }

                        // Vertical guide for tapped date
                        selectedDateIso?.let { sel ->
                            val sx = xForDate(sel)
                            drawLine(
                                color = labelColor.copy(alpha = 0.3f),
                                start = Offset(sx, padY),
                                end = Offset(sx, size.height - padY),
                                strokeWidth = 1.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f),
                            )
                        }

                        // Clip sweep animation horizontally
                        clipRect(right = size.width * progress.value) {
                            seriesList.forEach { series ->
                                // Group duplicate same-day points by taking average for line smoothness
                                val grouped = series.points
                                    .groupBy { it.dateIso }
                                    .entries
                                    .sortedBy { it.key }
                                    .map { (date, pts) ->
                                        Offset(xForDate(date), yForValue(pts.map { it.value }.average()))
                                    }

                                if (grouped.size >= 2) {
                                    val linePath = Path().apply {
                                        moveTo(grouped.first().x, grouped.first().y)
                                        for (i in 0 until grouped.size - 1) {
                                            val p0 = grouped[i]
                                            val p1 = grouped[i + 1]
                                            val midX = (p0.x + p1.x) / 2f
                                            cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                                        }
                                    }

                                    if (series.fillArea) {
                                        val fillPath = Path().apply {
                                            addPath(linePath)
                                            lineTo(grouped.last().x, size.height - padY)
                                            lineTo(grouped.first().x, size.height - padY)
                                            close()
                                        }
                                        drawPath(
                                            path = fillPath,
                                            brush = Brush.verticalGradient(
                                                colors = listOf(
                                                    series.color.copy(alpha = 0.20f),
                                                    series.color.copy(alpha = 0.0f),
                                                ),
                                                startY = padY,
                                                endY = size.height - padY,
                                            ),
                                        )
                                    }

                                    drawPath(
                                        path = linePath,
                                        color = series.color,
                                        style = Stroke(
                                            width = 2.6.dp.toPx(),
                                            cap = StrokeCap.Round,
                                            join = StrokeJoin.Round,
                                        ),
                                    )
                                }

                                // Data nodes
                                series.points.forEach { pt ->
                                    val cx = xForDate(pt.dateIso)
                                    val cy = yForValue(pt.value)
                                    val isSelected = selectedDateIso == pt.dateIso
                                    drawCircle(
                                        color = if (isSelected) series.color else Color.White,
                                        radius = if (isSelected) 6.dp.toPx() else 4.dp.toPx(),
                                        center = Offset(cx, cy),
                                    )
                                    drawCircle(
                                        color = series.color,
                                        radius = if (isSelected) 6.dp.toPx() else 4.dp.toPx(),
                                        center = Offset(cx, cy),
                                        style = Stroke(width = 2.2.dp.toPx()),
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom X-axis date labels (first, middle, last)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 34.dp, top = 6.dp, end = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = DateUtils.formatShort(allDates.first()),
                        style = MaterialTheme.typography.labelSmall,
                        color = labelColor,
                    )
                    if (allDates.size >= 3) {
                        Text(
                            text = DateUtils.formatShort(allDates[allDates.size / 2]),
                            style = MaterialTheme.typography.labelSmall,
                            color = labelColor,
                        )
                    }
                    if (allDates.size >= 2) {
                        Text(
                            text = DateUtils.formatShort(allDates.last()),
                            style = MaterialTheme.typography.labelSmall,
                            color = labelColor,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MiniSparkline(
    values: List<Double>,
    color: Color,
    targetScore: Double? = null,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        if (values.isEmpty()) return@Canvas
        val pad = 3.dp.toPx()
        val w = (size.width - pad * 2).coerceAtLeast(1f)
        val h = (size.height - pad * 2).coerceAtLeast(1f)

        if (targetScore != null) {
            val ty = pad + (1f - (targetScore.coerceIn(0.0, 100.0).toFloat() / 100f)) * h
            drawLine(
                color = color.copy(alpha = 0.25f),
                start = Offset(0f, ty),
                end = Offset(size.width, ty),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f),
            )
        }

        if (values.size == 1) {
            val y = pad + (1f - (values.first().coerceIn(0.0, 100.0).toFloat() / 100f)) * h
            drawCircle(color = color, radius = 3.dp.toPx(), center = Offset(size.width / 2f, y))
            return@Canvas
        }

        val pts = values.mapIndexed { idx, v ->
            val x = pad + (idx.toFloat() / (values.size - 1)) * w
            val y = pad + (1f - (v.coerceIn(0.0, 100.0).toFloat() / 100f)) * h
            Offset(x, y)
        }

        val path = Path().apply {
            moveTo(pts.first().x, pts.first().y)
            for (i in 0 until pts.size - 1) {
                val p0 = pts[i]
                val p1 = pts[i + 1]
                val mx = (p0.x + p1.x) / 2f
                cubicTo(mx, p0.y, mx, p1.y, p1.x, p1.y)
            }
        }
        val fill = Path().apply {
            addPath(path)
            lineTo(pts.last().x, size.height)
            lineTo(pts.first().x, size.height)
            close()
        }
        drawPath(
            path = fill,
            brush = Brush.verticalGradient(
                listOf(color.copy(alpha = 0.22f), Color.Transparent)
            ),
        )
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        drawCircle(color = color, radius = 3.dp.toPx(), center = pts.last())
    }
}

@Composable
fun ConsistencyHeatmapCard(
    weeks: List<List<HeatmapDay>>,
    currentStreak: Int,
    longestStreak: Int,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSubjectPalette.current
    var selectedDay by remember { mutableStateOf<HeatmapDay?>(null) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, palette.subtleBorder, MaterialTheme.shapes.large),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Practice Consistency",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Last 12 weeks of daily paper logs",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = "Best ${longestStreak}d",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                weeks.forEach { week ->
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        week.forEach { day ->
                            val cellColor = when {
                                day.count == 0 -> palette.heatEmpty
                                day.count == 1 -> palette.heat1
                                day.count == 2 -> palette.heat2
                                day.count == 3 -> palette.heat3
                                else -> palette.heat4
                            }
                            val isSelected = selectedDay?.dateIso == day.dateIso
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(cellColor)
                                    .border(
                                        width = if (isSelected) 1.5.dp else 0.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                        shape = RoundedCornerShape(5.dp),
                                    )
                                    .clickable {
                                        selectedDay = if (isSelected) null else day
                                    }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val infoText = selectedDay?.let { day ->
                    if (day.count == 0) {
                        "${DateUtils.formatFull(day.dateIso)} · No papers"
                    } else {
                        "${DateUtils.formatFull(day.dateIso)} · ${day.count} paper${if (day.count == 1) "" else "s"} (${day.avgPct?.formatPct().orEmpty()})"
                    }
                } ?: "Current streak: $currentStreak day${if (currentStreak == 1) "" else "s"}"

                Text(
                    text = infoText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "Less",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    listOf(palette.heatEmpty, palette.heat1, palette.heat2, palette.heat3, palette.heat4).forEach { c ->
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(c)
                        )
                    }
                    Text(
                        text = "More",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
