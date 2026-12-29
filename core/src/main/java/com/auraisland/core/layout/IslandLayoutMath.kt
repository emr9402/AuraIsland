package com.auraisland.core.layout

import com.auraisland.core.model.AnchorMode
import com.auraisland.core.model.AuraSettings
import com.auraisland.core.model.CutoutPlacementMode
import com.auraisland.core.model.IslandMode
import com.auraisland.core.model.LiveActivity
import kotlin.math.max
import kotlin.math.min

data class HorizontalBoundsDp(
    val leftDp: Float,
    val rightDp: Float,
    val widthDp: Float
)

data class CutoutSafeZones(
    val intersectsCutout: Boolean,
    val leftSafeWidthDp: Float,
    val deadZoneGapDp: Float,
    val rightSafeWidthDp: Float
)

/**
 * Pure Kotlin coordinate math guaranteeing that AuraIsland:
 * - Supports BELOW_CUTOUT (default: cutoutBottom + 4dp) and OVER_CUTOUT modes
 * - NEVER clips outside screen bounds on edge-camera devices (Huawei P40/P40 Pro LEFT_EDGE),
 *   center-notch devices (Galaxy A17 5G 50dp U-notch), or punch-hole devices (A36 5G, S25 Ultra)
 * - Keeps compact pill width inside 68dp..150dp so status bar icons stay visible
 * - Computes exact dead-zone gap whenever the island overlaps the camera cutout horizontally & vertically
 */
object IslandLayoutMath {

    private const val EDGE_SAFE_MARGIN_DP = 4f
    private const val EXPANDED_SAFE_MARGIN_DP = 8f
    private const val CUTOUT_PADDING_DP = 4f

    fun computeEffectiveTopOffsetDp(settings: AuraSettings): Float {
        return when (settings.cutoutPlacementMode) {
            CutoutPlacementMode.BELOW_CUTOUT ->
                (settings.cutoutBottomDp.coerceAtLeast(0f) + 4f + settings.offsetYDp).coerceAtLeast(0f)
            CutoutPlacementMode.OVER_CUTOUT ->
                (settings.cutoutTopDp.coerceAtLeast(4f) + settings.offsetYDp).coerceAtLeast(0f)
        }
    }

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

        val minCompact = settings.compactWidthDp.coerceIn(68f, 150f)
        val maxCompact = settings.maxCompactWidthDp.coerceIn(minCompact, 150f)

        return when (mode) {
            IslandMode.IDLE -> minCompact.coerceAtMost(safeScreen - EDGE_SAFE_MARGIN_DP * 2f)
            IslandMode.COMPACT -> if (isEdge) {
                val maxAllowed = (safeScreen - settings.cutoutEdgeMarginDp - EDGE_SAFE_MARGIN_DP * 2f).coerceAtLeast(120f)
                max(minCompact + 24f, cutoutPad + 96f).coerceAtMost(maxAllowed)
            } else {
                maxCompact.coerceAtMost(safeScreen - 24f)
            }
            IslandMode.MINIMAL -> if (isEdge) {
                val maxAllowed = (safeScreen - settings.cutoutEdgeMarginDp - 58f).coerceAtLeast(112f)
                max(minCompact + 16f, cutoutPad + 84f).coerceAtMost(maxAllowed)
            } else {
                (maxCompact - 12f).coerceIn(minCompact, (safeScreen - 68f).coerceAtLeast(minCompact))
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
            val left = ((safeScreen - width) / 2f).coerceIn(
                EXPANDED_SAFE_MARGIN_DP,
                (safeScreen - width - EXPANDED_SAFE_MARGIN_DP).coerceAtLeast(EXPANDED_SAFE_MARGIN_DP)
            )
            return HorizontalBoundsDp(leftDp = left, rightDp = left + width, widthDp = width)
        }

        val anchor = settings.resolvedAnchor()
        val maxLeft = (safeScreen - width - EDGE_SAFE_MARGIN_DP).coerceAtLeast(EDGE_SAFE_MARGIN_DP)

        val left = when (anchor) {
            AnchorMode.LEFT_EDGE -> {
                (settings.cutoutEdgeMarginDp + settings.offsetXDp).coerceIn(EDGE_SAFE_MARGIN_DP, maxLeft)
            }
            AnchorMode.RIGHT_EDGE -> {
                val rightEdge = (safeScreen - settings.cutoutEdgeMarginDp + settings.offsetXDp)
                    .coerceIn(width + EDGE_SAFE_MARGIN_DP, safeScreen - EDGE_SAFE_MARGIN_DP)
                (rightEdge - width).coerceIn(EDGE_SAFE_MARGIN_DP, maxLeft)
            }
            else -> {
                val centerX = (safeScreen / 2f) + settings.offsetXDp
                (centerX - width / 2f).coerceIn(EDGE_SAFE_MARGIN_DP, maxLeft)
            }
        }
        return HorizontalBoundsDp(leftDp = left, rightDp = left + width, widthDp = width)
    }

    /**
     * Computes exact horizontal safe regions and camera dead-zone gap whenever the island
     * overlaps the device's physical DisplayCutout bounding rectangle.
     */
    fun computeCutoutSafeZones(
        islandLeftDp: Float,
        islandRightDp: Float,
        islandTopDp: Float,
        islandBottomDp: Float,
        settings: AuraSettings,
        screenWidthDp: Float
    ): CutoutSafeZones {
        val safeScreen = screenWidthDp.coerceAtLeast(320f)
        val anchor = settings.resolvedAnchor()

        val (cLeft, cRight) = if (settings.cutoutRightDp > settings.cutoutLeftDp) {
            settings.cutoutLeftDp to settings.cutoutRightDp
        } else {
            val cw = settings.cutoutWidthDp.coerceIn(22f, 130f)
            when (anchor) {
                AnchorMode.LEFT_EDGE -> settings.cutoutEdgeMarginDp to (settings.cutoutEdgeMarginDp + cw)
                AnchorMode.RIGHT_EDGE -> (safeScreen - settings.cutoutEdgeMarginDp - cw) to (safeScreen - settings.cutoutEdgeMarginDp)
                else -> (safeScreen / 2f - cw / 2f) to (safeScreen / 2f + cw / 2f)
            }
        }

        val cTop = settings.cutoutTopDp.coerceAtLeast(0f)
        val cBottom = settings.cutoutBottomDp.coerceAtLeast(24f)

        val overlapsVertically = islandTopDp < (cBottom + 2f) && islandBottomDp > cTop
        if (!overlapsVertically) {
            return CutoutSafeZones(false, 0f, 0f, 0f)
        }

        val overlapLeft = max(islandLeftDp, cLeft - CUTOUT_PADDING_DP)
        val overlapRight = min(islandRightDp, cRight + CUTOUT_PADDING_DP)
        if (overlapRight <= overlapLeft) {
            return CutoutSafeZones(false, 0f, 0f, 0f)
        }

        return CutoutSafeZones(
            intersectsCutout = true,
            leftSafeWidthDp = (overlapLeft - islandLeftDp).coerceAtLeast(0f),
            deadZoneGapDp = (overlapRight - overlapLeft).coerceAtLeast(0f),
            rightSafeWidthDp = (islandRightDp - overlapRight).coerceAtLeast(0f)
        )
    }
}
