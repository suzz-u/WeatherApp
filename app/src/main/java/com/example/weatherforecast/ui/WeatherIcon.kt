package com.example.weatherforecast.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.weatherforecast.util.WeatherKind
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val ICON_CYCLE_MS = 8000

// One full cycle of the motion: the sun turns, the cloud floats, drops fall.
private fun wave(phase: Float, offset: Float = 0f): Float =
    sin((phase * 2.0 * PI + offset).toDouble()).toFloat()

@Composable
fun WeatherIcon(
    kind: WeatherKind,
    isDay: Boolean = true,
    modifier: Modifier = Modifier,
    cloudColor: Color = Color.White,
    accentColor: Color = Color(0xFFFFD166),
    precipitationColor: Color = Color(0xFF9BD7FF),
    animated: Boolean = false,
) {
    if (animated) {
        val transition = rememberInfiniteTransition(label = "weather-icon")
        val phase = transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = ICON_CYCLE_MS, easing = LinearEasing),
            ),
            label = "phase",
        )
        WeatherIconCanvas(kind, isDay, modifier, cloudColor, accentColor, precipitationColor) { phase.value }
    } else {
        WeatherIconCanvas(kind, isDay, modifier, cloudColor, accentColor, precipitationColor) { 0f }
    }
}

@Composable
private fun WeatherIconCanvas(
    kind: WeatherKind,
    isDay: Boolean,
    modifier: Modifier,
    cloudColor: Color,
    accentColor: Color,
    precipitationColor: Color,
    phase: () -> Float,
) {
    Canvas(modifier = modifier) {
        val t = phase()
        val unit = size.minDimension
        val cx = size.width / 2f
        val cy = size.height / 2f
        val turn = t * (PI / 4.0).toFloat()
        val float = wave(t) * unit * 0.012f

        when (kind) {
            WeatherKind.SUNNY -> if (isDay) {
                drawSun(Offset(cx, cy), unit * 0.22f, accentColor, unit, turn)
            } else {
                drawNight(Offset(cx, cy), unit, accentColor, t)
            }

            WeatherKind.PARTLY_CLOUDY -> {
                if (isDay) {
                    drawSun(
                        center = Offset(cx - unit * 0.17f, cy - unit * 0.17f),
                        radius = unit * 0.15f,
                        color = accentColor,
                        unit = unit,
                        turn = turn,
                    )
                } else {
                    drawMoon(Offset(cx - unit * 0.17f, cy - unit * 0.18f), unit * 0.14f, accentColor)
                }
                drawCloud(Offset(cx + unit * 0.04f, cy + unit * 0.10f + float), unit * 0.82f, cloudColor)
            }

            WeatherKind.CLOUDY -> drawCloud(Offset(cx, cy + unit * 0.02f + float), unit * 0.94f, cloudColor)

            WeatherKind.FOG -> {
                drawCloud(Offset(cx, cy - unit * 0.10f + float), unit * 0.82f, cloudColor)
                drawFog(Offset(cx, cy + unit * 0.28f), unit, cloudColor, t)
            }

            WeatherKind.RAIN -> {
                drawCloud(Offset(cx, cy - unit * 0.08f + float), unit * 0.88f, cloudColor)
                drawRain(Offset(cx, cy + unit * 0.25f), unit, precipitationColor, t)
            }

            WeatherKind.SNOW -> {
                drawCloud(Offset(cx, cy - unit * 0.08f + float), unit * 0.88f, cloudColor)
                drawSnow(Offset(cx, cy + unit * 0.29f), unit, precipitationColor, t)
            }

            WeatherKind.THUNDER -> {
                drawCloud(Offset(cx, cy - unit * 0.10f + float), unit * 0.88f, cloudColor)
                drawLightning(Offset(cx, cy + unit * 0.22f), unit, accentColor, t)
            }

            WeatherKind.UNKNOWN -> drawCloud(Offset(cx, cy + float), unit * 0.92f, cloudColor)
        }
    }
}

