package com.auraisland.core.layout

import com.auraisland.core.model.AnchorMode
import com.auraisland.core.model.AuraSettings
import com.auraisland.core.model.IslandMode
import com.auraisland.core.model.LiveActivity
import kotlin.math.max

data class HorizontalBoundsDp(
    val leftDp: Float,
    val rightDp: Float,
    val widthDp: Float
)

/**
 * Pure Kotlin coordinate math guaranteeing that AuraIsland NEVER clips outside screen bounds
 * on edge-camera devices (Huawei P40/P40 Pro LEFT_EDGE), center-notch devices (Galaxy A17 5G),
 * or center punch-hole devices (Galaxy A36 5G, Galaxy S25 Ultra).
 */
object IslandLayoutMath {

    private const val EDGE_SAFE_MARGIN_DP = 4f
    private const val EXPANDED_SAFE_MARGIN_DP = 8f

    fun computeTargetWidthDp(
        mode: IslandMode,
        primary: LiveActivity?,
        settings: AuraSettings,
        screenWidthDp: Float
    ): Float {
        val safeScreen = screenWidthDp.coerceAtLeast(320f)
        val anchor = settings.resolvedAnchor()
        val isEdge = anchor == AnchorMode.LEFT_EDGE || anchor == AnchorMode.RIGHT_EDGE
        val cutoutPad = if (isEdge) settings.cutoutWidthDp.coerceIn(24f, 96f) else 0f

        return when (mode) {
            IslandMode.IDLE -> settings.compactWidthDp.coerceIn(88f, safeScreen - EDGE_SAFE_MARGIN_DP * 2f)
            IslandMode.COMPACT -> if (isEdge) {
                val maxAllowed = (safeScreen - settings.cutoutEdgeMarginDp - EDGE_SAFE_MARGIN_DP * 2f).coerceAtLeast(120f)
                max(settings.compactWidthDp, cutoutPad + 148f).coerceAtMost(maxAllowed)
            } else {
                max(settings.compactWidthDp, 196f).coerceAtMost(safeScreen - 24f)
            }
            IslandMode.MINIMAL -> if (isEdge) {
                val maxAllowed = (safeScreen - settings.cutoutEdgeMarginDp - 58f).coerceAtLeast(112f)
                max(settings.compactWidthDp, cutoutPad + 128f).coerceAtMost(maxAllowed)
            } else {
                max(settings.compactWidthDp, 174f).coerceAtMost(safeScreen - 68f)
            }
            IslandMode.EXPANDED -> when (primary) {
                is LiveActivity.FaceIdActivity -> 150f // Compact rounded square Face ID card
                else -> {
                    val maxAllowed = (safeScreen - EXPANDED_SAFE_MARGIN_DP * 2f).coerceAtLeast(300f)
                    if (settings.wideExpandedCard) {
                        maxAllowed.coerceAtMost(460f)
                    } else {
                        348f.coerceAtMost(maxAllowed)
                    }
                }
            }
        }
    }

    fun computeHorizontalBoundsDp(
        mode: IslandMode,
        primary: LiveActivity?,
        settings: AuraSettings,
        screenWidthDp: Float
    ): HorizontalBoundsDp {
        val safeScreen = screenWidthDp.coerceAtLeast(320f)
        val width = computeTargetWidthDp(mode, primary, settings, safeScreen)

        if (mode == IslandMode.EXPANDED) {
            val left = ((safeScreen - width) / 2f).coerceIn(EXPANDED_SAFE_MARGIN_DP, (safeScreen - width - EXPANDED_SAFE_MARGIN_DP).coerceAtLeast(EXPANDED_SAFE_MARGIN_DP))
            return HorizontalBoundsDp(leftDp = left, rightDp = left + width, widthDp = width)
        }

        val anchor = settings.resolvedAnchor()
        val maxLeft = (safeScreen - width - EDGE_SAFE_MARGIN_DP).coerceAtLeast(EDGE_SAFE_MARGIN_DP)

        val left = when (anchor) {
            AnchorMode.LEFT_EDGE -> {
                // Anchor strictly to the left edge of the camera cutout; expands rightward only
                (settings.cutoutEdgeMarginDp + settings.offsetXDp).coerceIn(EDGE_SAFE_MARGIN_DP, maxLeft)
            }
            AnchorMode.RIGHT_EDGE -> {
                // Anchor strictly to the right edge of the camera cutout; expands leftward only
                val rightEdge = (safeScreen - settings.cutoutEdgeMarginDp + settings.offsetXDp)
                    .coerceIn(width + EDGE_SAFE_MARGIN_DP, safeScreen - EDGE_SAFE_MARGIN_DP)
                (rightEdge - width).coerceIn(EDGE_SAFE_MARGIN_DP, maxLeft)
            }
            else -> {
                // Center symmetrically around screen midpoint + user X offset
                val centerX = (safeScreen / 2f) + settings.offsetXDp
                (centerX - width / 2f).coerceIn(EDGE_SAFE_MARGIN_DP, maxLeft)
            }
        }
        return HorizontalBoundsDp(leftDp = left, rightDp = left + width, widthDp = width)
    }
}
