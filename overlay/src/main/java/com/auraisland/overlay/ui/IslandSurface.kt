package com.auraisland.overlay.ui

import android.os.Build
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.auraisland.core.model.AuraSettings
import com.auraisland.core.model.BorderColorMode
import com.auraisland.core.model.BorderGlowMode
import com.auraisland.core.model.CardThemeStyle
import com.auraisland.core.model.PillThemeStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 120Hz GPU-optimized surface renderer for all 13 Pill Themes and 8 Expanded Card Themes:
 * - Compact pill clips strictly to `CircleShape` (so edge strokes never leak outside corners)
 * - Uses `drawWithCache` to avoid per-frame stroke/geometry/brush allocations
 * - Expanded-only RenderEffect blur (cached, instantly disposed when card collapses)
 * - True 0 FPS idle mode: zero InfiniteTransition when idle, static theme, or screen off
 */
@Composable
fun IslandSurface(
    settings: AuraSettings,
    accentColor: Color,
    cornerRadius: Dp,
    hasActiveContent: Boolean,
    isAnimating: Boolean,
    isExpandedCard: Boolean = false,
    isMediaCard: Boolean = false,
    isMediaPlaying: Boolean = true,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val surfaceShape: Shape = if (!isExpandedCard && cornerRadius >= 18.dp) CircleShape else shape
    val pillTheme = settings.pillTheme
    val cardTheme = settings.cardTheme

    val showAuraBySetting = settings.borderGlowMode != BorderGlowMode.OFF &&
        (settings.borderGlowMode == BorderGlowMode.ALWAYS || hasActiveContent)

    // True 0 FPS idle mode: never spin InfiniteTransition when idle or on static OLED themes
    val allowMotion = isAnimating && hasActiveContent && pillTheme.isAnimated && showAuraBySetting

    val animPhase: Float
    val pulseFactor: Float
    if (allowMotion) {
        val speed = settings.borderAnimSpeed.coerceIn(0.4f, 2.5f)
        val durationMs = (4000f / speed).toInt().coerceIn(1400, 9000)
        val transition = rememberInfiniteTransition(label = "aura_v32")
        val rot by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = durationMs, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "phase"
        )
        val pulse by transition.animateFloat(
            initialValue = 0.55f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = (durationMs * 0.55f).toInt(), easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse"
        )
        animPhase = rot
        pulseFactor = pulse
    } else {
        animPhase = 0.15f
        pulseFactor = 0.8f
    }

    val effectiveAccent = when (settings.borderColorMode) {
        BorderColorMode.CUSTOM -> Color(settings.customBorderColorArgb)
        else -> accentColor
    }

    val wantBottomGlow = isExpandedCard && (
        (cardTheme == CardThemeStyle.CUSTOM_STUDIO && settings.customDesign.albumGlowEnabled) ||
            (isMediaCard && cardTheme != CardThemeStyle.PURE_BLACK)
        )
    val albumGlowAlpha by animateFloatAsState(
        targetValue = when {
            !wantBottomGlow -> 0f
            isMediaPlaying -> if (cardTheme == CardThemeStyle.CUSTOM_STUDIO) 0.50f else 0.34f
            else -> 0.08f
        },
        animationSpec = tween(durationMillis = 520),
        label = "album_glow_rise"
    )

    val paletteColors = remember(pillTheme, effectiveAccent) {
        when (pillTheme) {
            PillThemeStyle.FLUID_GLASS -> listOf(
                Color(0xFF64D2FF), Color(0xFFBF5AF2), Color(0xFFFF375F), Color(0xFF30D158), Color(0xFF64D2FF)
            )
            PillThemeStyle.AURORA -> listOf(
                Color(0xFF00F5A0), Color(0xFF00D9F5), Color(0xFF8A2BE2), Color(0xFF00F5A0)
            )
            PillThemeStyle.PRISM -> listOf(
                Color(0xFFFFC1CC), Color(0xFFB5EAD7), Color(0xFFC7CEEA), Color(0xFFFFDAC1), Color(0xFFFFC1CC)
            )
            PillThemeStyle.SPARK -> listOf(
                Color(0xFFFFB703), Color(0xFFFB8500), Color(0xFFFFE066), Color(0xFFFFB703)
            )
            PillThemeStyle.PULSE -> listOf(
                effectiveAccent, effectiveAccent.copy(alpha = 0.35f), effectiveAccent
            )
            PillThemeStyle.COMET -> listOf(
                effectiveAccent.copy(alpha = 0.25f), Color.White, effectiveAccent
            )
            PillThemeStyle.NEON -> listOf(effectiveAccent, Color.White.copy(alpha = 0.72f), effectiveAccent)
            PillThemeStyle.MODULE_COLOR -> listOf(effectiveAccent, effectiveAccent)
            else -> listOf(Color.White.copy(alpha = 0.32f), Color.White.copy(alpha = 0.08f))
        }
    }

    // Reuse Path / PathMeasure objects to eliminate per-frame allocations at 120Hz
    val cometOutlinePath = remember { Path() }
    val cometTailPath = remember { Path() }
    val cometMeasure = remember { PathMeasure() }

    val borderModifier = Modifier.drawWithCache {
        val strokePx = when (pillTheme) {
            PillThemeStyle.BLACK -> 0f
            PillThemeStyle.THIN_LINE -> 0.9.dp.toPx()
            PillThemeStyle.GLASS_EDGE -> 1.1.dp.toPx()
            PillThemeStyle.NEON -> (settings.borderWidthDp + 0.8f).dp.toPx()
            else -> settings.borderWidthDp.dp.toPx()
        }
        val inset = strokePx / 2f
        val effectiveCornerPx = if (!isExpandedCard && cornerRadius >= 18.dp) {
            size.minDimension / 2f
        } else {
            cornerRadius.toPx().coerceAtMost(size.minDimension / 2f)
        }
        val cr = CornerRadius((effectiveCornerPx - inset).coerceAtLeast(0f))
        val drawSize = Size((size.width - strokePx).coerceAtLeast(1f), (size.height - strokePx).coerceAtLeast(1f))
        val strokeStyle = Stroke(width = strokePx)
        val innerStroke = (strokePx * 3.4f).coerceAtMost(8.dp.toPx())
        val innerStyle = Stroke(width = innerStroke)
        val innerCorner = CornerRadius((effectiveCornerPx - innerStroke / 2f).coerceAtLeast(0f))
        val innerSize = Size((size.width - innerStroke).coerceAtLeast(1f), (size.height - innerStroke).coerceAtLeast(1f))
        val customRimBrush = Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.65f), effectiveAccent.copy(alpha = 0.25f), Color.White.copy(alpha = 0.35f))
        )
        val customRimStroke = Stroke(width = 1.dp.toPx())
        val staticColors = when (pillTheme) {
            PillThemeStyle.GLASS_EDGE -> listOf(
                Color.White.copy(alpha = 0.58f),
                Color.White.copy(alpha = 0.12f),
                Color.White.copy(alpha = 0.36f)
            )
            PillThemeStyle.THIN_LINE -> listOf(
                Color.White.copy(alpha = 0.28f),
                Color.White.copy(alpha = 0.18f)
            )
            PillThemeStyle.GRAPHITE -> listOf(Color(0xFF5A5D66), Color(0xFF2B2E35))
            PillThemeStyle.NIGHT -> listOf(Color(0xFF394B75), Color(0xFF1A2238))
            else -> null
        }

        val showCustomRim = isExpandedCard && cardTheme == CardThemeStyle.CUSTOM_STUDIO && settings.customDesign.glassRimGlowEnabled
        val cachedStaticBrush = staticColors?.let {
            Brush.linearGradient(colors = it, start = Offset(0f, 0f), end = Offset(size.width, size.height))
        }

        onDrawWithContent {
            drawContent()
            if (showCustomRim) {
                drawRoundRect(
                    brush = customRimBrush,
                    topLeft = Offset(0.5.dp.toPx(), 0.5.dp.toPx()),
                    size = Size((size.width - 1.dp.toPx()).coerceAtLeast(1f), (size.height - 1.dp.toPx()).coerceAtLeast(1f)),
                    cornerRadius = CornerRadius(effectiveCornerPx),
                    style = customRimStroke
                )
                return@onDrawWithContent
            }

            if (!showAuraBySetting || strokePx <= 0.1f) return@onDrawWithContent

            if (pillTheme == PillThemeStyle.COMET) {
                drawRoundRect(
                    color = effectiveAccent.copy(alpha = 0.22f),
                    topLeft = Offset(inset, inset),
                    size = drawSize,
                    cornerRadius = cr,
                    style = Stroke(width = strokePx * 0.7f)
                )
                cometOutlinePath.reset()
                cometOutlinePath.addRoundRect(RoundRect(inset, inset, size.width - inset, size.height - inset, cr))
                cometMeasure.setPath(cometOutlinePath, true)
                val len = cometMeasure.length
                if (len > 1f) {
                    val headPos = (animPhase * len) % len
                    cometTailPath.reset()
                    val tailLen = len * 0.14f
                    val startD = (headPos - tailLen + len) % len
                    if (startD < headPos) {
                        cometMeasure.getSegment(startD, headPos, cometTailPath, true)
                    } else {
                        cometMeasure.getSegment(startD, len, cometTailPath, true)
                        cometMeasure.getSegment(0f, headPos, cometTailPath, true)
                    }
                    drawPath(cometTailPath, color = effectiveAccent.copy(alpha = 0.92f), style = Stroke(width = strokePx * 1.25f))
                    val pos = cometMeasure.getPosition(headPos)
                    drawCircle(Color.White, radius = (strokePx * 2.0f).coerceAtLeast(3.0f), center = pos)
                }
            } else if (cachedStaticBrush != null) {
                drawRoundRect(
                    brush = cachedStaticBrush,
                    topLeft = Offset(inset, inset),
                    size = drawSize,
                    cornerRadius = cr,
                    style = strokeStyle
                )
            } else {
                val angle = animPhase * 2.0 * PI
                val cx = size.width / 2f
                val cy = size.height / 2f
                val rx = size.width * 0.62f
                val ry = size.height * 0.62f
                val start = Offset(cx + (cos(angle) * rx).toFloat(), cy + (sin(angle) * ry).toFloat())
                val end = Offset(cx - (cos(angle) * rx).toFloat(), cy - (sin(angle) * ry).toFloat())
                val finalColors = paletteColors.map { it.copy(alpha = (it.alpha * pulseFactor).coerceIn(0.28f, 1f)) }

                if (pillTheme == PillThemeStyle.NEON || pillTheme.isAnimated) {
                    val auraAlpha = (settings.glowIntensity * pulseFactor * 0.34f).coerceIn(0f, 0.38f)
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = finalColors.map { it.copy(alpha = auraAlpha) },
                            start = start,
                            end = end
                        ),
                        topLeft = Offset(innerStroke / 2f, innerStroke / 2f),
                        size = innerSize,
                        cornerRadius = innerCorner,
                        style = innerStyle
                    )
                }

                drawRoundRect(
                    brush = Brush.linearGradient(colors = finalColors, start = start, end = end),
                    topLeft = Offset(inset, inset),
                    size = drawSize,
                    cornerRadius = cr,
                    style = strokeStyle
                )
            }
        }
    }

    Box(
        modifier = modifier
            .clip(surfaceShape)
            .background(Color.Transparent, surfaceShape)
    ) {
        val effectiveBgModifier = if (isExpandedCard && cardTheme != CardThemeStyle.MATCH_PILL) {
            cardBackgroundModifier(cardTheme, settings, accentColor, surfaceShape)
        } else {
            pillBackgroundModifier(pillTheme, settings, accentColor, surfaceShape)
        }

        Box(modifier = Modifier.matchParentSize().then(effectiveBgModifier))

        // Live RenderEffect blur ONLY while card is expanded; released immediately on collapse
        val wantsGlassBlur = isExpandedCard && isAnimating && settings.blurEnabled &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && (
                cardTheme == CardThemeStyle.CRYSTAL_GLASS ||
                    cardTheme == CardThemeStyle.DARK_TRANSLUCENT ||
                    (cardTheme == CardThemeStyle.MATCH_PILL &&
                        (pillTheme == PillThemeStyle.FLUID_GLASS || pillTheme == PillThemeStyle.GLASS_EDGE))
                )
        if (wantsGlassBlur && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val cachedBlurEffect = remember {
                android.graphics.RenderEffect.createBlurEffect(
                    20f,
                    20f,
                    android.graphics.Shader.TileMode.CLAMP
                ).asComposeRenderEffect()
            }
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        clip = true
                        this.shape = surfaceShape
                        renderEffect = cachedBlurEffect
                    }
                    .then(effectiveBgModifier)
            )
        }

        if (isExpandedCard) {
            val scrimAlpha = when {
                cardTheme == CardThemeStyle.CRYSTAL_GLASS -> if (settings.blurEnabled) 0.54f else 0.78f
                cardTheme == CardThemeStyle.DARK_TRANSLUCENT -> if (settings.blurEnabled) 0.44f else 0.72f
                cardTheme == CardThemeStyle.DEONIT_DESIGN -> 0.36f
                cardTheme == CardThemeStyle.CUSTOM_STUDIO -> ((1f - settings.customDesign.opacity) * 0.55f).coerceIn(0.18f, 0.52f)
                cardTheme == CardThemeStyle.MATCH_PILL &&
                    (pillTheme == PillThemeStyle.FLUID_GLASS || pillTheme == PillThemeStyle.GLASS_EDGE) -> 0.46f
                else -> 0f
            }
            if (scrimAlpha > 0.01f) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            brush = Brush.verticalGradient(
                                listOf(
                                    Color(0xFF07090F).copy(alpha = scrimAlpha),
                                    Color(0xFF04050A).copy(alpha = (scrimAlpha + 0.14f).coerceAtMost(0.90f))
                                )
                            ),
                            shape = surfaceShape
                        )
                )
            }
        }

        if (albumGlowAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        brush = Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.42f to Color.Transparent,
                            1.0f to accentColor.copy(alpha = albumGlowAlpha)
                        ),
                        shape = surfaceShape
                    )
            )
        }

        val showTopLine = (isExpandedCard && (cardTheme == CardThemeStyle.DEONIT_DESIGN || (cardTheme == CardThemeStyle.CUSTOM_STUDIO && settings.customDesign.topHighlightLine))) ||
            pillTheme == PillThemeStyle.FLUID_GLASS || pillTheme == PillThemeStyle.GLASS_EDGE
        if (showTopLine) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        brush = Brush.verticalGradient(
                            0.0f to Color.White.copy(alpha = 0.18f),
                            0.16f to Color.White.copy(alpha = 0.03f),
                            0.42f to Color.Transparent
                        ),
                        shape = surfaceShape
                    )
            )
        }

        Box(modifier = Modifier.clip(surfaceShape).then(borderModifier), content = content)
    }
}