private fun DrawScope.drawSun(
    center: Offset,
    radius: Float,
    color: Color,
    unit: Float,
    turn: Float = 0f,
) {
    drawCircle(color = color, radius = radius, center = center)

    val rayStart = radius * 1.35f
    val rayEnd = radius * 1.85f
    val stroke = (unit * 0.032f).coerceAtLeast(1.2f)
    for (index in 0 until 8) {
        val angle = index * PI / 4.0 + turn
        val dx = cos(angle).toFloat()
        val dy = sin(angle).toFloat()
        drawLine(
            color = color,
            start = Offset(center.x + dx * rayStart, center.y + dy * rayStart),
            end = Offset(center.x + dx * rayEnd, center.y + dy * rayEnd),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawNight(center: Offset, unit: Float, moonColor: Color, phase: Float) {
    drawMoon(center, unit * 0.20f, moonColor)
    val firstStar = 0.55f + 0.45f * (0.5f + 0.5f * wave(phase, 0.4f))
    val secondStar = 0.45f + 0.45f * (0.5f + 0.5f * wave(phase, 2.3f))
    drawStar(Offset(center.x + unit * 0.31f, center.y - unit * 0.24f), unit * 0.04f, Color.White.copy(alpha = firstStar))
    drawStar(Offset(center.x - unit * 0.29f, center.y + unit * 0.21f), unit * 0.028f, Color.White.copy(alpha = secondStar))
}

private fun DrawScope.drawMoon(center: Offset, radius: Float, color: Color) {
    drawCircle(color = color, radius = radius, center = center)
    drawCircle(
        color = Color.White.copy(alpha = 0.22f),
        radius = radius * 0.22f,
        center = Offset(center.x - radius * 0.28f, center.y - radius * 0.25f),
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.16f),
        radius = radius * 0.16f,
        center = Offset(center.x + radius * 0.30f, center.y + radius * 0.30f),
    )
}

private fun DrawScope.drawStar(center: Offset, radius: Float, color: Color) {
    val sparkle = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + radius * 0.45f, center.y)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - radius * 0.45f, center.y)
        close()
    }
    drawPath(path = sparkle, color = color)
}

// One outline for every cloud: a flat base with two soft crowns, in the shape
// the Material icons draw. Circles piled up left the silhouette lopsided, because
// each crown swallowed part of the next one.
private fun cloudPath(center: Offset, width: Float): Path {
    val k = width / 24f
    val left = center.x - width / 2f
    val top = center.y - 12f * k
    fun x(value: Float) = left + value * k
    fun y(value: Float) = top + value * k
    return Path().apply {
        moveTo(x(19.35f), y(10.04f))
        cubicTo(x(18.67f), y(6.59f), x(15.64f), y(4f), x(12f), y(4f))
        cubicTo(x(9.11f), y(4f), x(6.6f), y(5.64f), x(5.35f), y(8.04f))
        cubicTo(x(2.34f), y(8.36f), x(0f), y(10.91f), x(0f), y(14f))
        cubicTo(x(0f), y(17.31f), x(2.69f), y(20f), x(6f), y(20f))
        lineTo(x(19f), y(20f))
        cubicTo(x(21.76f), y(20f), x(24f), y(17.76f), x(24f), y(15f))
        cubicTo(x(24f), y(12.36f), x(21.95f), y(10.22f), x(19.35f), y(10.04f))
        close()
    }
}

private fun DrawScope.drawCloud(center: Offset, scale: Float, color: Color) {
    drawPath(path = cloudPath(center, scale * 0.86f), color = color)
}

