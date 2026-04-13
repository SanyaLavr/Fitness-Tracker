package com.example.mindmuscle.presentation.report

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindmuscle.ui.theme.AccentCyan
import com.example.mindmuscle.ui.theme.TextSecondary
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun ReportBarChart(
    points: List<ChartPoint>,
    modifier: Modifier = Modifier,
    barColor: Color = AccentCyan
) {
    if (points.isEmpty()) return
    val maxV = max(points.maxOf { it.value }, 1f)
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(160.dp)
    ) {
        val n = points.size
        val gap = size.width * 0.02f
        val barW = (size.width - gap * (n + 1)) / n.coerceAtLeast(1)
        val h = size.height * 0.85f
        val baseY = size.height * 0.92f
        points.forEachIndexed { i, p ->
            val barH = (p.value / maxV) * h
            val x = gap + i * (barW + gap)
            val y = baseY - barH
            drawRoundRect(
                color = barColor.copy(alpha = 0.85f),
                topLeft = Offset(x, y),
                size = Size(barW.coerceAtLeast(4f), barH.coerceAtLeast(2f)),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }
    }
}

@Composable
fun ReportLineChart(
    points: List<ChartPoint>,
    modifier: Modifier = Modifier,
    lineColor: Color = AccentCyan
) {
    if (points.size < 2) return
    val maxV = max(points.maxOf { it.value }, 1f)
    val minV = points.minOf { it.value }.coerceAtMost(maxV * 0.85f)
    val span = (maxV - minV).coerceAtLeast(1f)
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(140.dp)
    ) {
        val padL = 8f
        val padR = 8f
        val padT = 12f
        val padB = 16f
        val w = size.width - padL - padR
        val h = size.height - padT - padB
        val path = Path()
        points.forEachIndexed { i, p ->
            val t = if (points.size == 1) 0f else i / (points.size - 1f)
            val x = padL + t * w
            val norm = (p.value - minV) / span
            val y = padT + h * (1f - norm)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 3f, cap = StrokeCap.Round)
        )
        points.forEachIndexed { i, p ->
            val t = if (points.size == 1) 0f else i / (points.size - 1f)
            val x = padL + t * w
            val norm = (p.value - minV) / span
            val y = padT + h * (1f - norm)
            drawCircle(color = lineColor, radius = 5f, center = Offset(x, y))
            drawCircle(color = Color.White.copy(alpha = 0.2f), radius = 9f, center = Offset(x, y))
        }
    }
}

/**
 * График прогресса упражнения: ось X — время (подписи снизу), ось Y — макс. вес (кг) или макс. повторы.
 * Точки соединены прямыми отрезками.
 */
@Composable
fun ReportExerciseProgressChart(
    points: List<ChartPoint>,
    isWeightBased: Boolean,
    yAxisUnitLabel: String,
    modifier: Modifier = Modifier,
    lineColor: Color = AccentCyan
) {
    if (points.isEmpty()) return
    val maxV = max(points.maxOf { it.value }, 1f)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .width(48.dp)
                .fillMaxHeight()
                .padding(end = 4.dp, bottom = 4.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = yAxisUnitLabel,
                color = TextSecondary,
                fontSize = 10.sp,
                style = MaterialTheme.typography.labelSmall
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(top = 4.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = formatExerciseYTick(maxV, isWeightBased),
                    color = TextSecondary,
                    fontSize = 11.sp,
                    style = MaterialTheme.typography.labelSmall
                )
                Text(
                    text = formatExerciseYTick(maxV * 0.5f, isWeightBased),
                    color = TextSecondary,
                    fontSize = 11.sp,
                    style = MaterialTheme.typography.labelSmall
                )
                Text(
                    text = "0",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val padL = 4.dp.toPx()
                val padR = 8.dp.toPx()
                val padT = 8.dp.toPx()
                val padB = 4.dp.toPx()
                val plotW = size.width - padL - padR
                val baseY = size.height - padB
                val topY = padT

                val gridColor = Color.White.copy(alpha = 0.08f)
                for (f in listOf(0f, 0.5f, 1f)) {
                    val gy = baseY - f * (baseY - topY)
                    drawLine(
                        color = gridColor,
                        start = Offset(padL, gy),
                        end = Offset(size.width - padR, gy),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                val n = points.size
                val path = Path()
                points.forEachIndexed { i, p ->
                    val x = when {
                        n <= 1 -> padL + plotW / 2f
                        else -> padL + plotW * (i / (n - 1f))
                    }
                    val norm = (p.value / maxV).coerceIn(0f, 1f)
                    val y = baseY - norm * (baseY - topY)
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                if (n >= 2) {
                    drawPath(
                        path = path,
                        color = lineColor,
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                points.forEachIndexed { i, p ->
                    val x = when {
                        n <= 1 -> padL + plotW / 2f
                        else -> padL + plotW * (i / (n - 1f))
                    }
                    val norm = (p.value / maxV).coerceIn(0f, 1f)
                    val y = baseY - norm * (baseY - topY)
                    drawCircle(color = lineColor, radius = 5.dp.toPx(), center = Offset(x, y))
                    drawCircle(color = Color.White.copy(alpha = 0.15f), radius = 9.dp.toPx(), center = Offset(x, y))
                }
            }
        }
    }
}

private fun formatExerciseYTick(value: Float, isWeightBased: Boolean): String {
    if (value <= 0f) return "0"
    return if (isWeightBased) {
        if (value % 1f < 0.05f) value.toInt().toString() else "%.1f".format(value)
    } else {
        value.roundToInt().toString()
    }
}

@Composable
fun MacroBalanceBar(
    proteinG: Float,
    carbsG: Float,
    fatsG: Float,
    modifier: Modifier = Modifier,
    proteinColor: Color = Color(0xFF4CAF50),
    carbsColor: Color = Color(0xFFFFC107),
    fatsColor: Color = Color(0xFFFF7043)
) {
    val total = (proteinG + carbsG + fatsG).coerceAtLeast(1f)
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(12.dp)
    ) {
        var x = 0f
        val pw = size.width * (proteinG / total)
        val cw = size.width * (carbsG / total)
        val fw = size.width - pw - cw
        drawRoundRect(proteinColor, Offset(x, 0f), Size(pw, size.height), CornerRadius(6f, 6f))
        x += pw
        drawRoundRect(carbsColor, Offset(x, 0f), Size(cw, size.height), CornerRadius(6f, 6f))
        x += cw
        drawRoundRect(fatsColor, Offset(x, 0f), Size(fw.coerceAtLeast(0f), size.height), CornerRadius(6f, 6f))
    }
}

@Composable
fun ChartAxisLabels(
    points: List<ChartPoint>,
    modifier: Modifier = Modifier,
    color: Color = TextSecondary.copy(alpha = 0.7f)
) {
    if (points.isEmpty()) return
    val idx = listOf(0, points.size / 2, points.lastIndex).distinct().sorted()
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        idx.forEach { i ->
            Text(
                text = points[i].label,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                maxLines = 1
            )
        }
    }
}
