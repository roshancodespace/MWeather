package com.example.ui.screens

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.WeatherCondition
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset

@Composable
fun MinimalWeatherIcon(
    condition: WeatherCondition,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val strokeWidth = w * 0.06f

        when (condition) {
            WeatherCondition.CLEAR -> {
                // Outer clean circle
                val radius = w * 0.28f
                drawCircle(
                    color = color,
                    radius = radius,
                    style = Stroke(width = strokeWidth)
                )
                // Crisp radiating lines
                val rayLength = w * 0.12f
                val rayStart = radius + (w * 0.08f)
                for (i in 0 until 8) {
                    val angle = (i * 45) * (Math.PI / 180).toFloat()
                    val startX = cx + rayStart * kotlin.math.cos(angle)
                    val startY = cy + rayStart * kotlin.math.sin(angle)
                    val endX = cx + (rayStart + rayLength) * kotlin.math.cos(angle)
                    val endY = cy + (rayStart + rayLength) * kotlin.math.sin(angle)
                    
                    drawLine(
                        color = color,
                        start = Offset(startX, startY),
                        end = Offset(endX, endY),
                        strokeWidth = strokeWidth * 0.8f,
                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                }
            }
            WeatherCondition.CLOUDY -> {
                // Two overlapping clean minimalist cloud outlines
                val path = Path().apply {
                    // Small cloud on left
                    moveTo(w * 0.3f, h * 0.65f)
                    cubicTo(w * 0.2f, h * 0.65f, w * 0.2f, h * 0.45f, w * 0.35f, h * 0.45f)
                    // High arc center
                    cubicTo(w * 0.45f, h * 0.28f, w * 0.65f, h * 0.28f, w * 0.7f, h * 0.45f)
                    // Right arc
                    cubicTo(w * 0.85f, h * 0.45f, w * 0.85f, h * 0.65f, w * 0.7f, h * 0.65f)
                    close()
                }
                drawPath(
                    path = path,
                    color = color,
                    style = Stroke(width = strokeWidth, cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round)
                )
            }
            WeatherCondition.RAINY -> {
                // Cloudy outline
                val path = Path().apply {
                    moveTo(w * 0.3f, h * 0.58f)
                    cubicTo(w * 0.2f, h * 0.58f, w * 0.2f, h * 0.38f, w * 0.35f, h * 0.38f)
                    cubicTo(w * 0.45f, h * 0.22f, w * 0.65f, h * 0.22f, w * 0.7f, h * 0.38f)
                    cubicTo(w * 0.85f, h * 0.38f, w * 0.85f, h * 0.58f, w * 0.7f, h * 0.58f)
                    close()
                }
                drawPath(
                    path = path,
                    color = color,
                    style = Stroke(width = strokeWidth, cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round)
                )
                // Crisp diagonal rain lines
                val rainY = h * 0.7f
                val rainLength = h * 0.14f
                val positions = listOf(w * 0.36f, w * 0.5f, w * 0.64f)
                positions.forEach { x ->
                    drawLine(
                        color = color,
                        start = Offset(x, rainY),
                        end = Offset(x - (w * 0.05f), rainY + rainLength),
                        strokeWidth = strokeWidth * 0.7f,
                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                }
            }
            WeatherCondition.SNOWY -> {
                // Minimalist crisp geometric snowflake asterisk (no clouds)
                val len = w * 0.35f
                for (i in 0 until 4) {
                    val angle = (i * 45) * (Math.PI / 180).toFloat()
                    val dx = len * kotlin.math.cos(angle)
                    val dy = len * kotlin.math.sin(angle)
                    drawLine(
                        color = color,
                        start = Offset(cx - dx, cy - dy),
                        end = Offset(cx + dx, cy + dy),
                        strokeWidth = strokeWidth,
                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                }
                // Small matching dots
                val dotRadius = w * 0.08f
                drawCircle(color = color, radius = dotRadius * 0.6f, center = Offset(cx, cy - len * 0.7f))
                drawCircle(color = color, radius = dotRadius * 0.6f, center = Offset(cx, cy + len * 0.7f))
            }
            WeatherCondition.STORMY -> {
                // Cloud outlines
                val path = Path().apply {
                    moveTo(w * 0.3f, h * 0.55f)
                    cubicTo(w * 0.2f, h * 0.55f, w * 0.2f, h * 0.35f, w * 0.35f, h * 0.35f)
                    cubicTo(w * 0.45f, h * 0.2f, w * 0.65f, h * 0.2f, w * 0.7f, h * 0.35f)
                    cubicTo(w * 0.85f, h * 0.35f, w * 0.85f, h * 0.55f, w * 0.7f, h * 0.55f)
                    close()
                }
                drawPath(
                    path = path,
                    color = color,
                    style = Stroke(width = strokeWidth, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                )
                // Lightning bolt jagged path
                val lightning = Path().apply {
                    moveTo(w * 0.55f, h * 0.58f)
                    lineTo(w * 0.42f, h * 0.76f)
                    lineTo(w * 0.52f, h * 0.76f)
                    lineTo(w * 0.45f, h * 0.94f)
                }
                drawPath(
                    path = lightning,
                    color = color,
                    style = Stroke(width = strokeWidth * 0.8f, cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Miter)
                )
            }
            WeatherCondition.WINDY -> {
                // Dynamic wind vectors
                val lines = listOf(
                    Triple(w * 0.15f, w * 0.8f, h * 0.35f),
                    Triple(w * 0.25f, w * 0.7f, h * 0.5f),
                    Triple(w * 0.2f, w * 0.85f, h * 0.65f)
                )
                lines.forEach { (startX, endX, y) ->
                    drawLine(
                        color = color,
                        start = Offset(startX, y),
                        end = Offset(endX, y),
                        strokeWidth = strokeWidth * 0.9f,
                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                }
            }
        }
    }
}
