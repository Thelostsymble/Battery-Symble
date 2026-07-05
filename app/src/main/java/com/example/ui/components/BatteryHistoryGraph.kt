package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.BatteryRecord
import com.example.ui.theme.BorderGray
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DangerRed
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.SoftGreyText
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun BatteryHistoryGraph(
    records: List<BatteryRecord>,
    modifier: Modifier = Modifier,
    showTemperature: Boolean = false
) {
    val textMeasurer = rememberTextMeasurer()
    val axisLabelStyle = TextStyle(
        color = SoftGreyText,
        fontSize = 10.sp
    )

    if (records.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
                .padding(32.dp),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            Text(
                text = "No historical measurements recorded yet.",
                color = SoftGreyText,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        return
    }

    // Limit records to the last 20 for elegant spacing on screen
    val displayRecords = if (records.size > 30) records.takeLast(30) else records

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        ) {
            val width = size.width
            val height = size.height
            val paddingLeft = 50f
            val paddingBottom = 60f
            val paddingTop = 20f
            val paddingRight = 20f

            val graphWidth = width - paddingLeft - paddingRight
            val graphHeight = height - paddingTop - paddingBottom

            // 1. Draw Grid Lines
            val gridLines = 4
            for (i in 0..gridLines) {
                val y = paddingTop + (graphHeight / gridLines) * i
                drawLine(
                    color = BorderGray,
                    start = Offset(paddingLeft, y),
                    end = Offset(width - paddingRight, y),
                    strokeWidth = 1f
                )

                // Draw Y-axis markings (Percentage or Temperature)
                val value = if (showTemperature) {
                    val maxTemp = 50f
                    val minTemp = 15f
                    maxTemp - ((maxTemp - minTemp) / gridLines) * i
                } else {
                    100 - (100 / gridLines) * i
                }

                val label = if (showTemperature) "${value.toInt()}°C" else "$value%"
                drawText(
                    textMeasurer = textMeasurer,
                    text = label,
                    style = axisLabelStyle,
                    topLeft = Offset(10f, y - 15f)
                )
            }

            // Draw vertical guidelines
            val xGridCount = 5
            for (i in 0..xGridCount) {
                val x = paddingLeft + (graphWidth / xGridCount) * i
                drawLine(
                    color = BorderGray.copy(alpha = 0.5f),
                    start = Offset(x, paddingTop),
                    end = Offset(x, height - paddingBottom),
                    strokeWidth = 1f
                )
            }

            // 2. Plot lines
            if (displayRecords.size >= 2) {
                val minTime = displayRecords.first().timestamp
                val maxTime = displayRecords.last().timestamp
                val timeSpan = (maxTime - minTime).toFloat().coerceAtLeast(1f)

                val points = displayRecords.map { record ->
                    val x = paddingLeft + ((record.timestamp - minTime).toFloat() / timeSpan) * graphWidth
                    val y = if (showTemperature) {
                        // Temp range 15 to 50
                        val tempPercent = ((record.temperature - 15f) / 35f).coerceIn(0f, 1f)
                        height - paddingBottom - (tempPercent * graphHeight)
                    } else {
                        // Battery level range 0 to 100
                        val levelPercent = record.level / 100f
                        height - paddingBottom - (levelPercent * graphHeight)
                    }
                    Offset(x, y)
                }

                // Create path
                val path = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    for (i in 1 until points.size) {
                        // Smooth curves using bezier anchors
                        val p0 = points[i - 1]
                        val p1 = points[i]
                        val xc = (p0.x + p1.x) / 2
                        val yc = (p0.y + p1.y) / 2
                        quadraticTo(p0.x, p0.y, xc, yc)
                    }
                    lineTo(points.last().x, points.last().y)
                }

                val strokeColor = if (showTemperature) DangerRed else if (displayRecords.last().level <= 20) DangerRed else NeonGreen

                // Draw Area Gradient under the curve
                val areaPath = Path().apply {
                    addPath(path)
                    lineTo(points.last().x, height - paddingBottom)
                    lineTo(points.first().x, height - paddingBottom)
                    close()
                }

                drawPath(
                    path = areaPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            strokeColor.copy(alpha = 0.25f),
                            Color.Transparent
                        ),
                        startY = paddingTop,
                        endY = height - paddingBottom
                    )
                )

                // Draw main path line
                drawPath(
                    path = path,
                    color = strokeColor,
                    style = Stroke(width = 4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                // Draw accent circles on data points
                points.forEachIndexed { index, point ->
                    if (index % 3 == 0 || index == points.lastIndex) {
                        drawCircle(
                            color = strokeColor,
                            radius = 6f,
                            center = point
                        )
                        drawCircle(
                            color = Color.Black,
                            radius = 3f,
                            center = point
                        )
                    }
                }

                // Draw bottom time labels (X-axis)
                val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
                val labelCount = 3
                val indexStep = (displayRecords.size - 1) / (labelCount - 1)

                for (i in 0 until labelCount) {
                    val targetIndex = (i * indexStep).coerceIn(0, displayRecords.lastIndex)
                    val record = displayRecords[targetIndex]
                    val point = points[targetIndex]
                    val timeStr = sdf.format(Date(record.timestamp))

                    val textLayout = textMeasurer.measure(timeStr, style = axisLabelStyle)
                    drawText(
                        textMeasurer = textMeasurer,
                        text = timeStr,
                        style = axisLabelStyle,
                        topLeft = Offset(point.x - (textLayout.size.width / 2), height - paddingBottom + 10f)
                    )
                }
            }
        }
    }
}