private fun DrawScope.drawRain(center: Offset, unit: Float, color: Color, phase: Float) {
    val stroke = (unit * 0.032f).coerceAtLeast(1.2f)
    val travel = unit * 0.08f
    for (index in -1..1) {
        val dropPhase = (phase * 2f + (index + 1) / 3f + 0.12f) % 1f
        val alpha = sin(dropPhase * PI).toFloat().coerceIn(0f, 1f)
        val x = center.x + index * unit * 0.20f
        val y = center.y + dropPhase * travel
        drawLine(
            color = color.copy(alpha = color.alpha * alpha),
            start = Offset(x, y),
            end = Offset(x - unit * 0.055f, y + unit * 0.16f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawSnow(center: Offset, unit: Float, color: Color, phase: Float) {
    val travel = unit * 0.10f
    for (index in -1..1) {
        val flakePhase = (phase + (index + 1) / 3f + 0.10f) % 1f
        val alpha = sin(flakePhase * PI).toFloat().coerceIn(0f, 1f)
        val y = center.y - unit * 0.02f + flakePhase * travel
        val sway = wave(phase, index * 1.3f) * unit * 0.018f
        drawSnowflake(
            center = Offset(center.x + index * unit * 0.20f + sway, y),
            radius = unit * 0.055f,
            color = color.copy(alpha = color.alpha * alpha),
            rotation = phase * (PI / 3.0).toFloat(),
        )
    }
}

private fun DrawScope.drawSnowflake(center: Offset, radius: Float, color: Color, rotation: Float = 0f) {
    val stroke = (radius * 0.32f).coerceAtLeast(1f)
    for (index in 0 until 3) {
        val angle = index * PI / 3.0 + rotation
        val dx = cos(angle).toFloat() * radius
        val dy = sin(angle).toFloat() * radius
        drawLine(
            color = color,
            start = Offset(center.x - dx, center.y - dy),
            end = Offset(center.x + dx, center.y + dy),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawFog(center: Offset, unit: Float, color: Color, phase: Float) {
    val widths = listOf(0.50f, 0.34f, 0.44f)
    val stroke = (unit * 0.032f).coerceAtLeast(1.2f)
    widths.forEachIndexed { index, width ->
        val y = center.y + index * unit * 0.10f
        val shift = wave(phase, index * 1.6f) * unit * 0.05f
        drawLine(
            color = color.copy(alpha = color.alpha * 0.82f),
            start = Offset(center.x - unit * width / 2f + shift, y),
            end = Offset(center.x + unit * width / 2f + shift, y),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawLightning(center: Offset, unit: Float, color: Color, phase: Float) {
    val crest = 0.5f + 0.5f * cos((phase * 4.0 * PI).toDouble()).toFloat()
    val pulse = 0.45f + 0.55f * crest * crest * crest
    val bolt = Path().apply {
        moveTo(center.x + unit * 0.02f, center.y - unit * 0.14f)
        lineTo(center.x - unit * 0.12f, center.y + unit * 0.12f)
        lineTo(center.x + unit * 0.01f, center.y + unit * 0.10f)
        lineTo(center.x - unit * 0.06f, center.y + unit * 0.33f)
        lineTo(center.x + unit * 0.16f, center.y + unit * 0.03f)
        lineTo(center.x + unit * 0.04f, center.y + unit * 0.05f)
        close()
    }
    drawPath(path = bolt, color = color.copy(alpha = color.alpha * pulse))
}


enum class MetricGlyph { HUMIDITY, WIND, RAIN, GAUGE, SUN, CLOUD, CLOCK, THERMOMETER }

@Composable
fun MetricIcon(
    glyph: MetricGlyph,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val unit = size.minDimension
        val center = Offset(size.width / 2f, size.height / 2f)
        when (glyph) {
            MetricGlyph.HUMIDITY -> drawDroplet(center, unit, color)
            MetricGlyph.WIND -> drawWindGlyph(center, unit, color)
            MetricGlyph.RAIN -> drawRainGlyph(center, unit, color)
            MetricGlyph.GAUGE -> drawGaugeGlyph(center, unit, color)
            MetricGlyph.SUN -> drawSunGlyph(center, unit, color)
            MetricGlyph.CLOUD -> drawCloudGlyph(center, unit, color)
            MetricGlyph.CLOCK -> drawClockGlyph(center, unit, color)
            MetricGlyph.THERMOMETER -> drawThermometerGlyph(center, unit, color)
        }
    }
}

private fun DrawScope.drawClockGlyph(center: Offset, unit: Float, color: Color) {
    val radius = unit * 0.38f
    val stroke = (unit * 0.09f).coerceAtLeast(1.1f)
    drawCircle(color = color, radius = radius, center = center, style = Stroke(width = stroke))
    drawLine(
        color = color,
        start = center,
        end = Offset(center.x, center.y - radius * 0.52f),
        strokeWidth = stroke,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = color,
        start = center,
        end = Offset(center.x + radius * 0.42f, center.y + radius * 0.2f),
        strokeWidth = stroke,
        cap = StrokeCap.Round,
    )
}

private fun DrawScope.drawThermometerGlyph(center: Offset, unit: Float, color: Color) {
    val stroke = (unit * 0.10f).coerceAtLeast(1.1f)
    val bulbCenter = Offset(center.x, center.y + unit * 0.26f)
    drawLine(
        color = color,
        start = Offset(center.x, center.y - unit * 0.40f),
        end = bulbCenter,
        strokeWidth = stroke,
        cap = StrokeCap.Round,
    )
    drawCircle(
        color = color,
        radius = unit * 0.17f,
        center = bulbCenter,
    )
    val tick = (unit * 0.06f).coerceAtLeast(1f)
    listOf(-0.22f, -0.04f).forEach { offsetY ->
        val y = center.y + unit * offsetY
        drawLine(
            color = color,
            start = Offset(center.x + unit * 0.17f, y),
            end = Offset(center.x + unit * 0.30f, y),
            strokeWidth = tick,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawDroplet(center: Offset, unit: Float, color: Color) {
    val radius = unit * 0.28f
    // The drop is taller above its middle than below, so it is drawn a little
    // low to sit optically on the row's text.
    val c = Offset(center.x, center.y + unit * 0.10f)
    val path = Path().apply {
        moveTo(c.x, c.y - unit * 0.46f)
        cubicTo(
            c.x + radius * 1.5f, c.y - radius * 0.1f,
            c.x + radius, c.y + radius * 0.9f,
            c.x, c.y + radius * 0.9f,
        )
        cubicTo(
            c.x - radius, c.y + radius * 0.9f,
            c.x - radius * 1.5f, c.y - radius * 0.1f,
            c.x, c.y - unit * 0.46f,
        )
        close()
    }
    drawPath(path = path, color = color)
}

private fun DrawScope.drawWindGlyph(center: Offset, unit: Float, color: Color) {
    val stroke = (unit * 0.11f).coerceAtLeast(1.1f)
    val startX = center.x - unit * 0.42f
    val rows = listOf(-0.28f to 0.40f, 0f to 0.26f, 0.28f to 0.34f)
    rows.forEach { (offsetY, endFraction) ->
        val y = center.y + unit * offsetY
        drawLine(
            color = color,
            start = Offset(startX, y),
            end = Offset(startX + unit * endFraction, y),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
    drawArc(
        color = color,
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(startX + unit * 0.26f - unit * 0.10f, center.y - unit * 0.10f),
        size = Size(unit * 0.20f, unit * 0.20f),
        style = Stroke(width = stroke, cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawRainGlyph(center: Offset, unit: Float, color: Color) {
    val stroke = (unit * 0.11f).coerceAtLeast(1.1f)
    for (index in -1..1) {
        val x = center.x + index * unit * 0.28f
        drawLine(
            color = color,
            start = Offset(x, center.y - unit * 0.28f),
            end = Offset(x - unit * 0.14f, center.y + unit * 0.28f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}


private fun DrawScope.drawGaugeGlyph(center: Offset, unit: Float, color: Color) {
    val stroke = (unit * 0.10f).coerceAtLeast(1.1f)
    val radius = unit * 0.34f
    // Only the top half of the dial is drawn, so the pivot sits below the
    // centre to leave the arc centred on the row's text.
    val pivotY = center.y + unit * 0.17f
    drawArc(
        color = color.copy(alpha = 0.45f),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(center.x - radius, pivotY - radius),
        size = Size(radius * 2f, radius * 2f),
        style = Stroke(width = stroke, cap = StrokeCap.Round),
    )
    val angle = 325.0 * PI / 180.0
    drawLine(
        color = color,
        start = Offset(center.x, pivotY),
        end = Offset(
            center.x + radius * 0.72f * cos(angle).toFloat(),
            pivotY + radius * 0.72f * sin(angle).toFloat(),
        ),
        strokeWidth = stroke,
        cap = StrokeCap.Round,
    )
}

private fun DrawScope.drawSunGlyph(center: Offset, unit: Float, color: Color) {
    val radius = unit * 0.17f
    drawCircle(color = color, radius = radius, center = center)

    val stroke = (unit * 0.09f).coerceAtLeast(1.1f)
    for (index in 0 until 8) {
        val angle = index * PI / 4.0
        val start = radius * 1.5f
        val end = radius * 1.95f
        drawLine(
            color = color,
            start = Offset(center.x + cos(angle).toFloat() * start, center.y + sin(angle).toFloat() * start),
            end = Offset(center.x + cos(angle).toFloat() * end, center.y + sin(angle).toFloat() * end),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawCloudGlyph(center: Offset, unit: Float, color: Color) {
    drawPath(path = cloudPath(center, unit * 0.88f), color = color)
}


@Composable
fun ClockIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        val stroke = (radius * 0.14f).coerceAtLeast(1.2f)

        drawCircle(
            color = color,
            radius = radius * 0.86f,
            center = center,
            style = Stroke(width = stroke),
        )
        drawLine(
            color = color,
            start = center,
            end = Offset(center.x, center.y - radius * 0.48f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = center,
            end = Offset(center.x + radius * 0.38f, center.y + radius * 0.18f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawCircle(color = color, radius = stroke * 1.3f, center = center)
    }
}
