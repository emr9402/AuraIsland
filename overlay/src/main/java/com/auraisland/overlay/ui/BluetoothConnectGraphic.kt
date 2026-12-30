package com.auraisland.overlay.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Earbuds
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auraisland.core.model.BluetoothDeviceCategory

fun batteryRingColor(level: Int): Color = when {
    level <= 20 -> Color(0xFFFF453A) // Red
    level < 50 -> Color(0xFFFFD60A)  // Yellow / Amber
    else -> Color(0xFF30D158)        // iOS Green
}

/**
 * Compact animated badge & ring used in Compact / Minimal pill mode.
 */
@Composable
fun BluetoothConnectBadge(
    category: BluetoothDeviceCategory,
    batteryLevel: Int?,
    accentColor: Color,
    isAnimating: Boolean,
    size: Dp = 44.dp
) {
    val scale: Float
    if (isAnimating) {
        val transition = rememberInfiniteTransition(label = "bt_connect")
        val s by transition.animateFloat(
            initialValue = 0.94f,
            targetValue = 1.06f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bt_scale"
        )
        scale = s
    } else {
        scale = 1f
    }

    val icon = when (category) {
        BluetoothDeviceCategory.TWS_EARBUDS -> Icons.Rounded.Earbuds
        BluetoothDeviceCategory.OVER_EAR_HEADPHONES -> Icons.Rounded.Headphones
        BluetoothDeviceCategory.CAR_AUDIO -> Icons.Rounded.DirectionsCar
        BluetoothDeviceCategory.SPEAKER -> Icons.Rounded.Speaker
        BluetoothDeviceCategory.GENERIC -> Icons.Rounded.Headphones
    }

    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer { scaleX = scale; scaleY = scale },
        contentAlignment = Alignment.Center
    ) {
        if (batteryLevel != null) {
            val pct = (batteryLevel.coerceIn(0, 100)) / 100f
            val ringColor = batteryRingColor(batteryLevel)
            Canvas(modifier = Modifier.size(size)) {
                val stroke = 2.6.dp.toPx()
                val inset = stroke / 2f
                drawArc(
                    color = ringColor.copy(alpha = 0.22f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = Size(this.size.width - stroke, this.size.height - stroke),
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = 360f * pct,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = Size(this.size.width - stroke, this.size.height - stroke),
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .size(size)
                    .background(accentColor.copy(alpha = 0.2f), RoundedCornerShape(size / 2f))
            )
        }
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(size * 0.54f)
        )
    }
}

/**
 * 3D-styled vector artwork for the Expanded Headphone Connect card:
 * - TWS_EARBUDS: Open charging case with glossy depth + dual left/right earbuds rising inside
 * - OVER_EAR / CAR / SPEAKER: Glowing elevated hardware emblem
 */
