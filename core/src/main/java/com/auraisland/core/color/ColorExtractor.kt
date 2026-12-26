package com.auraisland.core.color

import android.graphics.Bitmap
import androidx.palette.graphics.Palette
import kotlin.math.max
import kotlin.math.min

/**
 * Extracts vibrant, OLED-friendly accent colors from known app packages, notification colors,
 * or bitmaps (album art / app icons) via AndroidX Palette.
 */
object ColorExtractor {

    private val knownAppColors = mapOf(
        "com.whatsapp" to 0xFF25D366,
        "com.whatsapp.w4b" to 0xFF25D366,
        "com.instagram.android" to 0xFFE1306C,
        "com.instagram.lite" to 0xFFE1306C,
        "org.telegram.messenger" to 0xFF2AABEE,
        "org.telegram.messenger.web" to 0xFF2AABEE,
        "org.telegram.plus" to 0xFF2AABEE,
        "com.google.android.youtube" to 0xFFFF0000,
        "com.google.android.apps.youtube.music" to 0xFFFF0033,
        "com.spotify.music" to 0xFF1DB954,
        "com.apple.android.music" to 0xFFFA243C,
        "com.twitter.android" to 0xFF1D9BF0,
        "com.zhiliaoapp.musically" to 0xFFFF0050,
        "com.ss.android.ugc.trill" to 0xFFFF0050,
        "com.discord" to 0xFF5865F2,
        "com.facebook.orca" to 0xFF0084FF,
        "com.facebook.katana" to 0xFF1877F2,
        "org.thoughtcrime.securesms" to 0xFF3A76F0,
        "com.snapchat.android" to 0xFFFFFC00,
        "com.google.android.apps.messaging" to 0xFF1A73E8,
        "com.samsung.android.messaging" to 0xFF0381FE,
        "com.huawei.message" to 0xFF007DFF,
        "com.huawei.music" to 0xFFFF2E55,
        "com.sec.android.app.music" to 0xFF7B61FF,
        "com.soundcloud.android" to 0xFFFF5500,
        "com.reddit.frontpage" to 0xFFFF4500,
        "com.linkedin.android" to 0xFF0A66C2,
        "com.amazon.mp3" to 0xFF00A8E1,
        "com.deezer.android.app" to 0xFFA238FF,
        "tv.twitch.android.app" to 0xFF9146FF,
        "com.netflix.mediaclient" to 0xFFE50914
    )

    const val DEFAULT_ACCENT_ARGB: Long = 0xFF0A84FF

    fun resolveKnownAppColor(packageName: String?): Long? {
        if (packageName.isNullOrBlank()) return null
        return knownAppColors[packageName.lowercase()]
    }

    fun extractDominantColor(
        bitmap: Bitmap? = null,
        notificationColor: Int = 0,
        packageName: String? = null,
        preferBitmapOverBrand: Boolean = false
    ): Long {
        if (!preferBitmapOverBrand) {
            resolveKnownAppColor(packageName)?.let { return normalizeForOled(it) }
        }

        if (bitmap != null && !bitmap.isRecycled) {
            try {
                val palette = Palette.from(bitmap).maximumColorCount(8).generate()
                val swatch = palette.vibrantSwatch
                    ?: palette.lightVibrantSwatch
                    ?: palette.dominantSwatch
                    ?: palette.mutedSwatch
                if (swatch != null) {
                    return normalizeForOled(swatch.rgb.toLong() or 0xFF000000L)
                }
            } catch (_: Throwable) {
                // Fallback safely if Palette cannot process bitmap format
            }
        }

        if (notificationColor != 0) {
            val rgb = notificationColor.toLong() and 0x00FFFFFFL
            if (rgb != 0L) {
                return normalizeForOled(rgb or 0xFF000000L)
            }
        }

        resolveKnownAppColor(packageName)?.let { return normalizeForOled(it) }
        return DEFAULT_ACCENT_ARGB
    }

    /**
     * Ensures extracted accent colors have enough luminance and saturation to look vivid
     * as ambient glow and border strokes against pure OLED black.
     */
    fun normalizeForOled(argb: Long): Long {
        val r = ((argb shr 16) and 0xFF).toFloat() / 255f
        val g = ((argb shr 8) and 0xFF).toFloat() / 255f
        val b = (argb and 0xFF).toFloat() / 255f

        val maxC = max(r, max(g, b))
        val minC = min(r, min(g, b))
        val delta = maxC - minC

        var h = 0f
        if (delta > 0.0001f) {
            h = when (maxC) {
                r -> ((g - b) / delta) % 6f
                g -> ((b - r) / delta) + 2f
                else -> ((r - g) / delta) + 4f
            }
            h *= 60f
            if (h < 0f) h += 360f
        }

        var s = if (maxC > 0.0001f) delta / maxC else 0f
        var v = maxC

        // Keep white/grey readable, boost dark colors so glow is always visible
        if (s < 0.08f) {
            v = v.coerceIn(0.68f, 0.96f)
        } else {
            s = s.coerceIn(0.55f, 0.96f)
            v = v.coerceIn(0.72f, 1.0f)
        }

        val c = v * s
        val x = c * (1f - kotlin.math.abs(((h / 60f) % 2f) - 1f))
        val m = v - c

        val (rr, gg, bb) = when {
            h < 60f -> Triple(c, x, 0f)
            h < 120f -> Triple(x, c, 0f)
            h < 180f -> Triple(0f, c, x)
            h < 240f -> Triple(0f, x, c)
            h < 300f -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }

        val rInt = ((rr + m) * 255f).toInt().coerceIn(0, 255)
        val gInt = ((gg + m) * 255f).toInt().coerceIn(0, 255)
        val bInt = ((bb + m) * 255f).toInt().coerceIn(0, 255)

        return (0xFFL shl 24) or (rInt.toLong() shl 16) or (gInt.toLong() shl 8) or bInt.toLong()
    }
}
