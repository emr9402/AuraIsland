package com.auraisland.presets

import android.content.Context
import android.os.Build
import android.view.View
import android.view.WindowInsets
import com.auraisland.core.model.AnchorMode
import com.auraisland.presets.model.CutoutGeometry
import kotlin.math.max

/**
 * Automatically detects the device's physical camera cutout using Android 9+ (API 28)
 * DisplayCutout API and classifies anchor mode (LEFT_EDGE for P40/P40 Pro, RIGHT_EDGE, or CENTER).
 */
object DisplayCutoutDetector {

    /**
     * Pure Kotlin anchor classifier (JVM unit testable).
     */
    fun classifyAnchor(cutoutCenterXPx: Float, screenWidthPx: Int): AnchorMode {
        if (screenWidthPx <= 0) return AnchorMode.CENTER
        val ratio = cutoutCenterXPx / screenWidthPx.toFloat()
        return when {
            ratio < 0.35f -> AnchorMode.LEFT_EDGE
            ratio > 0.65f -> AnchorMode.RIGHT_EDGE
            else -> AnchorMode.CENTER
        }
    }

    fun detectFromView(view: View): CutoutGeometry? {
        val insets = view.rootWindowInsets ?: return null
        return detectFromInsets(view.context, insets, view.width)
    }

    fun detectFromInsets(
        context: Context,
        windowInsets: WindowInsets,
        screenWidthPxOverride: Int = 0
    ): CutoutGeometry? {
        val cutout = windowInsets.displayCutout ?: return null
        val rects = cutout.boundingRects
        if (rects.isEmpty()) return null

        val dm = context.resources.displayMetrics
        val density = dm.density.coerceAtLeast(1f)
        val screenWidthPx = if (screenWidthPxOverride > 0) screenWidthPxOverride else dm.widthPixels

        val topRect = rects
            .filter { it.top <= (64f * density).toInt() }
            .minByOrNull { it.top }
            ?: return null

        val centerXPx = (topRect.left + topRect.right) / 2f
        val anchorMode = classifyAnchor(centerXPx, screenWidthPx)
        val cutoutLeftDp = (topRect.left / density).coerceAtLeast(0f)
        val cutoutRightDp = (topRect.right / density).coerceAtLeast(cutoutLeftDp + 1f)
        val cutoutTopDp = (topRect.top / density).coerceAtLeast(0f)
        val cutoutBottomDp = max(topRect.bottom / density, cutout.safeInsetTop / density).coerceIn(22f, 72f)
        val cutoutWidthDp = (topRect.width() / density).coerceIn(22f, 130f)
        val cutoutHeightDp = (topRect.height() / density).coerceIn(18f, 56f)

        val edgeMarginDp = when (anchorMode) {
            AnchorMode.LEFT_EDGE -> ((topRect.left / density) - 4f).coerceIn(4f, 40f)
            AnchorMode.RIGHT_EDGE -> (((screenWidthPx - topRect.right) / density) - 4f).coerceIn(4f, 40f)
            else -> 12f
        }

        val offsetXDp = when (anchorMode) {
            AnchorMode.CENTER -> (centerXPx - screenWidthPx / 2f) / density
            else -> 0f // Locked to camera edge via edgeMarginDp so pill expands strictly inward
        }

        val compactWidthDp = when (anchorMode) {
            AnchorMode.LEFT_EDGE, AnchorMode.RIGHT_EDGE -> max(96f, cutoutWidthDp + 44f).coerceAtMost(150f)
            else -> 96f
        }
        val compactHeightDp = max(32f, cutoutHeightDp.coerceAtMost(40f)).coerceIn(30f, 42f)
        val cornerRadiusDp = (compactHeightDp * 0.65f).coerceIn(16f, 26f)

        return CutoutGeometry(
            anchorMode = anchorMode,
            edgeMarginDp = edgeMarginDp,
            cutoutWidthDp = cutoutWidthDp,
            offsetXDp = offsetXDp,
            offsetYDp = 0f,
            compactWidthDp = compactWidthDp,
            compactHeightDp = compactHeightDp,
            cornerRadiusDp = cornerRadiusDp,
            cutoutLeftDp = cutoutLeftDp,
            cutoutRightDp = cutoutRightDp,
            cutoutTopDp = cutoutTopDp,
            cutoutBottomDp = cutoutBottomDp
        )
    }

    fun hasPhysicalCutout(windowInsets: WindowInsets?): Boolean {
        if (windowInsets == null) return false
        return windowInsets.displayCutout?.boundingRects?.isNotEmpty() == true
    }
}