@Composable
fun HeadphoneCaseGraphic(
    category: BluetoothDeviceCategory,
    accentColor: Color,
    isAnimating: Boolean,
    size: Dp = 54.dp
) {
    val floatY: Float
    if (isAnimating) {
        val transition = rememberInfiniteTransition(label = "case_float")
        val dy by transition.animateFloat(
            initialValue = -1.8f,
            targetValue = 1.8f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "float_y"
        )
        floatY = dy
    } else {
        floatY = 0f
    }

    if (category == BluetoothDeviceCategory.OVER_EAR_HEADPHONES) {
        Canvas(
            modifier = Modifier
                .size(size)
                .graphicsLayer { translationY = floatY }
        ) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f

            // Ambient radial halo
            drawCircle(
                brush = Brush.radialGradient(listOf(accentColor.copy(alpha = 0.30f), Color.Transparent)),
                radius = w * 0.56f,
                center = Offset(cx, h * 0.54f)
            )

            // Outer headband arc
            val bandStroke = (w * 0.085f).coerceAtLeast(3.5f)
            drawArc(
                brush = Brush.horizontalGradient(listOf(Color(0xFF4B5162), Color(0xFFDDE3EE), Color(0xFF4B5162))),
                startAngle = 190f,
                sweepAngle = 160f,
                useCenter = false,
                topLeft = Offset(w * 0.16f, h * 0.14f),
                size = Size(w * 0.68f, h * 0.66f),
                style = Stroke(width = bandStroke, cap = StrokeCap.Round)
            )

            // Padded inner crown strip
            drawArc(
                color = Color(0xFF1F2430),
                startAngle = 225f,
                sweepAngle = 90f,
                useCenter = false,
                topLeft = Offset(w * 0.24f, h * 0.20f),
                size = Size(w * 0.52f, h * 0.42f),
                style = Stroke(width = bandStroke * 0.48f, cap = StrokeCap.Round)
            )

            // Left earcup outer shell + cushion
            val cupBrush = Brush.verticalGradient(listOf(Color(0xFF5A6173), Color(0xFF1E212A)))
            drawRoundRect(
                brush = cupBrush,
                topLeft = Offset(w * 0.09f, h * 0.44f),
                size = Size(w * 0.21f, h * 0.38f),
                cornerRadius = CornerRadius(w * 0.09f, w * 0.09f)
            )
            drawRoundRect(
                color = Color(0xFF12151C),
                topLeft = Offset(w * 0.26f, h * 0.48f),
                size = Size(w * 0.08f, h * 0.30f),
                cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
            )
            // Left accent ring
            drawCircle(
                color = accentColor.copy(alpha = 0.85f),
                radius = w * 0.032f,
                center = Offset(w * 0.19f, h * 0.63f)
            )

            // Right earcup outer shell + cushion
            drawRoundRect(
                brush = cupBrush,
                topLeft = Offset(w * 0.70f, h * 0.44f),
                size = Size(w * 0.21f, h * 0.38f),
                cornerRadius = CornerRadius(w * 0.09f, w * 0.09f)
            )
            drawRoundRect(
                color = Color(0xFF12151C),
                topLeft = Offset(w * 0.66f, h * 0.48f),
                size = Size(w * 0.08f, h * 0.30f),
                cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
            )
            // Right accent ring
            drawCircle(
                color = accentColor.copy(alpha = 0.85f),
                radius = w * 0.032f,
                center = Offset(w * 0.81f, h * 0.63f)
            )
        }
        return
    }

    if (category != BluetoothDeviceCategory.TWS_EARBUDS) {
        val icon = when (category) {
            BluetoothDeviceCategory.CAR_AUDIO -> Icons.Rounded.DirectionsCar
            BluetoothDeviceCategory.SPEAKER -> Icons.Rounded.Speaker
            else -> Icons.Rounded.Headphones
        }
        Box(
            modifier = Modifier
                .size(size)
                .graphicsLayer { translationY = floatY }
                .background(
                    Brush.radialGradient(listOf(accentColor.copy(alpha = 0.32f), Color(0xFF1B1E28))),
                    RoundedCornerShape(16.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(size * 0.56f))
        }
        return
    }

    // 3D-style TWS Earbuds + Open Case Canvas
    Canvas(
        modifier = Modifier
            .size(size)
            .graphicsLayer { translationY = floatY }
    ) {
        val w = this.size.width
        val h = this.size.height

        // Soft ambient glow behind case
        drawCircle(
            brush = Brush.radialGradient(listOf(accentColor.copy(alpha = 0.28f), Color.Transparent)),
            radius = w * 0.55f,
            center = Offset(w * 0.5f, h * 0.54f)
        )

        // Open case lid (upper rounded shell)
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFECEFF4), Color(0xFFC2C9D6))),
            topLeft = Offset(w * 0.16f, h * 0.08f),
            size = Size(w * 0.68f, h * 0.30f),
            cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
        )
        // Dark interior cavity
        drawRoundRect(
            color = Color(0xFF1B1F2A),
            topLeft = Offset(w * 0.22f, h * 0.24f),
            size = Size(w * 0.56f, h * 0.24f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
        )

        // Left & Right Earbuds peeking out of the open case
        val budBrush = Brush.verticalGradient(listOf(Color.White, Color(0xFFD5DCE6)))
        // Left earbud head + stem
        drawCircle(brush = budBrush, radius = w * 0.095f, center = Offset(w * 0.36f, h * 0.30f))
        drawRoundRect(
            brush = budBrush,
            topLeft = Offset(w * 0.33f, h * 0.35f),
            size = Size(w * 0.065f, h * 0.18f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        // Right earbud head + stem
        drawCircle(brush = budBrush, radius = w * 0.095f, center = Offset(w * 0.64f, h * 0.30f))
        drawRoundRect(
            brush = budBrush,
            topLeft = Offset(w * 0.605f, h * 0.35f),
            size = Size(w * 0.065f, h * 0.18f),
            cornerRadius = CornerRadius(4f, 4f)
        )

        // Lower glossy case body
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFF6F8FB), Color(0xFFBFC6D4))),
            topLeft = Offset(w * 0.14f, h * 0.44f),
            size = Size(w * 0.72f, h * 0.46f),
            cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
        )
        // Front hinge indentation
        drawRoundRect(
            color = Color(0xFF8C94A4),
            topLeft = Offset(w * 0.38f, h * 0.48f),
            size = Size(w * 0.24f, h * 0.045f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        // Green status LED on case front
        drawCircle(
            color = Color(0xFF30D158),
            radius = w * 0.036f,
            center = Offset(w * 0.50f, h * 0.66f)
        )
    }
}

/**
 * Circular battery progress rings for the Expanded Headphone Connect card:
 * - Shows 3 rings (Sol / Sağ / Kılıf) when split levels are available
 * - Shows 1 sleek large circular ring when Android reports a single battery percentage (e.g. Galaxy Buds)
 */
@Composable
fun BluetoothBatteryRingsSection(
    overallBattery: Int?,
    leftBattery: Int?,
    rightBattery: Int?,
    caseBattery: Int?
) {
    val hasSplit = leftBattery != null || rightBattery != null || caseBattery != null
    if (!hasSplit && overallBattery == null) return

    Spacer(modifier = Modifier.height(6.dp))
    if (hasSplit) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            leftBattery?.let { CircularBatteryRing(label = "Sol", level = it, ringSize = 42.dp, strokeDp = 3.5.dp) }
            rightBattery?.let { CircularBatteryRing(label = "Sağ", level = it, ringSize = 42.dp, strokeDp = 3.5.dp) }
            caseBattery?.let { CircularBatteryRing(label = "Kılıf", level = it, ringSize = 42.dp, strokeDp = 3.5.dp) }
        }
    } else if (overallBattery != null) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularBatteryRing(label = "Pil", level = overallBattery, ringSize = 50.dp, strokeDp = 4.5.dp)
        }
    }
}

@Composable
private fun CircularBatteryRing(
    label: String,
    level: Int,
    ringSize: Dp,
    strokeDp: Dp = 4.dp
) {
    val clamped = level.coerceIn(0, 100)
    val ringColor = batteryRingColor(clamped)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.size(ringSize), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(ringSize)) {
                val stroke = strokeDp.toPx()
                val inset = stroke / 2f
                drawArc(
                    color = ringColor.copy(alpha = 0.22f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = Size(size.width - stroke, size.height - stroke),
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = 360f * (clamped / 100f),
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = Size(size.width - stroke, size.height - stroke),
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
            Text(
                text = "%$clamped",
                color = Color.White,
                style = TabularNumericStyle.copy(
                    fontSize = if (ringSize >= 56.dp) 13.sp else 11.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                softWrap = false
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.72f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
