package com.auraisland.overlay.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/**
 * Smooth organic multi-bar audio visualizer tinted with the album art's dominant color.
 * Stops animating completely when paused, idle, or screen is off.
 */
@Composable
fun AudioVisualizer(
    isPlaying: Boolean,
    accentColor: Color,
    barCount: Int = 5,
    modifier: Modifier = Modifier
) {
    val phase: Float
    if (isPlaying) {
        val transition = rememberInfiniteTransition(label = "audio_viz")
        val animated by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "viz_phase"
        )
        phase = animated
    } else {
        phase = 0f
    }

    Canvas(modifier = modifier) {
        val spacing = size.width / (barCount * 2f - 1f).coerceAtLeast(1f)
        val barWidth = spacing.coerceAtLeast(2.2f)
        val maxHeight = size.height
        val centerY = maxHeight / 2f

        for (i in 0 until barCount) {
            val weight = when {
                !isPlaying -> 0.22f
                else -> {
                    val wave = abs(sin(phase + i * 0.95f))
                    val secondary = abs(sin(phase * 1.6f + i * 1.4f))
                    (0.24f + (wave * 0.48f + secondary * 0.28f)).coerceIn(0.22f, 0.98f)
                }
            }
            val barHeight = maxHeight * weight
            val left = i * spacing * 2f
            drawRoundRect(
                color = accentColor.copy(alpha = if (isPlaying) 0.95f else 0.48f),
                topLeft = Offset(x = left, y = centerY - barHeight / 2f),
                size = Size(width = barWidth, height = barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}