private fun pillBackgroundModifier(
    pillTheme: PillThemeStyle,
    settings: AuraSettings,
    accentColor: Color,
    shape: Shape
): Modifier = when (pillTheme) {
    PillThemeStyle.BLACK -> Modifier.background(Color.Black, shape)
    PillThemeStyle.GRAPHITE -> Modifier.background(
        Brush.verticalGradient(listOf(Color(0xFF26282E), Color(0xFF14161A))),
        shape
    )
    PillThemeStyle.NIGHT -> Modifier.background(
        Brush.verticalGradient(listOf(Color(0xFF0E1629), Color(0xFF050811))),
        shape
    )
    PillThemeStyle.MODULE_COLOR -> Modifier.background(
        Brush.verticalGradient(listOf(accentColor.copy(alpha = 0.36f), Color(0xFF0A0A0C))),
        shape
    )
    PillThemeStyle.FLUID_GLASS, PillThemeStyle.GLASS_EDGE -> {
        val alphaTop = if (settings.blurEnabled) (settings.glassOpacity * 0.90f).coerceIn(0.68f, 0.94f) else 0.92f
        val alphaBot = if (settings.blurEnabled) (settings.glassOpacity * 0.96f).coerceIn(0.76f, 0.97f) else 0.96f
        Modifier.background(
            Brush.verticalGradient(
                listOf(
                    Color(0xFF222630).copy(alpha = alphaTop),
                    Color(0xFF0A0C11).copy(alpha = alphaBot)
                )
            ),
            shape
        )
    }
    else -> Modifier.background(
        Brush.verticalGradient(listOf(Color(0xFF101014), Color(0xFF000000))),
        shape
    )
}

