package com.auraisland.core.cache

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.collection.LruCache
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Memory-safe LRU bitmap cache (4 MB cap) that downscales all avatars and album art
 * to at most 128x128 px to prevent OOM and minimize RAM footprint.
 */
class BitmapLruCache(
    maxMemoryBytes: Int = 4 * 1024 * 1024
) {
    private val cache = object : LruCache<String, Bitmap>(maxMemoryBytes) {
        override fun sizeOf(key: String, value: Bitmap): Int {
            return value.allocationByteCount.coerceAtLeast(1)
        }
    }

    fun get(key: String?): Bitmap? {
        if (key.isNullOrBlank()) return null
        val bmp = cache.get(key)
        return if (bmp != null && !bmp.isRecycled) bmp else null
    }

    fun put(key: String, source: Bitmap): Bitmap {
        val scaled = downscaleToMax128(source)
        cache.put(key, scaled)
        return scaled
    }

    fun putDrawable(key: String, drawable: Drawable): Bitmap {
        val existing = get(key)
        if (existing != null) return existing
        val bitmap = drawableToBitmap(drawable, MAX_DIMENSION_PX)
        cache.put(key, bitmap)
        return bitmap
    }

    fun remove(key: String?) {
        if (key != null) {
            cache.remove(key)
        }
    }

    fun clear() {
        cache.evictAll()
    }

    fun sizeBytes(): Int = cache.size()

    companion object {
        const val MAX_DIMENSION_PX = 128

        fun downscaleToMax128(source: Bitmap): Bitmap {
            val width = source.width
            val height = source.height
            if (width <= 0 || height <= 0) return source
            val maxSide = max(width, height)
            if (maxSide <= MAX_DIMENSION_PX) return source
            val ratio = MAX_DIMENSION_PX.toFloat() / maxSide.toFloat()
            val targetW = (width * ratio).roundToInt().coerceAtLeast(1)
            val targetH = (height * ratio).roundToInt().coerceAtLeast(1)
            return Bitmap.createScaledBitmap(source, targetW, targetH, true)
        }

        private fun drawableToBitmap(drawable: Drawable, maxSize: Int): Bitmap {
            if (drawable is BitmapDrawable && drawable.bitmap != null && !drawable.bitmap.isRecycled) {
                return downscaleToMax128(drawable.bitmap)
            }
            val intrinsicW = drawable.intrinsicWidth.takeIf { it > 0 } ?: maxSize
            val intrinsicH = drawable.intrinsicHeight.takeIf { it > 0 } ?: maxSize
            val maxSide = max(intrinsicW, intrinsicH)
            val ratio = (maxSize.toFloat() / maxSide.toFloat()).coerceAtMost(1f)
            val targetW = (intrinsicW * ratio).roundToInt().coerceAtLeast(1)
            val targetH = (intrinsicH * ratio).roundToInt().coerceAtLeast(1)
            val bitmap = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            drawable.setBounds(0, 0, targetW, targetH)
            drawable.draw(canvas)
            return bitmap
        }
    }
}
