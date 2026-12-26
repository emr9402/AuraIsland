package com.auraisland.media

import com.auraisland.core.model.LiveActivity

data class RawMediaSnapshot(
    val packageName: String,
    val title: String?,
    val artist: String?,
    val albumArtKey: String?,
    val isPlaying: Boolean,
    val durationMs: Long,
    val positionMs: Long,
    val positionUpdatedAtElapsedMs: Long,
    val dominantColorArgb: Long
)

object MediaSessionMapper {

    fun toMediaActivity(snapshot: RawMediaSnapshot): LiveActivity.MediaActivity? {
        val cleanTitle = snapshot.title?.trim().orEmpty()
        val cleanArtist = snapshot.artist?.trim().orEmpty()
        if (cleanTitle.isEmpty() && cleanArtist.isEmpty() && !snapshot.isPlaying) {
            return null
        }
        return LiveActivity.MediaActivity(
            id = "media",
            packageName = snapshot.packageName,
            title = cleanTitle.ifEmpty { "Bilinmeyen Parça" },
            artist = cleanArtist.ifEmpty { prettyAppLabel(snapshot.packageName) },
            albumArtKey = snapshot.albumArtKey,
            isPlaying = snapshot.isPlaying,
            durationMs = snapshot.durationMs.coerceAtLeast(0L),
            positionMs = snapshot.positionMs.coerceAtLeast(0L),
            positionUpdatedAtElapsedMs = snapshot.positionUpdatedAtElapsedMs,
            dominantColorArgb = snapshot.dominantColorArgb
        )
    }

    fun selectPreferredPlaybackStatePriority(state: Int): Int {
        return when (state) {
            3 /* STATE_PLAYING */ -> 3
            6 /* STATE_BUFFERING */ -> 2
            2 /* STATE_PAUSED */ -> 1
            else -> 0
        }
    }

    fun prettyAppLabel(packageName: String): String {
        return when (packageName.lowercase()) {
            "com.spotify.music" -> "Spotify"
            "com.google.android.apps.youtube.music" -> "YouTube Music"
            "com.apple.android.music" -> "Apple Music"
            "com.google.android.youtube" -> "YouTube"
            "com.soundcloud.android" -> "SoundCloud"
            "com.deezer.android.app" -> "Deezer"
            "com.huawei.music" -> "Huawei Music"
            "com.sec.android.app.music" -> "Samsung Music"
            else -> packageName.substringAfterLast('.').replaceFirstChar { it.uppercase() }
        }
    }
}