private fun cardBackgroundModifier(
    cardTheme: CardThemeStyle,
    settings: AuraSettings,
    accentColor: Color,
    shape: Shape
): Modifier = when (cardTheme) {
    CardThemeStyle.PURE_BLACK -> Modifier.background(Color.Black, shape)
    CardThemeStyle.OBSIDIAN -> Modifier.background(
        Brush.verticalGradient(listOf(Color(0xFF181920), Color(0xFF07080B))),
        shape
    )
    CardThemeStyle.MODULE_COLOR -> Modifier.background(
        Brush.verticalGradient(listOf(accentColor.copy(alpha = 0.42f), Color(0xFF0A0C10))),
        shape
    )
    CardThemeStyle.DARK_TRANSLUCENT -> Modifier.background(
        Color(0xFF12151C).copy(alpha = if (settings.blurEnabled) settings.glassOpacity.coerceIn(0.68f, 0.94f) else 0.92f),
        shape
    )
    CardThemeStyle.CRYSTAL_GLASS -> Modifier
        .background(
            Brush.verticalGradient(
                listOf(
                    Color(0xFF263042).copy(alpha = if (settings.blurEnabled) 0.72f else 0.90f),
                    Color(0xFF0E131E).copy(alpha = if (settings.blurEnabled) (settings.glassOpacity * 0.92f).coerceIn(0.68f, 0.92f) else 0.95f)
                )
            ),
            shape
        )
        .border(0.9.dp, Color.White.copy(alpha = 0.40f), shape)
    CardThemeStyle.DEONIT_DESIGN -> {
        val op = settings.deonitOpacity.coerceIn(0.56f, 1.0f)
        Modifier
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1A202E).copy(alpha = op), Color(0xFF090B12).copy(alpha = op))
                ),
                shape
            )
            .border(
                0.8.dp,
                Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.50f), Color.White.copy(alpha = 0.08f))),
                shape
            )
    }
    CardThemeStyle.CUSTOM_STUDIO -> {
        val cfg = settings.customDesign
        val base = Color(cfg.baseColorArgb)
        val op = cfg.opacity.coerceIn(0.52f, 1.0f)
        Modifier.background(
            Brush.verticalGradient(listOf(base.copy(alpha = op), Color.Black.copy(alpha = (op + 0.12f).coerceAtMost(0.98f)))),
            shape
        )
    }
    CardThemeStyle.MATCH_PILL -> Modifier.background(Color.Black, shape)
}
