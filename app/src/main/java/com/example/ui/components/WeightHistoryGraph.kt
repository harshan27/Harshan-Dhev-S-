package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.WeightLogEntity

@Composable
fun WeightHistoryGraph(
    weights: List<WeightLogEntity>,
    modifier: Modifier = Modifier
) {
    if (weights.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Log weights to visualize your evolution graph",
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                fontSize = 14.sp
            )
        }
        return
    }

    val textMeasurer = rememberTextMeasurer()
    val lineColor = Color(0xFF2E7D32) // Emerald healthy green
    val fillGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF81C784).copy(alpha = 0.4f),
            Color(0xFF81C784).copy(alpha = 0.0f)
        )
    )

    // Parse weights
    val uniqueWeights = weights.distinctBy { it.dateString }.sortedBy { it.dateString }
    val pointsCount = uniqueWeights.size

    val maxWeight = (uniqueWeights.maxOf { it.weightKg } + 1).coerceAtLeast(10f)
    val minWeight = (uniqueWeights.minOf { it.weightKg } - 1).coerceAtLeast(0f)
    val range = (maxWeight - minWeight).coerceAtLeast(1f)

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .padding(horizontal = 16.dp, vertical = 24.dp)
        ) {
            val width = size.width
            val height = size.height
            val spacingX = if (pointsCount > 1) {
                width / (pointsCount - 1)
            } else {
                width
            }

            // Draw horizontal coordinate helper grid lines
            val gridLines = 4
            for (i in 0..gridLines) {
                val y = height * i / gridLines
                val labelWeight = maxWeight - (range * i / gridLines)
                drawLine(
                    color = Color.LightGray.copy(alpha = 0.3f),
                    start = Offset(0f, y),
                    end = Offset(width, y),
                    strokeWidth = 1.dp.toPx()
                )
                // Draw y-axis labels
                drawText(
                    textMeasurer = textMeasurer,
                    text = String.format("%.1f kg", labelWeight),
                    topLeft = Offset(4f, y - 10.dp.toPx()),
                    style = androidx.compose.ui.text.TextStyle(
                        fontSize = 9.sp,
                        color = Color.Gray
                    )
                )
            }

            if (pointsCount > 0) {
                val path = Path()
                val fillPath = Path()

                val coords = uniqueWeights.mapIndexed { index, weightLog ->
                    val x = if (pointsCount > 1) index * spacingX else width / 2f
                    // Calculate Y based on weight value
                    val normY = (weightLog.weightKg - minWeight) / range
                    val y = height - (normY * height)
                    Offset(x, y)
                }

                coords.forEachIndexed { index, offset ->
                    if (index == 0) {
                        path.moveTo(offset.x, offset.y)
                        fillPath.moveTo(offset.x, height)
                        fillPath.lineTo(offset.x, offset.y)
                    } else {
                        // Soft bezier curves
                        val prev = coords[index - 1]
                        val cx = (prev.x + offset.x) / 2
                        path.quadraticTo(prev.x, prev.y, cx, (prev.y + offset.y) / 2)
                        path.lineTo(offset.x, offset.y)

                        fillPath.quadraticTo(prev.x, prev.y, cx, (prev.y + offset.y) / 2)
                        fillPath.lineTo(offset.x, offset.y)
                    }

                    if (index == coords.size - 1) {
                        fillPath.lineTo(offset.x, height)
                        fillPath.close()
                    }
                }

                // Draw filled gradient under graph
                if (pointsCount > 1) {
                    drawPath(path = fillPath, brush = fillGradient)
                }

                // Draw connected line
                drawPath(
                    path = path,
                    color = lineColor,
                    style = Stroke(width = 3.dp.toPx())
                )

                // Draw dots
                coords.forEachIndexed { index, offset ->
                    drawCircle(
                        color = lineColor,
                        radius = 5.dp.toPx(),
                        center = offset
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 2.dp.toPx(),
                        center = offset
                    )

                    // Draw weight indicators directly over node
                    val weightStr = String.format("%.1f", uniqueWeights[index].weightKg)
                    drawText(
                        textMeasurer = textMeasurer,
                        text = weightStr,
                        topLeft = Offset(offset.x - 12.dp.toPx(), offset.y - 18.dp.toPx()),
                        style = androidx.compose.ui.text.TextStyle(
                            fontSize = 10.sp,
                            color = lineColor
                        )
                    )

                    // Draw date at bottom
                    val dt = uniqueWeights[index].dateString
                    val shortDate = if (dt.length >= 10) dt.substring(5) else dt // MM-DD
                    drawText(
                        textMeasurer = textMeasurer,
                        text = shortDate,
                        topLeft = Offset(offset.x - 12.dp.toPx(), height + 4.dp.toPx()),
                        style = androidx.compose.ui.text.TextStyle(
                            fontSize = 9.sp,
                            color = Color.Gray
                        )
                    )
                }
            }
        }
    }
}
