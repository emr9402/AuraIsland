package com.auraisland.overlay.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

/**
 * Android 13+/iOS-inspired squiggly (wavy) media seekbar.
 * Smoothly waves while playing and flattens to a crisp straight line when paused or reduce-motion is enabled.
 */
@Composable
fun SquigglySeekbar(
    progress: Float,
    isPlaying: Boolean,
    squigglyEnabled: Boolean,
    accentColor: Color,
    onSeek: (Float) -> Unit,
    onSeekFinished: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val clampedProgress = progress.coerceIn(0f, 1f)
    val amplitudeFactor by animateFloatAsState(
        targetValue = if (isPlaying && squigglyEnabled) 1f else 0f,
        animationSpec = tween(durationMillis = 360),
        label = "squiggly_amp"
    )

    val phase: Float
    if (isPlaying && squigglyEnabled) {
        val transition = rememberInfiniteTransition(label = "squiggly_wave")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1400, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "wave_phase"
        )
        phase = p
    } else {
        phase = 0f
    }

    val wavePath = remember { Path() }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(24.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val frac = (offset.x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                    onSeek(frac)
                    onSeekFinished()
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragEnd = { onSeekFinished() }
                ) { change, _ ->
                    change.consume()
                    val frac = (change.position.x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                    onSeek(frac)
                }
            }
    ) {
        val centerY = size.height / 2f
        val strokeWidth = 3.dp.toPx()
        val activeX = size.width * clampedProgress

        // Inactive track
        drawLine(
            color = Color.White.copy(alpha = 0.24f),
            start = Offset(activeX, centerY),
            end = Offset(size.width, centerY),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )

        // Active track (squiggly wave when playing)
        if (activeX > 1f) {
            if (amplitudeFactor < 0.05f) {
                drawLine(
                    color = accentColor,
                    start = Offset(0f, centerY),
                    end = Offset(activeX, centerY),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
            } else {
                wavePath.reset()
                val wavelengthPx = 22.dp.toPx()
                val maxAmp = 3.2.dp.toPx() * amplitudeFactor
                wavePath.moveTo(0f, centerY)
                var x = 0f
                val step = 3f
                while (x <= activeX) {
                    val edgeTaper = ((activeX - x) / 14f).coerceIn(0f, 1f)
                    val y = centerY + sin((x / wavelengthPx) * 2f * PI + phase).toFloat() * maxAmp * edgeTaper
                    wavePath.lineTo(x, y)
                    x += step
                }
                drawPath(
                    path = wavePath,
                    color = accentColor,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
        }

        // Crisp circular thumb
        drawCircle(
            color = Color.White,
            radius = 5.5.dp.toPx(),
            center = Offset(activeX.coerceIn(5.5.dp.toPx(), (size.width - 5.5.dp.toPx()).coerceAtLeast(5.5.dp.toPx())), centerY)
        )
    }
}
