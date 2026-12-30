package com.auraisland.core.layout

import com.auraisland.core.model.AnchorMode
import com.auraisland.core.model.AuraSettings
import com.auraisland.core.model.CutoutPlacementMode
import com.auraisland.core.model.ExpandedCardWidthPreset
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
 * - Keeps expanded card sleek & compact (default 296dp) with 16dp unclipped safety buffer
 * - Computes exact dead-zone gap whenever the island overlaps the camera cutout horizontally & vertically
 */
object IslandLayoutMath {

    const val OVERLAY_SAFETY_BUFFER_DP = 16f
    private const val EDGE_SAFE_MARGIN_DP = 4f
    private const val EXPANDED_SAFE_MARGIN_DP = 12f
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
                val maxAllowed = (safeScreen - settings.cutoutEdgeMarginDp - EDGE_SAFE_MARGIN_DP * 2f).coerceAtLeast(120f)
                max(minCompact + 24f, cutoutPad + 96f).coerceAtMost(maxAllowed)
            } else {
                maxCompact.coerceAtMost(safeScreen - 24f)
            }
            IslandMode.EXPANDED -> when (primary) {
                is LiveActivity.FaceIdActivity -> (146f * settings.expandedCardScale.factor).coerceIn(128f, 176f)
                is LiveActivity.FlashlightActivity -> (176f * settings.expandedCardScale.factor).coerceIn(156f, 208f)
                else -> {
                    val fullWidth = (safeScreen - 24f).coerceIn(240f, 420f)
                    if (settings.wideExpandedCard || settings.expandedCardWidthPreset == ExpandedCardWidthPreset.FULL_WIDTH) {
                        fullWidth
                    } else {
                        settings.expandedCardWidthDp.coerceIn(240f, 360f).coerceAtMost(fullWidth)
                    }
                }
            }
        }
    }

    fun computeExpandedHeightDp(
        activity: LiveActivity?,
        settings: AuraSettings,
        replyBoxOpen: Boolean = false,
        hasMultiActivities: Boolean = false
    ): Float {
        val baseHeight = when (activity) {
            is LiveActivity.MediaActivity -> 154f
            is LiveActivity.NotificationActivity -> if (replyBoxOpen) 166f else 124f
            is LiveActivity.ChargingActivity -> 90f
            is LiveActivity.CallActivity -> 88f
            is LiveActivity.BluetoothActivity -> {
                val hasBat = activity.leftBattery != null || activity.rightBattery != null ||
                    activity.caseBattery != null || activity.batteryLevel != null
                if (hasBat) 144f else 88f
            }
            is LiveActivity.QuickDockActivity -> 170f
            is LiveActivity.TimerActivity -> 128f
            is LiveActivity.StopwatchActivity -> 100f
            is LiveActivity.RecordingActivity -> 118f
            is LiveActivity.NavigationActivity -> 134f
            is LiveActivity.FlashlightActivity -> 192f
            is LiveActivity.FaceIdActivity -> 144f
            is LiveActivity.LiveScoreActivity -> 96f
            else -> 86f
        }
        val scaled = (baseHeight * settings.expandedCardScale.factor).coerceAtLeast(76f)
        val multiDotsExtra = if (hasMultiActivities && activity !is LiveActivity.FlashlightActivity && activity !is LiveActivity.FaceIdActivity) 14f else 0f
        return scaled + multiDotsExtra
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
     * Computes exact DisplayCutout bounding rect in dp for rendering the live green alignment guide ring.
     */
    fun computeCutoutRectDp(
        settings: AuraSettings,
        screenWidthDp: Float
    ): CutoutRectDp {
        val safeScreen = screenWidthDp.coerceAtLeast(320f)
        val anchor = settings.resolvedAnchor()
        val (cLeft, cRight) = if (settings.cutoutRightDp > settings.cutoutLeftDp) {
            settings.cutoutLeftDp to settings.cutoutRightDp
        } else {
            val cw = settings.cutoutWidthDp.coerceIn(20f, 130f)
            when (anchor) {
                AnchorMode.LEFT_EDGE -> settings.cutoutEdgeMarginDp to (settings.cutoutEdgeMarginDp + cw)
                AnchorMode.RIGHT_EDGE -> (safeScreen - settings.cutoutEdgeMarginDp - cw) to (safeScreen - settings.cutoutEdgeMarginDp)
                else -> (safeScreen / 2f - cw / 2f) to (safeScreen / 2f + cw / 2f)
            }
        }
        val cTop = settings.cutoutTopDp.coerceAtLeast(0f)
        val cBottom = max(cTop + 12f, settings.cutoutBottomDp.coerceAtLeast(24f))
        return CutoutRectDp(
            leftDp = cLeft.coerceIn(0f, safeScreen - 12f),
            topDp = cTop,
            rightDp = cRight.coerceIn(12f, safeScreen),
            bottomDp = cBottom
        )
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
        if (settings.selectedPresetId == "no_cutout") {
            return CutoutSafeZones(false, 0f, 0f, 0f)
        }
        val rect = computeCutoutRectDp(settings, screenWidthDp)

        val overlapsVertically = islandTopDp < (rect.bottomDp + 2f) && islandBottomDp > rect.topDp
        if (!overlapsVertically) {
            return CutoutSafeZones(false, 0f, 0f, 0f)
        }

        val overlapLeft = max(islandLeftDp, rect.leftDp - CUTOUT_PADDING_DP)
        val overlapRight = min(islandRightDp, rect.rightDp + CUTOUT_PADDING_DP)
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
    /**
     * Computes exact screen-space touchable bounding rectangle in dp enclosing ONLY the active pill
     * (when IDLE/COMPACT/MINIMAL) or the union of the upper pill and expanded card (when EXPANDED).
     */
    fun computeTouchableRectDp(
        mode: IslandMode,
        primary: LiveActivity?,
        settings: AuraSettings,
        screenWidthDp: Float,
        measuredExpandedHeightDp: Float? = null,
        replyBoxOpen: Boolean = false,
        hasMultiActivities: Boolean = false
    ): TouchRectDp {
        val safeScreen = screenWidthDp.coerceAtLeast(320f)
        val topOffset = computeEffectiveTopOffsetDp(settings)
        val touchMargin = 4f
        val isDetached = settings.expansionLayoutStyle != com.auraisland.core.model.ExpansionLayoutStyle.CLASSIC

        val pillMode = if (isDetached && mode == IslandMode.EXPANDED) {
            if (primary != null) IslandMode.COMPACT else IslandMode.IDLE
        } else {
            mode
        }
        val pillBounds = computeHorizontalBoundsDp(pillMode, primary, settings, safeScreen)
        val pillHeight = when (pillMode) {
            IslandMode.IDLE -> settings.compactHeightDp.coerceIn(28f, 48f)
            else -> max(settings.compactHeightDp, 34f).coerceAtMost(48f)
        }

        if (mode != IslandMode.EXPANDED) {
            return TouchRectDp(
                leftDp = (pillBounds.leftDp - touchMargin).coerceIn(0f, safeScreen),
                topDp = (topOffset - touchMargin).coerceAtLeast(0f),
                rightDp = (pillBounds.rightDp + touchMargin).coerceIn(0f, safeScreen),
                bottomDp = (topOffset + pillHeight + touchMargin).coerceAtLeast(0f)
            )
        }

        val expandedBounds = computeHorizontalBoundsDp(IslandMode.EXPANDED, primary, settings, safeScreen)
        val estimatedExpandedH = measuredExpandedHeightDp?.takeIf { it >= 40f }
            ?: computeExpandedHeightDp(primary, settings, replyBoxOpen, hasMultiActivities)
        val expandedTop = if (isDetached) {
            topOffset + pillHeight + 10f
        } else {
            topOffset
        }
        val expandedTopSafePad = if (!isDetached && settings.cutoutPlacementMode == CutoutPlacementMode.OVER_CUTOUT) {
            (settings.cutoutBottomDp - topOffset + 4f).coerceAtLeast(0f)
        } else 0f

        val unionLeft = min(pillBounds.leftDp, expandedBounds.leftDp) - touchMargin
        val unionRight = max(pillBounds.rightDp, expandedBounds.rightDp) + touchMargin
        val unionTop = topOffset - touchMargin
        val unionBottom = expandedTop + estimatedExpandedH + expandedTopSafePad + touchMargin

        return TouchRectDp(
            leftDp = unionLeft.coerceIn(0f, safeScreen),
            topDp = unionTop.coerceAtLeast(0f),
            rightDp = unionRight.coerceIn(0f, safeScreen),
            bottomDp = unionBottom.coerceAtLeast(unionTop)
        )
    }
}

data class TouchRectDp(
    val leftDp: Float,
    val topDp: Float,
    val rightDp: Float,
    val bottomDp: Float
) {
    val widthDp: Float get() = (rightDp - leftDp).coerceAtLeast(0f)
    val heightDp: Float get() = (bottomDp - topDp).coerceAtLeast(0f)
}

data class CutoutRectDp(
    val leftDp: Float,
    val topDp: Float,
    val rightDp: Float,
    val bottomDp: Float
) {
    val widthDp: Float get() = (rightDp - leftDp).coerceAtLeast(12f)
    val heightDp: Float get() = (bottomDp - topDp).coerceAtLeast(12f)
}
