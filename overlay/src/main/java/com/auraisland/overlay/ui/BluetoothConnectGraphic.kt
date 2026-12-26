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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auraisland.core.model.BluetoothDeviceCategory

/**
 * Animated vector badge & circular battery ring for TWS earbuds, over-ear headphones,
 * car audio systems, and Bluetooth speakers.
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
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        contentAlignment = Alignment.Center
    ) {
        if (batteryLevel != null) {
            val pct = (batteryLevel.coerceIn(0, 100)) / 100f
            val ringColor = when {
                batteryLevel <= 20 -> Color(0xFFFF453A)
                batteryLevel <= 40 -> Color(0xFFFF9F0A)
                else -> Color(0xFF30D158)
            }
            Canvas(modifier = Modifier.size(size)) {
                val stroke = 3.dp.toPx()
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
            modifier = Modifier.size(size * 0.52f)
        )
    }
}

@Composable
fun BluetoothBatterySplitRow(
    leftBattery: Int?,
    rightBattery: Int?,
    caseBattery: Int?
) {
    if (leftBattery == null && rightBattery == null && caseBattery == null) return
    Spacer(modifier = Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        leftBattery?.let { BatteryChip(label = "Sol", value = it) }
        rightBattery?.let { BatteryChip(label = "Sağ", value = it) }
        caseBattery?.let { BatteryChip(label = "Kılıf", value = it) }
    }
}

@Composable
private fun BatteryChip(label: String, value: Int) {
    val color = when {
        value <= 20 -> Color(0xFFFF453A)
        value <= 40 -> Color(0xFFFF9F0A)
        else -> Color(0xFF30D158)
    }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color.White.copy(alpha = 0.72f), fontSize = 10.sp)
        Spacer(modifier = Modifier.width(4.dp))
        Text("$value%", color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}
