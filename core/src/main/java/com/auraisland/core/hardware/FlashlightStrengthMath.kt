package com.auraisland.core.hardware

import kotlin.math.roundToInt

/**
 * Pure Kotlin helper mapping 5 user-facing brightness steps (20%..100%)
 * onto Android 13+ CameraManager.turnOnTorchWithStrengthLevel ranges.
 */
object FlashlightStrengthMath {
    const val MAX_USER_STEPS = 5

    fun levelToPercent(level: Int): Int {
        return level.coerceIn(0, MAX_USER_STEPS) * 20
    }

    fun levelToHardwareStrength(level: Int, maxHardwareLevel: Int): Int {
        if (maxHardwareLevel <= 1) return 1
        val clamped = level.coerceIn(1, MAX_USER_STEPS)
        return ((clamped / MAX_USER_STEPS.toFloat()) * maxHardwareLevel)
            .roundToInt()
            .coerceIn(1, maxHardwareLevel)
    }
}
