package com.auraisland.presets

import android.content.Context
import android.os.Build
import android.view.View
import android.view.WindowInsets
import com.auraisland.presets.model.CutoutGeometry
import kotlin.math.max

/**
 * Automatically detects the device's physical camera cutout using Android 9+ (API 28)
 * DisplayCutout API and converts bounding rects into dp-based Dynamic Island geometry.
 */
object DisplayCutoutDetector {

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

        // Pick top cutout rect (camera hole / pill / notch)
        val topRect = rects
            .filter { it.top <= (60f * density).toInt() }
            .minByOrNull { it.top }
            ?: return null

        val centerXPx = (topRect.left + topRect.right) / 2f
        val offsetXDp = (centerXPx - screenWidthPx / 2f) / density
        val offsetYDp = (topRect.top / density).coerceIn(2f, 28f)
        val cutoutWidthDp = topRect.width() / density
        val cutoutHeightDp = topRect.height() / density

        val compactWidthDp = max(124f, cutoutWidthDp + 86f).coerceAtMost(210f)
        val compactHeightDp = max(34f, cutoutHeightDp + 10f).coerceIn(32f, 44f)
        val cornerRadiusDp = (compactHeightDp * 0.65f).coerceIn(18f, 28f)

        return CutoutGeometry(
            offsetXDp = offsetXDp,
            offsetYDp = offsetYDp,
            compactWidthDp = compactWidthDp,
            compactHeightDp = compactHeightDp,
            cornerRadiusDp = cornerRadiusDp
        )
    }

    fun hasPhysicalCutout(windowInsets: WindowInsets?): Boolean {
        if (windowInsets == null) return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            windowInsets.displayCutout?.boundingRects?.isNotEmpty() == true
        } else {
            false
        }
    }
}
