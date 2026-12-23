package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ScoreTrendPoint
import com.example.data.SpeedBucket
import com.example.data.SubjectStat
import com.example.ui.theme.AmberProgress
import com.example.ui.theme.CrimsonWeak
import com.example.ui.theme.EmeraldMastery
import kotlin.math.abs

@Composable
fun ScoreTrendLineChart(
    points: List<ScoreTrendPoint>,
    showNetScore: Boolean,
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) return

    var selectedIdx by remember(points.size, showNetScore) { mutableIntStateOf(points.lastIndex) }
    val safeIdx = selectedIdx.coerceIn(0, points.lastIndex)
    val selected = points[safeIdx]

    val progress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 650),
        label = "trend_line_progress"
    )

    val lineColor = if (showNetScore) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.tertiary
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val surfaceColor = MaterialTheme.colorScheme.surface
    val cutoffColor = EmeraldMastery.copy(alpha = 0.8f)
    val textMeasurer = rememberTextMeasurer()
    val axisStyle = TextStyle(color = labelColor, fontSize = 10.sp)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .pointerInput(points.size) {
                    detectTapGestures { offset ->
                        val leftPad = 34.dp.toPx()
                        val rightPad = 14.dp.toPx()
                        val plotW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                        if (points.size == 1) {
                            selectedIdx = 0
                        } else {
                            val stepX = plotW / (points.size - 1).toFloat()
                            val hit = points.indices.minByOrNull { i ->
                                abs((leftPad + i * stepX) - offset.x)
                            } ?: safeIdx
                            selectedIdx = hit
                        }
                    }
                }
        ) {
            val leftPad = 34.dp.toPx()
            val rightPad = 14.dp.toPx()
            val topPad = 14.dp.toPx()
            val bottomPad = 24.dp.toPx()
            val plotW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
            val plotH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

            // Y-axis gridlines & labels
            listOf(0f, 0.25f, 0.50f, 0.75f, 1f).forEach { level ->
                val y = topPad + plotH * (1f - level)
                val isCutoff = level == 0.75f
                drawLine(
                    color = if (isCutoff) cutoffColor else gridColor,
                    start = Offset(leftPad, y),
                    end = Offset(size.width - rightPad, y),
                    strokeWidth = if (isCutoff) 1.5.dp.toPx() else 1.dp.toPx(),
                    pathEffect = if (isCutoff) PathEffect.dashPathEffect(floatArrayOf(10f, 8f)) else null
                )
                val measured = textMeasurer.measure("${(level * 100).toInt()}%", axisStyle)
                drawText(
                    textLayoutResult = measured,
                    topLeft = Offset(0f, y - measured.size.height / 2f)
                )
            }

            fun valueOf(p: ScoreTrendPoint): Float =
                (if (showNetScore) p.netScorePercent else p.scorePercent).coerceIn(0f, 1f)

            val coords = points.mapIndexed { idx, p ->
                val x = if (points.size == 1) {
                    leftPad + plotW / 2f
                } else {
                    leftPad + (idx.toFloat() / (points.size - 1).toFloat()) * plotW
                }
                val v = valueOf(p) * progress
                val y = topPad + plotH * (1f - v)
                Offset(x, y)
            }

            // Secondary comparison curve when viewing raw vs net
            if (points.size > 1) {
                val secondaryPath = Path()
                points.forEachIndexed { idx, p ->
                    val x = leftPad + (idx.toFloat() / (points.size - 1).toFloat()) * plotW
                    val otherV = (if (showNetScore) p.scorePercent else p.netScorePercent).coerceIn(0f, 1f) * progress
                    val y = topPad + plotH * (1f - otherV)
                    if (idx == 0) secondaryPath.moveTo(x, y) else secondaryPath.lineTo(x, y)
                }
                drawPath(
                    path = secondaryPath,
                    color = labelColor.copy(alpha = 0.28f),
                    style = Stroke(
                        width = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)),
                        cap = StrokeCap.Round
                    )
                )
            }

            // Primary filled area + smooth curve
            if (coords.size > 1) {
                val linePath = Path()
                val fillPath = Path()
                linePath.moveTo(coords.first().x, coords.first().y)
                fillPath.moveTo(coords.first().x, topPad + plotH)
                fillPath.lineTo(coords.first().x, coords.first().y)

                for (i in 0 until coords.lastIndex) {
                    val c0 = coords[i]
                    val c1 = coords[i + 1]
                    val midX = (c0.x + c1.x) / 2f
                    linePath.cubicTo(midX, c0.y, midX, c1.y, c1.x, c1.y)
                    fillPath.cubicTo(midX, c0.y, midX, c1.y, c1.x, c1.y)
                }

                fillPath.lineTo(coords.last().x, topPad + plotH)
                fillPath.close()

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(lineColor.copy(alpha = 0.28f), lineColor.copy(alpha = 0.02f)),
                        startY = topPad,
                        endY = topPad + plotH
                    )
                )
                drawPath(
                    path = linePath,
                    color = lineColor,
                    style = Stroke(
                        width = 2.8.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }

            // Vertical highlight line on selected point
            val selPt = coords[safeIdx]
            drawLine(
                color = lineColor.copy(alpha = 0.35f),
                start = Offset(selPt.x, topPad),
                end = Offset(selPt.x, topPad + plotH),
                strokeWidth = 1.dp.toPx()
            )

            // Data point markers
            coords.forEachIndexed { idx, pt ->
                val rawV = valueOf(points[idx])
                val isSelected = idx == safeIdx
                val dotColor = when {
                    rawV >= 0.75f -> EmeraldMastery
                    rawV >= 0.50f -> AmberProgress
                    else -> CrimsonWeak
                }
                if (isSelected) {
                    drawCircle(color = dotColor.copy(alpha = 0.22f), radius = 10.dp.toPx(), center = pt)
                }
                drawCircle(color = surfaceColor, radius = if (isSelected) 6.dp.toPx() else 4.5.dp.toPx(), center = pt)
                drawCircle(color = dotColor, radius = if (isSelected) 4.dp.toPx() else 3.dp.toPx(), center = pt)
            }

            // X-axis labels (avoid crowding when many points)
            val stride = when {
                points.size <= 6 -> 1
                points.size <= 10 -> 2
                else -> 3
            }
            points.forEachIndexed { idx, p ->
                if (idx % stride == 0 || idx == points.lastIndex) {
                    val x = coords[idx].x
                    val measured = textMeasurer.measure(p.label, axisStyle)
                    drawText(
                        textLayoutResult = measured,
                        topLeft = Offset(
                            (x - measured.size.width / 2f).coerceIn(leftPad - 4.dp.toPx(), size.width - measured.size.width),
                            size.height - measured.size.height
                        )
                    )
                }
            }
        }

        // Tap-to-inspect callout strip
        val selVal = ((if (showNetScore) selected.netScorePercent else selected.scorePercent) * 100).toInt()
        val selColor = when {
            selVal >= 75 -> EmeraldMastery
            selVal >= 50 -> AmberProgress
            else -> CrimsonWeak
        }
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${selected.fullDateLabel} • ${selected.examTag}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${selected.correct} right • ${selected.wrong} wrong • ${selected.avgTimeSec}s/q avg",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$selVal%",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = selColor
                    )
                    Text(
                        text = if (showNetScore) "Net Score" else "Raw Score",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Compact legend
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendDot(lineColor, if (showNetScore) "Net (−ve)" else "Raw %")
            LegendDot(labelColor.copy(alpha = 0.45f), if (showNetScore) "Raw (dashed)" else "Net (dashed)")
            LegendDot(EmeraldMastery, "75% Cutoff")
        }
    }
}

