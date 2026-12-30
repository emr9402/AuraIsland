package com.auraisland.overlay.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auraisland.core.hardware.FlashlightStrengthMath
import com.auraisland.core.model.LiveActivity

/**
 * 5-level volumetric light-cone Flashlight card (Android 13+ turnOnTorchWithStrengthLevel).
 * Vertical drag adjusts brightness smoothly across 20% / 40% / 60% / 80% / 100%; tap cycles levels.
 */
@Composable
fun ExpandedFlashlightVolumetricCard(
    activity: LiveActivity.FlashlightActivity,
    hapticsEnabled: Boolean,
    onSetTorchLevel: (Int) -> Unit,
    onInteraction: () -> Unit,
    onDismiss: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val stepDragPx = with(density) { 22.dp.toPx() }
    var dragAccum by remember { mutableFloatStateOf(0f) }

    val currentLevel = if (activity.isOn) activity.level.coerceIn(1, FlashlightStrengthMath.MAX_USER_STEPS) else 0
    val targetFraction = currentLevel / FlashlightStrengthMath.MAX_USER_STEPS.toFloat()
    val beamStrength by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "torch_beam_strength"
    )

    val outerConePath = remember { Path() }
    val innerConePath = remember { Path() }
    val neckPath = remember { Path() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(currentLevel, hapticsEnabled) {
                detectTapGestures(
                    onTap = {
                        val next = if (!activity.isOn) 3 else if (currentLevel >= 5) 1 else currentLevel + 1
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onInteraction()
                        onSetTorchLevel(next)
                    }
                )
            }
            .pointerInput(currentLevel, hapticsEnabled) {
                detectVerticalDragGestures(
                    onDragStart = { dragAccum = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        dragAccum += dragAmount
                        if (dragAccum <= -stepDragPx) {
                            dragAccum = 0f
                            val next = (currentLevel + 1).coerceAtMost(FlashlightStrengthMath.MAX_USER_STEPS)
                            if (next != currentLevel) {
                                if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onInteraction()
                                onSetTorchLevel(next)
                            }
                        } else if (dragAccum >= stepDragPx) {
                            dragAccum = 0f
                            val next = (currentLevel - 1).coerceAtLeast(1)
                            if (next != currentLevel) {
                                if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onInteraction()
                                onSetTorchLevel(next)
                            }
                        }
                    }
                )
            }
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        // Close / Power off top-right button (zero ripple)
        Box(
            modifier = Modifier
                .size(26.dp)
                .align(Alignment.TopEnd)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.14f))
                .iosSpringClickable(pressScale = 0.90f) {
                    onSetTorchLevel(0)
                    onDismiss()
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Close, contentDescription = "Feneri kapat", tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(15.dp))
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "El Feneri",
                color = Color.White.copy(alpha = 0.78f),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.Start)
            )

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(108.dp)
            ) {
                val w = size.width
                val h = size.height
                val cx = w / 2f

                // Flashlight physical geometry at bottom center
                val bodyW = 24.dp.toPx()
                val headW = 36.dp.toPx()
                val lensY = h * 0.62f
                val headBottomY = h * 0.72f
                val bodyBottomY = h * 0.96f

                // Volumetric light cone shooting upward from lens
                if (beamStrength > 0.01f) {
                    val topHalfOuter = w * (0.14f + 0.34f * beamStrength)
                    val topHalfInner = w * (0.07f + 0.18f * beamStrength)
                    val coneTopY = h * (0.28f - 0.25f * beamStrength)
                    val outerAlpha = (0.12f + 0.44f * beamStrength).coerceIn(0.08f, 0.58f)
                    val innerAlpha = (0.22f + 0.52f * beamStrength).coerceIn(0.14f, 0.76f)

                    outerConePath.reset()
                    outerConePath.moveTo(cx - headW * 0.44f, lensY)
                    outerConePath.lineTo(cx - topHalfOuter, coneTopY)
                    outerConePath.lineTo(cx + topHalfOuter, coneTopY)
                    outerConePath.lineTo(cx + headW * 0.44f, lensY)
                    outerConePath.close()

                    drawPath(
                        path = outerConePath,
                        brush = Brush.verticalGradient(
                            0.0f to Color(0xFFFFF3B0).copy(alpha = 0f),
                            0.35f to Color(0xFFFFD60A).copy(alpha = outerAlpha * 0.42f),
                            1.0f to Color(0xFFFFF7CC).copy(alpha = outerAlpha)
                        )
                    )

                    innerConePath.reset()
                    innerConePath.moveTo(cx - headW * 0.28f, lensY)
                    innerConePath.lineTo(cx - topHalfInner, coneTopY + h * 0.05f)
                    innerConePath.lineTo(cx + topHalfInner, coneTopY + h * 0.05f)
                    innerConePath.lineTo(cx + headW * 0.28f, lensY)
                    innerConePath.close()

                    drawPath(
                        path = innerConePath,
                        brush = Brush.verticalGradient(
                            0.0f to Color.White.copy(alpha = 0f),
                            0.55f to Color(0xFFFFE066).copy(alpha = innerAlpha * 0.48f),
                            1.0f to Color.White.copy(alpha = innerAlpha)
                        )
                    )

                    // Soft radial flare directly on emitter lens
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(
                                Color.White.copy(alpha = 0.85f * beamStrength),
                                Color(0xFFFFD60A).copy(alpha = 0.35f * beamStrength),
                                Color.Transparent
                            )
                        ),
                        radius = headW * (0.75f + 0.35f * beamStrength),
                        center = Offset(cx, lensY)
                    )
                }

                // Right-side 5-level step tick indicator
                val tickX = w - 6.dp.toPx()
                for (step in 1..5) {
                    val yFrac = 0.56f - (step - 1) * 0.11f
                    val active = step <= currentLevel
                    drawRoundRect(
                        color = if (active) Color(0xFFFFD60A) else Color.White.copy(alpha = 0.20f),
                        topLeft = Offset(tickX - (if (active) 7.dp.toPx() else 4.dp.toPx()), h * yFrac),
                        size = Size(if (active) 7.dp.toPx() else 4.dp.toPx(), 2.5.dp.toPx()),
                        cornerRadius = CornerRadius(2f, 2f)
                    )
                }

                // Flashlight flared head neck
                neckPath.reset()
                neckPath.moveTo(cx - headW / 2f, lensY)
                neckPath.lineTo(cx + headW / 2f, lensY)
                neckPath.lineTo(cx + bodyW / 2f, headBottomY)
                neckPath.lineTo(cx - bodyW / 2f, headBottomY)
                neckPath.close()
                drawPath(
                    path = neckPath,
                    brush = Brush.horizontalGradient(
                        listOf(Color(0xFF484C57), Color(0xFF9EA5B5), Color(0xFF3E424C)),
                        startX = cx - headW / 2f,
                        endX = cx + headW / 2f
                    )
                )

                // Flashlight cylindrical handle body
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        listOf(Color(0xFF2E313A), Color(0xFF6B7280), Color(0xFF252830)),
                        startX = cx - bodyW / 2f,
                        endX = cx + bodyW / 2f
                    ),
                    topLeft = Offset(cx - bodyW / 2f, headBottomY - 2f),
                    size = Size(bodyW, bodyBottomY - headBottomY + 2f),
                    cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                )

                // Power button notch on handle
                drawRoundRect(
                    color = if (currentLevel > 0) Color(0xFFFFD60A) else Color(0xFF8E8E93),
                    topLeft = Offset(cx - 3.dp.toPx(), headBottomY + (bodyBottomY - headBottomY) * 0.28f),
                    size = Size(6.dp.toPx(), 10.dp.toPx()),
                    cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                )

                // Glowing emitter top rim
                drawRoundRect(
                    color = if (currentLevel > 0) Color(0xFFFFF8D6) else Color(0xFF636366),
                    topLeft = Offset(cx - headW * 0.45f, lensY - 2.dp.toPx()),
                    size = Size(headW * 0.90f, 3.6.dp.toPx()),
                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (currentLevel > 0) "%${activity.brightnessPercent}" else "Kapalı",
                        color = if (currentLevel > 0) Color(0xFFFFD60A) else Color.White.copy(alpha = 0.7f),
                        style = TabularNumericStyle.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1,
                        softWrap = false
                    )
                    if (!activity.supportsVariableStrength && currentLevel > 0) {
                        Text("· Açık", color = Color.White.copy(alpha = 0.55f), fontSize = 11.sp)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (step in 1..5) {
                        val active = step <= currentLevel
                        Box(
                            modifier = Modifier
                                .width(20.dp)
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(if (active) Color(0xFFFFD60A) else Color.White.copy(alpha = 0.20f))
                                .iosSpringClickable(pressScale = 0.90f) {
                                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onInteraction()
                                    onSetTorchLevel(step)
                                }
                        )
                    }
                }
            }
        }
    }
}
