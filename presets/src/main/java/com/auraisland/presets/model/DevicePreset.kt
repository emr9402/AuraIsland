package com.auraisland.presets.model

import kotlinx.serialization.Serializable

@Serializable
enum class CutoutType {
    CENTER_PUNCH_HOLE,
    LEFT_PUNCH_HOLE,
    CENTER_PILL,
    LEFT_PILL,
    TRIPLE_HOLE,
    NOTCH,
    WATERDROP
}

@Serializable
data class DevicePreset(
    val id: String,
    val brand: String,
    val modelName: String,
    val modelPatterns: List<String> = emptyList(),
    val cutoutType: CutoutType = CutoutType.CENTER_PUNCH_HOLE,
    val offsetXDp: Float = 0f,
    val offsetYDp: Float = 9f,
    val compactWidthDp: Float = 126f,
    val compactHeightDp: Float = 36f,
    val cornerRadiusDp: Float = 24f,
    val notes: String = ""
)

data class CutoutGeometry(
    val offsetXDp: Float,
    val offsetYDp: Float,
    val compactWidthDp: Float,
    val compactHeightDp: Float,
    val cornerRadiusDp: Float
)
