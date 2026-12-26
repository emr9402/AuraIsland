package com.auraisland.overlay.ui

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.auraisland.core.model.AuraSettings
import com.auraisland.core.model.BorderColorMode
import com.auraisland.core.model.BorderGlowMode
import com.auraisland.core.model.IslandThemeStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders the Dynamic Island pill surface supporting:
 * - OLED Black (#000000)
 * - Frosted Glass (real RenderEffect blur on Android 12+, translucent fallback on Android 9-11)
 * - Clear Glass (high-clarity transparent glass with crisp rim light)
 * - Tinted Glass (user-selectable color & opacity)
 * Plus optional Ambient Spotlight Glow and animated rotating/breathing Border Stroke.
 *
 * CRITICAL: Animations run ONLY while `isAnimating == true`.
 */
@Composable
fun IslandSurface(
    settings: AuraSettings,
    accentColor: Color,
    cornerRadius: Dp,
    hasActiveContent: Boolean,
    isAnimating: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)

    val showGlowOrBorder = when (settings.borderGlowMode) {
        BorderGlowMode.OFF -> false
        BorderGlowMode.ALWAYS -> true
        BorderGlowMode.ACTIVE_ONLY -> hasActiveContent
    }

    val effectiveAccent = when (settings.borderColorMode) {
        BorderColorMode.DYNAMIC_APP -> accentColor
        BorderColorMode.CUSTOM -> Color(settings.customBorderColorArgb)
        BorderColorMode.RGB_SPECTRUM -> accentColor
    }

    // Only create infinite transition when actively animating to save CPU/battery
    val rotationDeg: Float
    val pulseFactor: Float
    if (isAnimating && showGlowOrBorder) {
        val speedFactor = settings.borderAnimSpeed.coerceIn(0.4f, 2.5f)
        val durationMs = (4200f / speedFactor).toInt().coerceIn(1200, 9000)
        val transition = rememberInfiniteTransition(label = "island_aura")
        val animRot by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = durationMs, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "aura_rot"
        )
        val animPulse by transition.animateFloat(
            initialValue = 0.72f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = (durationMs * 0.55f).toInt(), easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "aura_pulse"
        )
        rotationDeg = animRot
        pulseFactor = animPulse
    } else {
        rotationDeg = 0f
        pulseFactor = 0.8f
    }

    val glowColor = if (settings.borderColorMode == BorderColorMode.RGB_SPECTRUM) {
        hsvColor((rotationDeg) % 360f, 0.85f, 1.0f)
    } else {
        effectiveAccent
    }

    val glowModifier = if (showGlowOrBorder && settings.glowIntensity > 0.02f) {
        Modifier.drawBehind {
            val cr = cornerRadius.toPx()
            val alpha = (settings.glowIntensity * 0.52f * pulseFactor).coerceIn(0f, 0.65f)
            val blurRadiusPx = (14.dp.toPx() * settings.glowIntensity).coerceAtLeast(4f)
            drawIntoCanvas { canvas ->
                val frameworkPaint = Paint().asFrameworkPaint().apply {
                    isAntiAlias = true
                    color = glowColor.copy(alpha = alpha).toArgb()
                    maskFilter = android.graphics.BlurMaskFilter(
                        blurRadiusPx,
                        android.graphics.BlurMaskFilter.Blur.NORMAL
                    )
                }
                canvas.nativeCanvas.drawRoundRect(
                    -2f,
                    -2f,
                    size.width + 2f,
                    size.height + 2f,
                    cr,
                    cr,
                    frameworkPaint
                )
            }
        }
    } else {
        Modifier
    }

    val borderOverlayModifier = if (showGlowOrBorder && settings.borderWidthDp > 0.1f) {
        Modifier.drawWithContent {
            drawContent()
            val strokePx = settings.borderWidthDp.dp.toPx()
            val inset = strokePx / 2f
            val cr = CornerRadius((cornerRadius.toPx() - inset).coerceAtLeast(0f))
            val angleRad = (rotationDeg * PI / 180.0)
            val cx = size.width / 2f
            val cy = size.height / 2f
            val rx = size.width * 0.6f
            val ry = size.height * 0.6f
            val start = Offset(
                x = cx + (cos(angleRad) * rx).toFloat(),
                y = cy + (sin(angleRad) * ry).toFloat()
            )
            val end = Offset(
                x = cx - (cos(angleRad) * rx).toFloat(),
                y = cy - (sin(angleRad) * ry).toFloat()
            )
            val colors = when (settings.borderColorMode) {
                BorderColorMode.RGB_SPECTRUM -> listOf(
                    Color(0xFFFF3B30),
                    Color(0xFFFF9500),
                    Color(0xFF34C759),
                    Color(0xFF0A84FF),
                    Color(0xFFBF5AF2),
                    Color(0xFFFF3B30)
                )
                else -> listOf(
                    effectiveAccent.copy(alpha = 0.95f * pulseFactor),
                    effectiveAccent.copy(alpha = 0.25f),
                    Color.White.copy(alpha = 0.35f),
                    effectiveAccent.copy(alpha = 0.85f * pulseFactor)
                )
            }
            drawRoundRect(
                brush = Brush.linearGradient(colors = colors, start = start, end = end),
                topLeft = Offset(inset, inset),
                size = Size(size.width - strokePx, size.height - strokePx),
                cornerRadius = cr,
                style = Stroke(width = strokePx)
            )
        }
    } else {
        Modifier
    }

    val opacity = settings.glassOpacity.coerceIn(0.18f, 1.0f)

    Box(
        modifier = modifier
            .then(glowModifier)
            .clip(shape)
    ) {
        // Glass/OLED background layer (apply RenderEffect blur only to background so text stays razor sharp)
        Box(
            modifier = Modifier
                .matchParentSize()
                .then(
                    when (settings.themeStyle) {
                        IslandThemeStyle.OLED_BLACK -> Modifier.background(Color.Black, shape)
                        IslandThemeStyle.FROSTED_GLASS -> Modifier
                            .graphicsLayer {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                    renderEffect = RenderEffect
                                        .createBlurEffect(20f, 20f, Shader.TileMode.CLAMP)
                                        .asComposeRenderEffect()
                                }
                            }
                            .background(
                                brush = Brush.verticalGradient(
                                    listOf(
                                        Color(0xFF2C2C2E).copy(alpha = (opacity * 0.88f).coerceIn(0.45f, 0.9f)),
                                        Color(0xFF141416).copy(alpha = (opacity * 0.92f).coerceIn(0.55f, 0.94f))
                                    )
                                ),
                                shape = shape
                            )
                            .border(
                                width = 0.75.dp,
                                brush = Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.38f),
                                        Color.White.copy(alpha = 0.08f)
                                    )
                                ),
                                shape = shape
                            )
                        IslandThemeStyle.CLEAR_GLASS -> Modifier
                            .background(
                                brush = Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = (opacity * 0.16f).coerceIn(0.06f, 0.25f)),
                                        Color.Black.copy(alpha = (opacity * 0.42f).coerceIn(0.18f, 0.58f))
                                    )
                                ),
                                shape = shape
                            )
                            .border(
                                width = 0.85.dp,
                                brush = Brush.linearGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.55f),
                                        Color.White.copy(alpha = 0.12f),
                                        Color.White.copy(alpha = 0.32f)
                                    )
                                ),
                                shape = shape
                            )
                        IslandThemeStyle.TINTED_GLASS -> {
                            val tint = Color(settings.tintColorArgb)
                            Modifier
                                .background(
                                    brush = Brush.verticalGradient(
                                        listOf(
                                            tint.copy(alpha = (opacity * 0.65f).coerceIn(0.22f, 0.82f)),
                                            Color.Black.copy(alpha = (opacity * 0.70f).coerceIn(0.30f, 0.85f))
                                        )
                                    ),
                                    shape = shape
                                )
                                .border(
                                    width = 0.85.dp,
                                    color = tint.copy(alpha = 0.55f),
                                    shape = shape
                                )
                        }
                    }
                )
        )

        // Subtle frosted glass top specular sheen
        if (settings.themeStyle != IslandThemeStyle.OLED_BLACK) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        brush = Brush.verticalGradient(
                            0.0f to Color.White.copy(alpha = 0.14f),
                            0.45f to Color.Transparent
                        ),
                        shape = shape
                    )
            )
        }

        // Foreground content + animated rim border
        Box(
            modifier = Modifier
                .then(borderOverlayModifier),
            content = content
        )
    }
}

private fun hsvColor(hue: Float, saturation: Float, value: Float): Color {
    val hsv = floatArrayOf(hue, saturation, value)
    return Color(android.graphics.Color.HSVToColor(hsv))
}
