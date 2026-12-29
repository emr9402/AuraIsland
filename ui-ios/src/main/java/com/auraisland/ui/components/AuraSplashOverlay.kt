package com.auraisland.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

/**
 * Branded AuraIsland v3.0 launch splash overlay:
 * Dark rounded square housing a luminous green ring and colorful flowing wave.
 */
@Composable
fun AuraSplashOverlay(
    appVersionName: String,
    onFinished: () -> Unit
) {
    var visible by remember { mutableStateOf(true) }
    var entered by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        entered = true
        delay(850L)
        visible = false
        delay(320L)
        onFinished()
    }

    val logoScale by animateFloatAsState(
        targetValue = if (entered) 1f else 0.72f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "splash_logo_scale"
    )
    val logoAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "splash_logo_alpha"
    )

    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(animationSpec = tween(durationMillis = 320))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    visible = false
                },
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.graphicsLayer {
                    scaleX = logoScale
                    scaleY = logoScale
                    alpha = logoAlpha
                }
            ) {
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .clip(RoundedCornerShape(30.dp))
                        .background(
                            Brush.verticalGradient(listOf(Color(0xFF1A1C24), Color(0xFF0B0C10)))
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.24f), Color.White.copy(alpha = 0.04f))
                            ),
                            shape = RoundedCornerShape(30.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(92.dp)) {
                        val w = size.width
                        val h = size.height
                        val cx = w / 2f
                        val cy = h / 2f

                        // Soft radial green halo inside emblem
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color(0xFF30D158).copy(alpha = 0.26f), Color.Transparent)
                            ),
                            radius = w * 0.48f,
                            center = Offset(cx, cy)
                        )

                        // Luminous green Dynamic Island ring
                        val ringStroke = 4.2.dp.toPx()
                        val ringW = w * 0.80f
                        val ringH = h * 0.46f
                        val ringLeft = (w - ringW) / 2f
                        val ringTop = (h - ringH) / 2f
                        val ringCorner = ringH / 2f
                        drawRoundRect(
                            color = Color(0xFF000000),
                            topLeft = Offset(ringLeft, ringTop),
                            size = Size(ringW, ringH),
                            cornerRadius = CornerRadius(ringCorner, ringCorner)
                        )
                        drawRoundRect(
                            brush = Brush.horizontalGradient(
                                listOf(Color(0xFF30D158), Color(0xFF5CE17A), Color(0xFF30D158))
                            ),
                            topLeft = Offset(ringLeft, ringTop),
                            size = Size(ringW, ringH),
                            cornerRadius = CornerRadius(ringCorner, ringCorner),
                            style = Stroke(width = ringStroke)
                        )

                        // Colorful multi-hue wave flowing inside the green ring
                        val wavePath = Path().apply {
                            val startX = ringLeft + ringW * 0.16f
                            val endX = ringLeft + ringW * 0.84f
                            val span = endX - startX
                            val amp = ringH * 0.22f
                            moveTo(startX, cy)
                            var step = 0
                            val steps = 28
                            while (step <= steps) {
                                val t = step / steps.toFloat()
                                val x = startX + t * span
                                val env = sin(t * PI).toFloat()
                                val y = cy + sin(t * 3.0f * PI).toFloat() * amp * env
                                lineTo(x, y)
                                step++
                            }
                        }
                        drawPath(
                            path = wavePath,
                            brush = Brush.horizontalGradient(
                                listOf(
                                    Color(0xFF64D2FF),
                                    Color(0xFFBF5AF2),
                                    Color(0xFFFF375F),
                                    Color(0xFF30D158)
                                )
                            ),
                            style = Stroke(width = 3.6.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "AuraIsland",
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "v$appVersionName",
                    color = Color(0xFF8E8E93),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
