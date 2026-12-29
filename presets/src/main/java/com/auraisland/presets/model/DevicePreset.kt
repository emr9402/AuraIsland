package com.auraisland.presets.model

import com.auraisland.core.model.AnchorMode
import kotlinx.serialization.Serializable

@Serializable
enum class CutoutType {
    CENTER_PUNCH_HOLE,
    LEFT_PUNCH_HOLE,
    CENTER_PILL,
    LEFT_PILL,
    TRIPLE_HOLE,
    NOTCH,
    WATERDROP,
    NONE
}

@Serializable
data class DevicePreset(
    val id: String,
    val brand: String,
    val modelName: String,
    val modelPatterns: List<String> = emptyList(),
    val cutoutType: CutoutType = CutoutType.CENTER_PUNCH_HOLE,
    val anchorMode: AnchorMode = AnchorMode.CENTER,
    val edgeMarginDp: Float = 12f,
    val cutoutWidthDp: Float = 36f,
    val offsetXDp: Float = 0f,
    val offsetYDp: Float = 9f,
    val compactWidthDp: Float = 96f,
    val compactHeightDp: Float = 36f,
    val cornerRadiusDp: Float = 24f,
    val cutoutBottomDp: Float = 34f,
    val notes: String = ""
)

data class CutoutGeometry(
    val anchorMode: AnchorMode,
    val edgeMarginDp: Float,
    val cutoutWidthDp: Float,
    val offsetXDp: Float,
    val offsetYDp: Float,
    val compactWidthDp: Float,
    val compactHeightDp: Float,
    val cornerRadiusDp: Float,
    val cutoutLeftDp: Float = 0f,
    val cutoutRightDp: Float = 0f,
    val cutoutTopDp: Float = 0f,
    val cutoutBottomDp: Float = 34f
)