@Composable
fun SubjectAccuracySpeedBars(
    stats: List<SubjectStat>,
    showSpeedMode: Boolean,
    targetPaceSec: Int,
    modifier: Modifier = Modifier
) {
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val sorted = remember(stats, showSpeedMode) {
        if (showSpeedMode) stats.sortedBy { it.avgTimeSec } else stats.sortedByDescending { it.accuracy }
    }
    val maxSpeed = remember(sorted, targetPaceSec) {
        maxOf(sorted.maxOfOrNull { it.avgTimeSec } ?: 60, targetPaceSec, 60)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        sorted.forEach { stat ->
            val pct = (stat.accuracy * 100).toInt()
            val barColor = if (!showSpeedMode) {
                when {
                    stat.accuracy >= 0.75f -> EmeraldMastery
                    stat.accuracy >= 0.50f -> AmberProgress
                    else -> CrimsonWeak
                }
            } else {
                when {
                    stat.avgTimeSec <= targetPaceSec -> EmeraldMastery
                    stat.avgTimeSec <= (targetPaceSec * 1.35f).toInt() -> AmberProgress
                    else -> CrimsonWeak
                }
            }

            val rawFrac = if (!showSpeedMode) {
                stat.accuracy.coerceIn(0.03f, 1f)
            } else {
                (stat.avgTimeSec.toFloat() / maxSpeed.toFloat()).coerceIn(0.06f, 1f)
            }
            val animatedFrac by animateFloatAsState(
                targetValue = rawFrac,
                animationSpec = tween(durationMillis = 550),
                label = "subj_bar_${stat.subject}_$showSpeedMode"
            )
            val markerFrac = if (!showSpeedMode) 0.75f else (targetPaceSec.toFloat() / maxSpeed.toFloat()).coerceIn(0.1f, 0.95f)
            val tickColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stat.subject,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = if (!showSpeedMode) {
                            "$pct% • ${stat.avgTimeSec}s/q (${stat.correct}/${stat.attempts})"
                        } else {
                            "${stat.avgTimeSec}s/q • $pct% acc"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = barColor
                    )
                }
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                ) {
                    val corner = CornerRadius(size.height / 2f, size.height / 2f)
                    drawRoundRect(color = trackColor, size = size, cornerRadius = corner)
                    drawRoundRect(
                        color = barColor,
                        size = Size(width = size.width * animatedFrac, height = size.height),
                        cornerRadius = corner
                    )
                    // Benchmark tick (75% cutoff or exam target pace)
                    val tickX = size.width * markerFrac
                    drawLine(
                        color = tickColor,
                        start = Offset(tickX, 0f),
                        end = Offset(tickX, size.height),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
        }
        Text(
            text = if (!showSpeedMode) {
                "Vertical tick marks the 75% cutoff target."
            } else {
                "Vertical tick marks the ${targetPaceSec}s/question target pace."
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun SpeedDistributionChart(
    buckets: List<SpeedBucket>,
    modifier: Modifier = Modifier
) {
    if (buckets.isEmpty()) return
    val maxCount = (buckets.maxOfOrNull { it.count } ?: 1).coerceAtLeast(1)
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        buckets.forEach { bucket ->
            val accPct = (bucket.accuracy * 100).toInt()
            val barColor = when {
                bucket.count == 0 -> trackColor
                bucket.accuracy >= 0.75f -> EmeraldMastery
                bucket.accuracy >= 0.50f -> AmberProgress
                else -> CrimsonWeak
            }
            val frac by animateFloatAsState(
                targetValue = if (bucket.count == 0) 0.06f else (bucket.count.toFloat() / maxCount.toFloat()).coerceIn(0.14f, 1f),
                animationSpec = tween(durationMillis = 600),
                label = "speed_bucket_${bucket.label}"
            )
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (bucket.count == 0) "—" else "$accPct%",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (bucket.count == 0) MaterialTheme.colorScheme.onSurfaceVariant else barColor
                )
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp)
                ) {
                    val colW = size.width * 0.62f
                    val left = (size.width - colW) / 2f
                    val corner = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                    drawRoundRect(
                        color = trackColor.copy(alpha = 0.5f),
                        topLeft = Offset(left, 0f),
                        size = Size(colW, size.height),
                        cornerRadius = corner
                    )
                    val barH = size.height * frac
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(left, size.height - barH),
                        size = Size(colW, barH),
                        cornerRadius = corner
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = bucket.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${bucket.count} Q • ${bucket.rangeHint}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun SpeedAccuracyScatterChart(
    stats: List<SubjectStat>,
    targetPaceSec: Int,
    modifier: Modifier = Modifier
) {
    if (stats.isEmpty()) return
    val textMeasurer = rememberTextMeasurer()
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val primaryDot = MaterialTheme.colorScheme.onSurface
    val axisStyle = TextStyle(color = labelColor, fontSize = 9.sp)
    val tagStyle = TextStyle(color = primaryDot, fontSize = 10.sp, fontWeight = FontWeight.Medium)

    val maxPace = remember(stats, targetPaceSec) {
        maxOf((stats.maxOfOrNull { it.avgTimeSec } ?: 60) + 12, targetPaceSec * 2, 60)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
        ) {
            val leftPad = 32.dp.toPx()
            val rightPad = 14.dp.toPx()
            val topPad = 16.dp.toPx()
            val bottomPad = 24.dp.toPx()
            val plotW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
            val plotH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

            val paceLineX = leftPad + (targetPaceSec.toFloat() / maxPace.toFloat()).coerceIn(0.18f, 0.82f) * plotW
            val accLineY = topPad + plotH * (1f - 0.70f)

            // Soft quadrant tint: Top-Left = Mastered (Fast & Accurate)
            drawRoundRect(
                color = EmeraldMastery.copy(alpha = 0.08f),
                topLeft = Offset(leftPad, topPad),
                size = Size(paceLineX - leftPad, accLineY - topPad),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )
            // Bottom-Right = Priority Fix (Slow & Low)
            drawRoundRect(
                color = CrimsonWeak.copy(alpha = 0.07f),
                topLeft = Offset(paceLineX, accLineY),
                size = Size(size.width - rightPad - paceLineX, topPad + plotH - accLineY),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )

            // Border & crosshair
            drawRect(
                color = gridColor,
                topLeft = Offset(leftPad, topPad),
                size = Size(plotW, plotH),
                style = Stroke(width = 1.dp.toPx())
            )
            val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
            drawLine(color = gridColor, start = Offset(paceLineX, topPad), end = Offset(paceLineX, topPad + plotH), strokeWidth = 1.2.dp.toPx(), pathEffect = dash)
            drawLine(color = gridColor, start = Offset(leftPad, accLineY), end = Offset(size.width - rightPad, accLineY), strokeWidth = 1.2.dp.toPx(), pathEffect = dash)

            // Quadrant corner hints
            val qMaster = textMeasurer.measure("FAST & HIGH", TextStyle(color = EmeraldMastery, fontSize = 8.sp, fontWeight = FontWeight.Bold))
            drawText(qMaster, topLeft = Offset(leftPad + 6.dp.toPx(), topPad + 4.dp.toPx()))
            val qFix = textMeasurer.measure("SLOW & LOW", TextStyle(color = CrimsonWeak, fontSize = 8.sp, fontWeight = FontWeight.Bold))
            drawText(qFix, topLeft = Offset(size.width - rightPad - qFix.size.width - 6.dp.toPx(), topPad + plotH - qFix.size.height - 4.dp.toPx()))

            // Axis labels
            listOf(100, 70, 0).forEach { pct ->
                val y = topPad + plotH * (1f - pct / 100f)
                val m = textMeasurer.measure("$pct%", axisStyle)
                drawText(m, topLeft = Offset(0f, y - m.size.height / 2f))
            }
            val xLabel = textMeasurer.measure("Avg Seconds / Q (target ${targetPaceSec}s)", axisStyle)
            drawText(xLabel, topLeft = Offset(leftPad + (plotW - xLabel.size.width) / 2f, size.height - xLabel.size.height))

            // Subject bubbles
            stats.forEach { st ->
                val x = leftPad + (st.avgTimeSec.toFloat() / maxPace.toFloat()).coerceIn(0.05f, 0.95f) * plotW
                val y = topPad + plotH * (1f - st.accuracy.coerceIn(0.05f, 0.95f))
                val radius = (6.dp.toPx() + (st.attempts.coerceAtMost(20) * 0.35f).dp.toPx())
                val color = when {
                    st.accuracy >= 0.70f && st.avgTimeSec <= targetPaceSec -> EmeraldMastery
                    st.accuracy >= 0.70f -> AmberProgress
                    else -> CrimsonWeak
                }
                drawCircle(color = color.copy(alpha = 0.25f), radius = radius + 4.dp.toPx(), center = Offset(x, y))
                drawCircle(color = color, radius = radius, center = Offset(x, y))

                val shortName = st.subject.substringBefore(" ").take(10)
                val lbl = textMeasurer.measure(shortName, tagStyle)
                val lblX = (x - lbl.size.width / 2f).coerceIn(leftPad + 2.dp.toPx(), size.width - rightPad - lbl.size.width - 2.dp.toPx())
                val lblY = if (y - radius - lbl.size.height - 2.dp.toPx() > topPad) {
                    y - radius - lbl.size.height - 2.dp.toPx()
                } else {
                    (y + radius + 2.dp.toPx()).coerceAtMost(topPad + plotH - lbl.size.height)
                }
                drawText(lbl, topLeft = Offset(lblX, lblY))
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LegendDot(EmeraldMastery, "Mastered")
            LegendDot(AmberProgress, "Accurate, slow")
            LegendDot(CrimsonWeak, "Needs drill")
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
