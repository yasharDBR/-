package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.util.WeatherConditionType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun DynamicWeatherBackdrop(
    condition: WeatherConditionType,
    isDay: Boolean,
    gradientColors: List<Color>,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "weather_backdrop")
    val drift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drift"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(colors = gradientColors)
            )

            // Ambient radial light orb
            if (isDay && (condition == WeatherConditionType.CLEAR || condition == WeatherConditionType.PARTLY_CLOUDY)) {
                val center = Offset(size.width * 0.18f, size.height * 0.14f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x55FFD166),
                            Color(0x18FFD166),
                            Color.Transparent
                        ),
                        center = center,
                        radius = size.minDimension * 0.55f * pulse
                    ),
                    radius = size.minDimension * 0.55f * pulse,
                    center = center
                )
            } else if (!isDay) {
                // Subtle stars for night sky
                val starSeeds = listOf(
                    0.12f to 0.08f, 0.28f to 0.15f, 0.45f to 0.06f, 0.67f to 0.12f,
                    0.85f to 0.09f, 0.19f to 0.24f, 0.74f to 0.22f, 0.91f to 0.29f,
                    0.37f to 0.19f, 0.56f to 0.27f
                )
                starSeeds.forEachIndexed { idx, (rx, ry) ->
                    val alpha = if (idx % 2 == 0) 0.35f * pulse else 0.55f / pulse
                    drawCircle(
                        color = Color.White.copy(alpha = alpha.coerceIn(0.15f, 0.75f)),
                        radius = if (idx % 3 == 0) 2.5.dp.toPx() else 1.5.dp.toPx(),
                        center = Offset(size.width * rx, size.height * ry)
                    )
                }
            }

            // Rain streaks
            if (condition == WeatherConditionType.RAIN ||
                condition == WeatherConditionType.DRIZZLE ||
                condition == WeatherConditionType.THUNDERSTORM
            ) {
                val count = if (condition == WeatherConditionType.DRIZZLE) 16 else 28
                for (i in 0 until count) {
                    val x = ((i * 0.137f + drift * 0.2f) % 1f) * size.width
                    val y = ((i * 0.29f + drift * 1.6f) % 1f) * size.height * 0.65f
                    val len = if (condition == WeatherConditionType.DRIZZLE) 14.dp.toPx() else 24.dp.toPx()
                    drawLine(
                        color = Color.White.copy(alpha = 0.16f),
                        start = Offset(x, y),
                        end = Offset(x - 6.dp.toPx(), y + len),
                        strokeWidth = 1.4.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            // Snow particles
            if (condition == WeatherConditionType.SNOW) {
                for (i in 0 until 24) {
                    val sway = sin((drift * 2 * PI + i).toDouble()).toFloat() * 12.dp.toPx()
                    val x = ((i * 0.173f) % 1f) * size.width + sway
                    val y = ((i * 0.23f + drift) % 1f) * size.height * 0.65f
                    drawCircle(
                        color = Color.White.copy(alpha = 0.35f),
                        radius = ((i % 3) + 2).dp.toPx(),
                        center = Offset(x, y)
                    )
                }
            }
        }
    }
}

