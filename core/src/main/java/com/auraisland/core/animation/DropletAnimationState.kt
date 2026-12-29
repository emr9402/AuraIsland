package com.auraisland.core.animation

/**
 * Pure Kotlin 3-stage Liquid Droplet state machine & physics interpolator (JVM unit-testable).
 *
 * Stages on expand (0f -> 1f):
 * 1. ATTACHED (<= 0.01f): compact/idle pill rests cleanly with no droplet visible.
 * 2. DETACHING_DROPLET (0.01f..0.32f): a small circular droplet detaches from the pill's bottom-center with a liquid neck bridge.
 * 3. FALLING_GROWING (0.32f..0.72f): droplet drops downward while smoothly expanding width/height/scale.
 * 4. EXPANDED_CARD (0.72f..1.0f): droplet settles at target Y and morphs into the full Expanded Card with content fade-in.
 *
 * On collapse (isExpanding = false): reverses smoothly back into a droplet rising into the upper pill.
 */
enum class DropletPhase {
    ATTACHED,
    DETACHING_DROPLET,
    FALLING_GROWING,
    EXPANDED_CARD,
    COLLAPSING_DROPLET
}

data class DropletFrame(
    val phase: DropletPhase,
    val widthDp: Float,
    val heightDp: Float,
    val cornerRadiusDp: Float,
    val translationYDp: Float,
    val scale: Float,
    val contentAlpha: Float,
    val neckAlpha: Float,
    val orbRimAlpha: Float = 0f
)

object DropletPhysics {

    private fun lerp(start: Float, end: Float, t: Float): Float = start + (end - start) * t

    fun resolvePhase(progress: Float, isExpanding: Boolean): DropletPhase {
        val p = progress.coerceIn(0f, 1f)
        return when {
            p <= 0.01f -> DropletPhase.ATTACHED
            !isExpanding && p < 0.99f -> DropletPhase.COLLAPSING_DROPLET
            p < 0.32f -> DropletPhase.DETACHING_DROPLET
            p < 0.72f -> DropletPhase.FALLING_GROWING
            else -> DropletPhase.EXPANDED_CARD
        }
    }

    fun computeFrame(
        progress: Float,
        isExpanding: Boolean,
        targetExpandedWidthDp: Float,
        targetExpandedHeightDp: Float,
        targetExpandedCornerDp: Float,
        dropDistanceDp: Float = 44f
    ): DropletFrame {
        val p = progress.coerceIn(0f, 1f)
        val phase = resolvePhase(p, isExpanding)

        val safeW = targetExpandedWidthDp.coerceAtLeast(120f)
        val safeH = targetExpandedHeightDp.coerceAtLeast(80f)
        val safeR = targetExpandedCornerDp.coerceAtLeast(16f)

        return when {
            p < 0.32f -> {
                val t1 = (p / 0.32f).coerceIn(0f, 1f)
                val d = lerp(28f, 44f, t1)
                DropletFrame(
                    phase = phase,
                    widthDp = d,
                    heightDp = d,
                    cornerRadiusDp = d / 2f,
                    translationYDp = lerp(0f, 14f, t1),
                    scale = lerp(0.72f, 0.94f, t1),
                    contentAlpha = 0f,
                    neckAlpha = (1f - t1 * 0.9f).coerceIn(0f, 1f),
                    orbRimAlpha = lerp(0.55f, 1.0f, t1)
                )
            }
            p < 0.72f -> {
                val t2 = ((p - 0.32f) / 0.40f).coerceIn(0f, 1f)
                val w = lerp(44f, safeW * 0.68f, t2)
                val h = lerp(44f, safeH * 0.64f, t2)
                val startCorner = 22f
                val endCorner = (safeR * 1.15f).coerceAtMost(h / 2f)
                DropletFrame(
                    phase = phase,
                    widthDp = w,
                    heightDp = h,
                    cornerRadiusDp = lerp(startCorner, endCorner, t2).coerceAtMost(minOf(w, h) / 2f),
                    translationYDp = lerp(14f, dropDistanceDp, t2),
                    scale = lerp(0.94f, 1.0f, t2),
                    contentAlpha = 0f,
                    neckAlpha = 0f,
                    orbRimAlpha = lerp(1.0f, 0.28f, t2)
                )
            }
            else -> {
                val t3 = ((p - 0.72f) / 0.28f).coerceIn(0f, 1f)
                val w = lerp(safeW * 0.68f, safeW, t3)
                val h = lerp(safeH * 0.64f, safeH, t3)
                val startCorner = (safeR * 1.15f).coerceAtMost(h / 2f)
                DropletFrame(
                    phase = phase,
                    widthDp = w,
                    heightDp = h,
                    cornerRadiusDp = lerp(startCorner, safeR, t3).coerceAtMost(minOf(w, h) / 2f),
                    translationYDp = dropDistanceDp,
                    scale = 1f,
                    contentAlpha = t3,
                    neckAlpha = 0f,
                    orbRimAlpha = lerp(0.28f, 0f, t3)
                )
            }
        }
    }
}
