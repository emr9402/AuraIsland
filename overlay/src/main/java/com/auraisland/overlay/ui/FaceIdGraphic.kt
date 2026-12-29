package com.auraisland.overlay.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.auraisland.core.model.FaceIdStatus

/**
 * Authentic iPhone-style animated green smiling Face ID Canvas graphic
 * for the compact rounded-square Face ID card.
 */
@Composable
fun AnimatedFaceIdGraphic(
    status: FaceIdStatus,
    isAnimating: Boolean,
    modifier: Modifier = Modifier
) {
    val unlocked = status == FaceIdStatus.UNLOCKED
    val green = Color(0xFF30D158)
    val accent = if (unlocked) green else Color(0xFF5CE17A)

    val scanPulse: Float
    if (isAnimating && !unlocked) {
        val transition = rememberInfiniteTransition(label = "face_id_scan")
        val p by transition.animateFloat(
            initialValue = 0.88f,
            targetValue = 1.05f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "scan_pulse"
        )
        scanPulse = p
    } else {
        scanPulse = 1f
    }

    val smileLift by animateFloatAsState(
        targetValue = if (unlocked) 1f else 0.35f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "face_smile"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = (w * 0.072f).coerceIn(3.5f, 7.5f)
        val cornerLen = w * 0.22f
        val pad = w * 0.14f

        // Soft ambient green radial glow behind face
        drawCircle(
            brush = Brush.radialGradient(listOf(green.copy(alpha = if (unlocked) 0.32f else 0.16f), Color.Transparent)),
            radius = w * 0.56f * scanPulse,
            center = Offset(w / 2f, h / 2f)
        )

        val left = pad
        val top = pad
        val right = w - pad
        val bottom = h - pad
        val r = w * 0.13f

        // 4 rounded corner viewfinder brackets
        val bracketPath = Path().apply {
            // Top-left
            moveTo(left, top + cornerLen)
            lineTo(left, top + r)
            quadraticTo(left, top, left + r, top)
            lineTo(left + cornerLen, top)

            // Top-right
            moveTo(right - cornerLen, top)
            lineTo(right - r, top)
            quadraticTo(right, top, right, top + r)
            lineTo(right, top + cornerLen)

            // Bottom-left
            moveTo(left, bottom - cornerLen)
            lineTo(left, bottom - r)
            quadraticTo(left, bottom, left + r, bottom)
            lineTo(left + cornerLen, bottom)

            // Bottom-right
            moveTo(right - cornerLen, bottom)
            lineTo(right - r, bottom)
            quadraticTo(right, bottom, right, bottom - r)
            lineTo(right, bottom - cornerLen)
        }
        drawPath(bracketPath, color = accent, style = Stroke(width = stroke, cap = StrokeCap.Round))

        // Eyes (two crisp vertical capsules)
        val eyeY1 = h * 0.35f
        val eyeY2 = h * 0.45f
        drawLine(accent, Offset(w * 0.37f, eyeY1), Offset(w * 0.37f, eyeY2), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(accent, Offset(w * 0.63f, eyeY1), Offset(w * 0.63f, eyeY2), strokeWidth = stroke, cap = StrokeCap.Round)

        // Nose J-curve
        val nosePath = Path().apply {
            moveTo(w * 0.51f, h * 0.37f)
            lineTo(w * 0.51f, h * 0.54f)
            quadraticTo(w * 0.51f, h * 0.59f, w * 0.46f, h * 0.59f)
        }
        drawPath(nosePath, color = accent, style = Stroke(width = stroke * 0.9f, cap = StrokeCap.Round))

        // Smiling mouth arc (deepens smoothly into cheerful smile on unlock)
        val mouthLeft = w * 0.35f
        val mouthRight = w * 0.65f
        val mouthY = h * 0.65f
        val curveDepth = h * (0.06f + 0.08f * smileLift)
        val smilePath = Path().apply {
            moveTo(mouthLeft, mouthY)
            quadraticTo(w * 0.5f, mouthY + curveDepth, mouthRight, mouthY)
        }
        drawPath(smilePath, color = accent, style = Stroke(width = stroke, cap = StrokeCap.Round))
    }
}
