package com.auraisland.overlay.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.dp
import com.auraisland.core.model.ChargingAnimationStyle
import kotlin.math.PI
import kotlin.math.sin

/**
 * 4 hardware-accelerated charging animations for Compact & Expanded Dynamic Island:
 * - FLUID_WAVE: Liquid wave filling to current battery percentage
 * - NEON_RING: Glowing rotating energy ring
 * - SPARKLE_PARTICLES: Rising luminous energy particles
 * - CLASSIC_IOS_BATTERY: Crisp iOS green battery bar
 */
@Composable
fun ChargingIndicatorCanvas(
    level: Int,
    style: ChargingAnimationStyle,
    accentColor: Color,
    isCharging: Boolean,
    isAnimating: Boolean,
    modifier: Modifier = Modifier
) {
    val fraction = (level.coerceIn(0, 100)) / 100f
    val progress: Float
    if (isAnimating && isCharging) {
        val transition = rememberInfiniteTransition(label = "charging_anim")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1900, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "charge_progress"
        )
        progress = p
    } else {
        progress = 0.25f
    }

    when (style) {
        ChargingAnimationStyle.FLUID_WAVE -> FluidWaveBattery(fraction, progress, accentColor, modifier)
        ChargingAnimationStyle.NEON_RING -> NeonRingBattery(fraction, progress, accentColor, modifier)
        ChargingAnimationStyle.SPARKLE_PARTICLES -> SparkleBattery(fraction, progress, accentColor, modifier)
        ChargingAnimationStyle.CLASSIC_IOS_BATTERY -> ClassicIosBattery(fraction, accentColor, modifier)
    }
}

@Composable
private fun FluidWaveBattery(
    fraction: Float,
    progress: Float,
    color: Color,
    modifier: Modifier
) {
    val outline = remember { Path() }
    val wavePath = remember { Path() }

    Canvas(modifier = modifier) {
        val stroke = 2.dp.toPx()
        val rectW = size.width
        val rectH = size.height
        val cr = rectH / 3f

        outline.reset()
        outline.addRoundRect(
            androidx.compose.ui.geometry.RoundRect(
                left = stroke / 2f,
                top = stroke / 2f,
                right = rectW - stroke / 2f,
                bottom = rectH - stroke / 2f,
                cornerRadius = CornerRadius(cr, cr)
            )
        )

        // Background shell
        drawRoundRect(
            color = color.copy(alpha = 0.16f),
            size = Size(rectW, rectH),
            cornerRadius = CornerRadius(cr, cr)
        )

        clipPath(outline) {
            val fillTop = rectH * (1f - fraction.coerceAtLeast(0.12f))
            val amp = (rectH * 0.11f).coerceAtLeast(2.5f)
            wavePath.reset()
            wavePath.moveTo(0f, rectH)
            var x = 0f
            while (x <= rectW + 4f) {
                val y = fillTop + sin((x / rectW * 2.5f * PI) + progress * 2f * PI).toFloat() * amp
                wavePath.lineTo(x, y)
                x += 4f
            }
            wavePath.lineTo(rectW, rectH)
            wavePath.close()
            drawPath(
                path = wavePath,
                brush = Brush.verticalGradient(
                    listOf(color.copy(alpha = 0.95f), color.copy(alpha = 0.65f))
                )
            )
        }

        drawRoundRect(
            color = color.copy(alpha = 0.65f),
            topLeft = Offset(stroke / 2f, stroke / 2f),
            size = Size(rectW - stroke, rectH - stroke),
            cornerRadius = CornerRadius(cr, cr),
            style = Stroke(width = stroke * 0.7f)
        )
    }
}