@Composable
fun WeatherConditionIcon(
    condition: WeatherConditionType,
    isDay: Boolean,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        when (condition) {
            WeatherConditionType.CLEAR -> {
                if (isDay) drawSun(Offset(this.size.width * 0.5f, this.size.height * 0.5f), this.size.minDimension * 0.27f)
                else drawMoon(Offset(this.size.width * 0.5f, this.size.height * 0.5f), this.size.minDimension * 0.30f)
            }

            WeatherConditionType.PARTLY_CLOUDY -> {
                if (isDay) {
                    drawSun(Offset(this.size.width * 0.35f, this.size.height * 0.35f), this.size.minDimension * 0.18f)
                } else {
                    drawMoon(Offset(this.size.width * 0.35f, this.size.height * 0.34f), this.size.minDimension * 0.19f)
                }
                drawCloud(
                    topLeft = Offset(this.size.width * 0.18f, this.size.height * 0.36f),
                    width = this.size.width * 0.72f,
                    height = this.size.height * 0.44f,
                    color = Color(0xFFF6FAFF)
                )
            }

            WeatherConditionType.CLOUDY -> {
                drawCloud(
                    topLeft = Offset(this.size.width * 0.12f, this.size.height * 0.24f),
                    width = this.size.width * 0.62f,
                    height = this.size.height * 0.36f,
                    color = Color(0xFFD1E0EE)
                )
                drawCloud(
                    topLeft = Offset(this.size.width * 0.22f, this.size.height * 0.36f),
                    width = this.size.width * 0.68f,
                    height = this.size.height * 0.42f,
                    color = Color(0xFFF6FAFF)
                )
            }

            WeatherConditionType.FOG -> {
                drawCloud(
                    topLeft = Offset(this.size.width * 0.16f, this.size.height * 0.18f),
                    width = this.size.width * 0.68f,
                    height = this.size.height * 0.38f,
                    color = Color(0xFFE3EEF7)
                )
                val lineStroke = this.size.minDimension * 0.065f
                for (row in 0..2) {
                    val y = this.size.height * (0.66f + row * 0.12f)
                    val xStart = this.size.width * (0.16f + if (row == 1) 0.08f else 0f)
                    val xEnd = this.size.width * (0.84f - if (row == 2) 0.08f else 0f)
                    drawLine(
                        color = Color(0xFFD2E4F3),
                        start = Offset(xStart, y),
                        end = Offset(xEnd, y),
                        strokeWidth = lineStroke,
                        cap = StrokeCap.Round
                    )
                }
            }

            WeatherConditionType.DRIZZLE, WeatherConditionType.RAIN -> {
                drawCloud(
                    topLeft = Offset(this.size.width * 0.14f, this.size.height * 0.16f),
                    width = this.size.width * 0.72f,
                    height = this.size.height * 0.42f,
                    color = Color(0xFFE8F2FA)
                )
                val dropCount = if (condition == WeatherConditionType.DRIZZLE) 2 else 3
                val dropStroke = this.size.minDimension * 0.068f
                for (i in 0 until dropCount) {
                    val x = this.size.width * (0.32f + i * 0.18f)
                    drawLine(
                        color = Color(0xFF64DFDF),
                        start = Offset(x, this.size.height * 0.64f),
                        end = Offset(x - this.size.width * 0.06f, this.size.height * 0.84f),
                        strokeWidth = dropStroke,
                        cap = StrokeCap.Round
                    )
                }
            }

            WeatherConditionType.SNOW -> {
                drawCloud(
                    topLeft = Offset(this.size.width * 0.14f, this.size.height * 0.16f),
                    width = this.size.width * 0.72f,
                    height = this.size.height * 0.42f,
                    color = Color(0xFFF3F9FF)
                )
                val r = this.size.minDimension * 0.055f
                drawCircle(Color(0xFFD6F0FF), r, Offset(this.size.width * 0.34f, this.size.height * 0.72f))
                drawCircle(Color(0xFFD6F0FF), r, Offset(this.size.width * 0.50f, this.size.height * 0.82f))
                drawCircle(Color(0xFFD6F0FF), r, Offset(this.size.width * 0.66f, this.size.height * 0.72f))
            }

            WeatherConditionType.THUNDERSTORM -> {
                drawCloud(
                    topLeft = Offset(this.size.width * 0.14f, this.size.height * 0.14f),
                    width = this.size.width * 0.72f,
                    height = this.size.height * 0.42f,
                    color = Color(0xFFDCE6F2)
                )
                val bolt = Path().apply {
                    moveTo(this@Canvas.size.width * 0.54f, this@Canvas.size.height * 0.52f)
                    lineTo(this@Canvas.size.width * 0.40f, this@Canvas.size.height * 0.72f)
                    lineTo(this@Canvas.size.width * 0.52f, this@Canvas.size.height * 0.72f)
                    lineTo(this@Canvas.size.width * 0.44f, this@Canvas.size.height * 0.92f)
                    lineTo(this@Canvas.size.width * 0.64f, this@Canvas.size.height * 0.66f)
                    lineTo(this@Canvas.size.width * 0.52f, this@Canvas.size.height * 0.66f)
                    close()
                }
                drawPath(path = bolt, color = Color(0xFFFFD166))
            }
        }
    }
}

private fun DrawScope.drawSun(center: Offset, radius: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFE57F), Color(0xFFFFB703)),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )
    val rayStart = radius * 1.25f
    val rayEnd = radius * 1.56f
    val strokeWidth = (radius * 0.22f).coerceAtLeast(1.5f)
    for (i in 0 until 8) {
        val angle = (i * 45.0) * PI / 180.0
        val cosA = cos(angle).toFloat()
        val sinA = sin(angle).toFloat()
        drawLine(
            color = Color(0xFFFFD166),
            start = Offset(center.x + cosA * rayStart, center.y + sinA * rayStart),
            end = Offset(center.x + cosA * rayEnd, center.y + sinA * rayEnd),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawMoon(center: Offset, radius: Float) {
    drawArc(
        color = Color(0xFFDCE8FF),
        startAngle = 35f,
        sweepAngle = 250f,
        useCenter = false,
        topLeft = Offset(center.x - radius, center.y - radius),
        size = Size(radius * 2, radius * 2),
        style = Stroke(width = radius * 0.45f, cap = StrokeCap.Round)
    )
    drawCircle(
        color = Color(0xFFFFE8A3),
        radius = radius * 0.16f,
        center = Offset(center.x + radius * 0.55f, center.y - radius * 0.45f)
    )
}

private fun DrawScope.drawCloud(
    topLeft: Offset,
    width: Float,
    height: Float,
    color: Color
) {
    val baseHeight = height * 0.52f
    drawRoundRect(
        color = color,
        topLeft = Offset(topLeft.x, topLeft.y + height - baseHeight),
        size = Size(width, baseHeight),
        cornerRadius = CornerRadius(baseHeight / 2f, baseHeight / 2f)
    )
    drawCircle(
        color = color,
        radius = width * 0.27f,
        center = Offset(topLeft.x + width * 0.38f, topLeft.y + height * 0.42f)
    )
    drawCircle(
        color = color,
        radius = width * 0.21f,
        center = Offset(topLeft.x + width * 0.67f, topLeft.y + height * 0.50f)
    )
}
