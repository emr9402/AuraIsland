package com.auraisland.overlay.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import com.auraisland.core.model.FaceIdStatus
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * 2-stage Face ID graphic for Large Card mode:
 * 1. SCANNING: Rotating green 3D wireframe globe (latitudes + rotating longitudes).
 * 2. UNLOCKED: Smooth morph into crisp smiling green Face ID brackets & face.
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

    val unlockMorph by animateFloatAsState(
        targetValue = if (unlocked) 1f else 0f,
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "face_unlock_morph"
    )

    val globeRotation: Float
    if (isAnimating && unlockMorph < 0.99f) {
        val transition = rememberInfiniteTransition(label = "face_id_globe")
        val r by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2400, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "globe_rot"
        )
        globeRotation = r
    } else {
        globeRotation = 0.4f
    }

    val bracketPath = remember { Path() }
    val nosePath = remember { Path() }
    val smilePath = remember { Path() }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val stroke = (w * 0.068f).coerceIn(3.2f, 7.0f)

        // Soft ambient green radial glow behind globe / face
        drawCircle(
            brush = Brush.radialGradient(listOf(green.copy(alpha = if (unlocked) 0.34f else 0.22f), Color.Transparent)),
            radius = w * 0.56f,
            center = Offset(cx, cy)
        )

        // Stage 1: Rotating green 3D wireframe globe
        val globeAlpha = (1f - unlockMorph).coerceIn(0f, 1f)
        if (globeAlpha > 0.02f) {
            val r = w * 0.38f
            val wireStroke = (w * 0.028f).coerceIn(1.8f, 3.6f)
            val globeScale = 1f - 0.16f * unlockMorph

            scale(scaleX = globeScale, scaleY = globeScale, pivot = Offset(cx, cy)) {
                // Outer sphere ring
                drawCircle(
                    color = accent.copy(alpha = 0.90f * globeAlpha),
                    radius = r,
                    center = Offset(cx, cy),
                    style = Stroke(width = wireStroke * 1.15f)
                )

                // 5 horizontal latitude ellipses
                val latAnglesDeg = floatArrayOf(-58f, -29f, 0f, 29f, 58f)
                for (deg in latAnglesDeg) {
                    val rad = deg * (PI / 180.0)
                    val yOffset = (sin(rad) * r).toFloat()
                    val latRx = (cos(rad) * r).toFloat()
                    val latRy = (latRx * 0.20f).coerceAtLeast(1.5f)
                    val alpha = if (deg == 0f) 0.85f else 0.52f
                    drawOval(
                        color = accent.copy(alpha = alpha * globeAlpha),
                        topLeft = Offset(cx - latRx, cy + yOffset - latRy),
                        size = Size(latRx * 2f, latRy * 2f),
                        style = Stroke(width = wireStroke * 0.85f)
                    )
                }

                // 6 rotating longitude meridian ellipses projected on sphere
                for (i in 0 until 6) {
                    val baseAngle = globeRotation + i * (PI / 6.0).toFloat()
                    val cosA = cos(baseAngle)
                    val merRx = (abs(cosA) * r).coerceAtLeast(1.4f)
                    val frontFacing = sin(baseAngle) >= 0f
                    val alpha = if (frontFacing) 0.92f else 0.38f
                    drawOval(
                        color = accent.copy(alpha = alpha * globeAlpha),
                        topLeft = Offset(cx - merRx, cy - r),
                        size = Size(merRx * 2f, r * 2f),
                        style = Stroke(width = wireStroke * (if (frontFacing) 1.0f else 0.72f))
                    )
                }
            }
        }

        // Stage 2: Smiling green Face ID viewfinder
        if (unlockMorph > 0.04f) {
            val faceScale = 0.82f + 0.18f * unlockMorph
            val cornerLen = w * 0.22f
            val pad = w * 0.14f
            val left = pad
            val top = pad
            val right = w - pad
            val bottom = h - pad
            val cr = w * 0.13f

            scale(scaleX = faceScale, scaleY = faceScale, pivot = Offset(cx, cy)) {
                bracketPath.reset()
                bracketPath.moveTo(left, top + cornerLen)
                bracketPath.lineTo(left, top + cr)
                bracketPath.quadraticTo(left, top, left + cr, top)
                bracketPath.lineTo(left + cornerLen, top)

                bracketPath.moveTo(right - cornerLen, top)
                bracketPath.lineTo(right - cr, top)
                bracketPath.quadraticTo(right, top, right, top + cr)
                bracketPath.lineTo(right, top + cornerLen)

                bracketPath.moveTo(left, bottom - cornerLen)
                bracketPath.lineTo(left, bottom - cr)
                bracketPath.quadraticTo(left, bottom, left + cr, bottom)
                bracketPath.lineTo(left + cornerLen, bottom)

                bracketPath.moveTo(right - cornerLen, bottom)
                bracketPath.lineTo(right - cr, bottom)
                bracketPath.quadraticTo(right, bottom, right, bottom - cr)
                bracketPath.lineTo(right, bottom - cornerLen)

                drawPath(
                    bracketPath,
                    color = green.copy(alpha = unlockMorph),
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )

                val eyeY1 = h * 0.35f
                val eyeY2 = h * 0.45f
                drawLine(green.copy(alpha = unlockMorph), Offset(w * 0.37f, eyeY1), Offset(w * 0.37f, eyeY2), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(green.copy(alpha = unlockMorph), Offset(w * 0.63f, eyeY1), Offset(w * 0.63f, eyeY2), strokeWidth = stroke, cap = StrokeCap.Round)

                nosePath.reset()
                nosePath.moveTo(w * 0.51f, h * 0.37f)
                nosePath.lineTo(w * 0.51f, h * 0.54f)
                nosePath.quadraticTo(w * 0.51f, h * 0.59f, w * 0.46f, h * 0.59f)
                drawPath(nosePath, color = green.copy(alpha = unlockMorph), style = Stroke(width = stroke * 0.9f, cap = StrokeCap.Round))

                val mouthLeft = w * 0.35f
                val mouthRight = w * 0.65f
                val mouthY = h * 0.65f
                val curveDepth = h * (0.08f + 0.06f * unlockMorph)
                smilePath.reset()
                smilePath.moveTo(mouthLeft, mouthY)
                smilePath.quadraticTo(w * 0.5f, mouthY + curveDepth, mouthRight, mouthY)
                drawPath(smilePath, color = green.copy(alpha = unlockMorph), style = Stroke(width = stroke, cap = StrokeCap.Round))
            }
        }
    }
}

/**
 * Compact green circular scanning ring for Face ID Pill mode (never covers lock-screen clock).
 */
@Composable
fun FaceIdCompactScanRing(
    unlocked: Boolean,
    isAnimating: Boolean,
    modifier: Modifier = Modifier
) {
    val green = Color(0xFF30D158)
    val rotation: Float
    if (isAnimating && !unlocked) {
        val transition = rememberInfiniteTransition(label = "face_pill_ring")
        val a by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "ring_angle"
        )
        rotation = a
    } else {
        rotation = 0f
    }

    Canvas(modifier = modifier) {
        val stroke = 2.2f * density
        val inset = stroke / 2f
        val arcSize = Size((size.width - stroke).coerceAtLeast(1f), (size.height - stroke).coerceAtLeast(1f))
        drawArc(
            color = green.copy(alpha = 0.24f),
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        drawArc(
            color = green,
            startAngle = if (unlocked) -90f else (-90f + rotation),
            sweepAngle = if (unlocked) 360f else 220f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        if (unlocked) {
            drawCircle(
                color = green,
                radius = size.minDimension * 0.14f,
                center = Offset(size.width / 2f, size.height / 2f)
            )
        }
    }
}
