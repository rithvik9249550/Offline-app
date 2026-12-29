package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun GlassLineChart(
    values: List<Float>,
    labels: List<String>,
    lineColor: Color,
    unitSuffix: String = "",
    modifier: Modifier = Modifier
) {
    if (values.isEmpty()) return
    val minVal = values.minOrNull() ?: 0f
    val maxVal = (values.maxOrNull() ?: 1f).let { if (it <= minVal) minVal + 1f else it }
    val range = (maxVal - minVal).coerceAtLeast(0.01f)
    val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = "Peak: ${String.format("%.1f", maxVal)}$unitSuffix",
                style = MaterialTheme.typography.labelSmall,
                color = lineColor
            )
            Text(
                text = "Low: ${String.format("%.1f", minVal)}$unitSuffix",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(6.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            val padX = 12f
            val padY = 18f
            val chartW = size.width - padX * 2f
            val chartH = size.height - padY * 2f

            // Subtle horizontal grid lines
            for (i in 0..2) {
                val y = padY + chartH * (i / 2f)
                drawLine(gridColor, Offset(padX, y), Offset(size.width - padX, y), strokeWidth = 1.5f)
            }

            val points = values.mapIndexed { idx, v ->
                val x = if (values.size == 1) size.width / 2f else padX + (idx.toFloat() / (values.size - 1)) * chartW
                val norm = ((v - minVal) / range).coerceIn(0f, 1f)
                val y = padY + chartH * (1f - norm)
                Offset(x, y)
            }

            if (points.size >= 2) {
                val fillPath = Path().apply {
                    moveTo(points.first().x, size.height - padY)
                    points.forEach { lineTo(it.x, it.y) }
                    lineTo(points.last().x, size.height - padY)
                    close()
                }
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(lineColor.copy(alpha = 0.28f), Color.Transparent),
                        startY = padY,
                        endY = size.height - padY
                    )
                )

                val linePath = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    for (i in 1 until points.size) {
                        lineTo(points[i].x, points[i].y)
                    }
                }
                drawPath(
                    path = linePath,
                    color = lineColor,
                    style = Stroke(width = 5f, cap = StrokeCap.Round)
                )
            }

            points.forEach { pt ->
                drawCircle(color = lineColor, radius = 8f, center = pt)
                drawCircle(color = Color.White, radius = 3.5f, center = pt)
            }
        }
        if (labels.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(labels.first(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (labels.size > 2) {
                    Text(labels[labels.size / 2], style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (labels.size > 1) {
                    Text(labels.last(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun GlassBarChart(
    items: List<Pair<String, Float>>,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return
    val maxVal = items.maxOf { it.second }.coerceAtLeast(1f)
    val trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
        ) {
            val count = items.size
            val slotW = size.width / count
            val barW = (slotW * 0.56f).coerceIn(10f, 38f)

            items.forEachIndexed { idx, (_, value) ->
                val cx = slotW * idx + slotW / 2f
                val x = cx - barW / 2f
                val frac = (value / maxVal).coerceIn(0f, 1f)
                val barH = (frac * (size.height - 16f)).coerceAtLeast(if (value > 0f) 6f else 2f)

                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(x, 8f),
                    size = Size(barW, size.height - 16f),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(barColor, barColor.copy(alpha = 0.45f))
                    ),
                    topLeft = Offset(x, size.height - 8f - barH),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(10f, 10f)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            items.forEach { (label, _) ->
                Text(
                    text = label.take(4),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
