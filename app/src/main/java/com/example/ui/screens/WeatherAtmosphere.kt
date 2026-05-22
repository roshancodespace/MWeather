package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.data.model.WeatherCondition
import kotlin.random.Random

@Composable
fun WeatherAtmosphere(
    condition: WeatherCondition,
    colors: List<Color>,
    modifier: Modifier = Modifier
) {
    // Continuous infinity state for micro-interactions/particle animation trigger
    val infiniteTransition = rememberInfiniteTransition(label = "AtmosphereInfinite")
    
    val pulseProg by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "atmosphere_pulse"
    )

    when (condition) {
        WeatherCondition.CLEAR -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                // Subtle breathing warm core circle in the top right
                val centerOffset = Offset(size.width * 0.85f, size.height * 0.18f)
                val baseRadius = size.width * 0.28f
                val scale = 1f + 0.05f * kotlin.math.sin(pulseProg * 2 * kotlin.math.PI.toFloat())
                
                drawCircle(
                    color = colors.last().copy(alpha = 0.08f),
                    radius = baseRadius * scale,
                    center = centerOffset
                )
                drawCircle(
                    color = colors.last().copy(alpha = 0.15f),
                    radius = baseRadius * 0.6f * scale,
                    center = centerOffset
                )
            }
        }
        WeatherCondition.RAINY, WeatherCondition.STORMY -> {
            val particles = remember(condition) {
                List(25) {
                    RainParticle(
                        xPercent = Random.nextFloat(),
                        yPercent = Random.nextFloat(),
                        length = 30f + Random.nextFloat() * 40f,
                        speed = 0.015f + Random.nextFloat() * 0.012f
                    )
                }
            }
            
            Canvas(modifier = modifier.fillMaxSize()) {
                val lineColor = Color.White.copy(alpha = if (condition == WeatherCondition.STORMY) 0.25f else 0.18f)
                particles.forEach { p ->
                    // Calculate active dynamic offset
                    val activeYPercent = (p.yPercent + pulseProg * p.speed * 80f) % 1.0f
                    val x = p.xPercent * size.width
                    val y = activeYPercent * size.height
                    
                    drawLine(
                        color = lineColor,
                        start = Offset(x, y),
                        end = Offset(x - 5f, y + p.length),
                        strokeWidth = 2.5f
                    )
                }
            }
        }
        WeatherCondition.SNOWY -> {
            val particles = remember {
                List(20) {
                    SnowParticle(
                        xPercent = Random.nextFloat(),
                        yPercent = Random.nextFloat(),
                        radius = 4f + Random.nextFloat() * 6f,
                        speed = 0.005f + Random.nextFloat() * 0.006f,
                        driftAmplitude = 10f + Random.nextFloat() * 20f
                    )
                }
            }
            Canvas(modifier = modifier.fillMaxSize()) {
                particles.forEach { p ->
                    val activeYPercent = (p.yPercent + pulseProg * p.speed * 40f) % 1.0f
                    val drift = p.driftAmplitude * kotlin.math.sin(pulseProg * 2 * kotlin.math.PI.toFloat() + p.xPercent * 10f)
                    val x = (p.xPercent * size.width + drift) % size.width
                    val y = activeYPercent * size.height
                    
                    drawCircle(
                        color = Color.White.copy(alpha = 0.45f),
                        radius = p.radius,
                        center = Offset(x, y)
                    )
                }
            }
        }
        WeatherCondition.WINDY -> {
            val particles = remember {
                List(8) {
                    WindParticle(
                        xPercent = Random.nextFloat(),
                        yPercent = Random.nextFloat() * 0.8f + 0.1f,
                        length = 150f + Random.nextFloat() * 180f,
                        speed = 0.015f + Random.nextFloat() * 0.015f
                    )
                }
            }
            Canvas(modifier = modifier.fillMaxSize()) {
                particles.forEach { p ->
                    val activeXPercent = (p.xPercent + pulseProg * p.speed * 50f) % 1.0f
                    val x = activeXPercent * size.width
                    val y = p.yPercent * size.height
                    
                    drawLine(
                        color = Color.White.copy(alpha = 0.08f),
                        start = Offset(x, y),
                        end = Offset(x + p.length, y),
                        strokeWidth = 6f
                    )
                }
            }
        }
        WeatherCondition.CLOUDY -> {
            // Calm drifting cloud vector elements in the background
            Canvas(modifier = modifier.fillMaxSize()) {
                val cloudColor = colors.last().copy(alpha = 0.06f)
                val driftX1 = (pulseProg * size.width * 0.05f) % size.width
                val driftX2 = (-pulseProg * size.width * 0.03f) % size.width
                
                // Draw large calm oval representing background clouds
                drawOval(
                    color = cloudColor,
                    topLeft = Offset(-100f + driftX1, size.height * 0.05f),
                    size = androidx.compose.ui.geometry.Size(size.width * 0.6f, size.height * 0.22f)
                )

                drawOval(
                    color = cloudColor,
                    topLeft = Offset(size.width * 0.5f + driftX2, size.height * 0.15f),
                    size = androidx.compose.ui.geometry.Size(size.width * 0.5f, size.height * 0.18f)
                )
            }
        }
    }
}

private data class RainParticle(
    val xPercent: Float,
    val yPercent: Float,
    val length: Float,
    val speed: Float
)

private data class SnowParticle(
    val xPercent: Float,
    val yPercent: Float,
    val radius: Float,
    val speed: Float,
    val driftAmplitude: Float
)

private data class WindParticle(
    val xPercent: Float,
    val yPercent: Float,
    val length: Float,
    val speed: Float
)