@Composable
private fun NeonRingBattery(
    fraction: Float,
    progress: Float,
    color: Color,
    modifier: Modifier
) {
    Canvas(modifier = modifier) {
        val stroke = (size.minDimension * 0.15f).coerceIn(2.5f, 7f)
        val inset = stroke / 2f
        val arcSize = Size(size.width - stroke, size.height - stroke)

        drawArc(
            color = color.copy(alpha = 0.22f),
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )

        drawArc(
            brush = Brush.sweepGradient(
                listOf(color.copy(alpha = 0.35f), color, Color.White, color)
            ),
            startAngle = -90f + progress * 360f,
            sweepAngle = (fraction * 360f).coerceAtLeast(36f),
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun SparkleBattery(
    fraction: Float,
    progress: Float,
    color: Color,
    modifier: Modifier
) {
    Canvas(modifier = modifier) {
        val cr = size.height * 0.35f
        drawRoundRect(
            color = color.copy(alpha = 0.18f),
            size = size,
            cornerRadius = CornerRadius(cr, cr)
        )
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(color.copy(alpha = 0.8f), color)),
            size = Size(size.width * fraction.coerceAtLeast(0.15f), size.height),
            cornerRadius = CornerRadius(cr, cr)
        )

        // Rising luminous particles
        val particleCount = 6
        for (i in 0 until particleCount) {
            val offsetT = (progress + i * (1f / particleCount)) % 1f
            val px = size.width * ((i * 0.19f + 0.12f) % 0.86f)
            val py = size.height * (1f - offsetT)
            val radius = (1f - offsetT) * (size.minDimension * 0.11f).coerceAtLeast(1.8f) + 0.8f
            drawCircle(
                color = Color.White.copy(alpha = (1f - offsetT) * 0.9f),
                radius = radius,
                center = Offset(px, py)
            )
        }
    }
}

@Composable
private fun ClassicIosBattery(
    fraction: Float,
    color: Color,
    modifier: Modifier
) {
    Canvas(modifier = modifier) {
        val capWidth = (size.width * 0.08f).coerceIn(2f, 6f)
        val bodyWidth = size.width - capWidth - 2f
        val stroke = 1.6.dp.toPx()
        val cr = size.height * 0.28f

        // Battery body outline
        drawRoundRect(
            color = Color.White.copy(alpha = 0.45f),
            topLeft = Offset(stroke / 2f, stroke / 2f),
            size = Size(bodyWidth - stroke, size.height - stroke),
            cornerRadius = CornerRadius(cr, cr),
            style = Stroke(width = stroke)
        )

        // Battery inner fill
        val pad = stroke * 1.45f
        val fillMaxW = (bodyWidth - pad * 2f).coerceAtLeast(1f)
        drawRoundRect(
            color = color,
            topLeft = Offset(pad, pad),
            size = Size(fillMaxW * fraction.coerceAtLeast(0.1f), (size.height - pad * 2f).coerceAtLeast(1f)),
            cornerRadius = CornerRadius(cr * 0.55f, cr * 0.55f)
        )

        // Battery terminal cap
        val capH = size.height * 0.42f
        drawRoundRect(
            color = Color.White.copy(alpha = 0.45f),
            topLeft = Offset(bodyWidth + 2f, (size.height - capH) / 2f),
            size = Size(capWidth, capH),
            cornerRadius = CornerRadius(capWidth / 2f, capWidth / 2f)
        )
    }
}

/**
 * Full-card background liquid green wave glow flowing smoothly from the right edge
 * for the redesigned Expanded Charging Card.
 */
@Composable
fun ChargingRightWaveGlow(
    level: Int,
    accentColor: Color,
    isCharging: Boolean,
    isAnimating: Boolean,
    modifier: Modifier = Modifier
) {
    val phase: Float
    if (isAnimating && isCharging) {
        val transition = rememberInfiniteTransition(label = "charge_right_wave")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2400, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "right_wave_phase"
        )
        phase = p
    } else {
        phase = 0.6f
    }

    val fillRatio = (level.coerceIn(12, 100) / 100f)
    val wavePath = remember { Path() }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val waveStartX = w * (1f - (fillRatio * 0.58f).coerceIn(0.24f, 0.62f))
        val amp = (w * 0.032f).coerceAtLeast(6f)

        // Ambient soft right-edge glow
        drawRect(
            brush = Brush.horizontalGradient(
                0.0f to Color.Transparent,
                0.45f to accentColor.copy(alpha = 0.08f),
                1.0f to accentColor.copy(alpha = 0.36f)
            )
        )

        // Flowing liquid green wave silhouette from right
        wavePath.reset()
        wavePath.moveTo(w, 0f)
        var y = 0f
        while (y <= h + 4f) {
            val waveX = waveStartX + sin((y / h * 2.4f * PI) + phase).toFloat() * amp
            wavePath.lineTo(waveX, y)
            y += 5f
        }
        wavePath.lineTo(w, h)
        wavePath.close()
        drawPath(
            path = wavePath,
            brush = Brush.horizontalGradient(
                colorStops = arrayOf(
                    0.0f to accentColor.copy(alpha = 0.14f),
                    0.5f to accentColor.copy(alpha = 0.28f),
                    1.0f to accentColor.copy(alpha = 0.48f)
                ),
                startX = waveStartX - amp,
                endX = w
            )
        )
    }
}

