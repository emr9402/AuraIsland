package com.auraisland.media

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MediaSessionMapperTest {

    @Test
    fun toMediaActivity_mapsValidTrack() {
        val activity = MediaSessionMapper.toMediaActivity(
            RawMediaSnapshot(
                packageName = "com.spotify.music",
                title = "Starboy",
                artist = "The Weeknd",
                albumArtKey = "art_1",
                isPlaying = true,
                durationMs = 230_000L,
                positionMs = 45_000L,
                positionUpdatedAtElapsedMs = 5_000L,
                dominantColorArgb = 0xFF1DB954
            )
        )
        assertNotNull(activity)
        assertEquals("Starboy", activity?.title)
        assertEquals("The Weeknd", activity?.artist)
        assertEquals(0xFF1DB954, activity?.dominantColorArgb)
    }

    @Test
    fun toMediaActivity_ignoresEmptyPausedSession() {
        val activity = MediaSessionMapper.toMediaActivity(
            RawMediaSnapshot(
                packageName = "com.spotify.music",
                title = "",
                artist = null,
                albumArtKey = null,
                isPlaying = false,
                durationMs = 0L,
                positionMs = 0L,
                positionUpdatedAtElapsedMs = 0L,
                dominantColorArgb = 0xFF1DB954
            )
        )
        assertNull(activity)
    }

    @Test
    fun playbackPriority_prefersPlayingOverBufferingAndPaused() {
        val playing = MediaSessionMapper.selectPreferredPlaybackStatePriority(3)
        val buffering = MediaSessionMapper.selectPreferredPlaybackStatePriority(6)
        val paused = MediaSessionMapper.selectPreferredPlaybackStatePriority(2)
        val stopped = MediaSessionMapper.selectPreferredPlaybackStatePriority(1)
        assertTrue(playing > buffering && buffering > paused && paused > stopped)
    }
}
