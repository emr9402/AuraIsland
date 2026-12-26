package com.auraisland.core

import com.auraisland.core.color.ColorExtractor
import com.auraisland.core.model.AuraSettings
import com.auraisland.core.model.IslandMode
import com.auraisland.core.model.IslandThemeStyle
import com.auraisland.core.model.LiveActivity
import com.auraisland.core.model.RingerState
import com.auraisland.core.oem.OemHelper
import com.auraisland.core.oem.OemType
import com.auraisland.core.state.IslandStateEngine
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CoreUnitTests {

    @Test
    fun islandStateEngine_transitionsIdleCompactMinimalExpanded() = runTest {
        val engine = IslandStateEngine(TestScope(testScheduler))
        assertEquals(IslandMode.IDLE, engine.uiState.value.mode)

        val media = LiveActivity.MediaActivity(
            packageName = "com.spotify.music",
            title = "Midnight City",
            artist = "M83",
            isPlaying = true,
            durationMs = 240_000L,
            positionMs = 10_000L,
            positionUpdatedAtElapsedMs = 1_000L
        )
        engine.postActivity(media)
        assertEquals(IslandMode.COMPACT, engine.uiState.value.mode)
        assertEquals("media", engine.uiState.value.primaryActivity?.id)
        assertNull(engine.uiState.value.secondaryActivity)

        val charging = LiveActivity.ChargingActivity(
            level = 78,
            isCharging = true,
            isFastCharging = true,
            estimatedWatts = 45
        )
        engine.postActivity(charging)
        assertEquals(IslandMode.MINIMAL, engine.uiState.value.mode)
        // Charging has higher priority than media
        assertEquals("charging", engine.uiState.value.primaryActivity?.id)
        assertEquals("media", engine.uiState.value.secondaryActivity?.id)

        // Swap dual bubble activities
        engine.swapPrimaryAndSecondary()
        assertEquals("media", engine.uiState.value.primaryActivity?.id)
        assertEquals("charging", engine.uiState.value.secondaryActivity?.id)

        // Expand and collapse
        engine.expand()
        assertEquals(IslandMode.EXPANDED, engine.uiState.value.mode)
        engine.collapse()
        assertEquals(IslandMode.MINIMAL, engine.uiState.value.mode)

        // Screen off stops animation and sets IDLE
        engine.setScreenOn(false)
        assertEquals(IslandMode.IDLE, engine.uiState.value.mode)
        assertEquals(false, engine.uiState.value.shouldAnimate)
    }

    @Test
    fun islandStateEngine_transientActivityAutoDismisses() = runTest {
        val engine = IslandStateEngine(this)
        engine.postActivity(
            LiveActivity.RingerModeActivity(mode = RingerState.SILENT),
            autoDismissAfterMs = 2_000L
        )
        assertEquals(IslandMode.COMPACT, engine.uiState.value.mode)

        advanceTimeBy(2_100L)
        assertEquals(IslandMode.IDLE, engine.uiState.value.mode)
        assertNull(engine.uiState.value.primaryActivity)
    }

    @Test
    fun islandStateEngine_fullscreenSuppressesOverlay() = runTest {
        val engine = IslandStateEngine(TestScope(testScheduler))
        engine.postActivity(
            LiveActivity.MediaActivity(
                packageName = "com.google.android.apps.youtube.music",
                title = "Track",
                artist = "Artist",
                isPlaying = true,
                durationMs = 100_000L,
                positionMs = 0L,
                positionUpdatedAtElapsedMs = 0L
            )
        )
        engine.setFullscreenSuppressed(true)
        assertEquals(IslandMode.IDLE, engine.uiState.value.mode)
        assertEquals(false, engine.uiState.value.shouldAnimate)

        engine.setFullscreenSuppressed(false)
        assertEquals(IslandMode.COMPACT, engine.uiState.value.mode)
    }

    @Test
    fun colorExtractor_resolvesKnownBrandsAndNormalizesDarkColor() {
        assertEquals(0xFF25D366, ColorExtractor.resolveKnownAppColor("com.whatsapp"))
        assertEquals(0xFFE1306C, ColorExtractor.resolveKnownAppColor("com.instagram.android"))
        assertEquals(0xFFFF0000, ColorExtractor.resolveKnownAppColor("com.google.android.youtube"))
        assertEquals(0xFF1DB954, ColorExtractor.resolveKnownAppColor("com.spotify.music"))

        val normalized = ColorExtractor.normalizeForOled(0xFF050505)
        val r = (normalized shr 16) and 0xFF
        val g = (normalized shr 8) and 0xFF
        val b = normalized and 0xFF
        assertTrue("Normalized dark color must be visible on OLED", r >= 150 && g >= 150 && b >= 150)
    }

    @Test
    fun settingsSerialization_roundTripPreservesValues() {
        val json = Json { encodeDefaults = true; ignoreUnknownKeys = true }
        val original = AuraSettings(
            themeStyle = IslandThemeStyle.FROSTED_GLASS,
            glassOpacity = 0.65f,
            borderWidthDp = 2.0f,
            offsetXDp = -3.5f,
            offsetYDp = 11f,
            quickDockApps = listOf("com.whatsapp", "com.spotify.music")
        )
        val encoded = json.encodeToString(original)
        val decoded = json.decodeFromString<AuraSettings>(encoded)
        assertEquals(original, decoded)
        assertNotNull(decoded.gestures)
    }

    @Test
    fun oemHelper_detectsMajorBrands() {
        assertEquals(OemType.SAMSUNG, OemHelper.detectOem("samsung", "samsung"))
        assertEquals(OemType.HUAWEI, OemHelper.detectOem("HUAWEI", "HUAWEI"))
        assertEquals(OemType.HONOR, OemHelper.detectOem("HONOR", "HONOR"))
        assertEquals(OemType.XIAOMI, OemHelper.detectOem("Xiaomi", "Redmi"))
        assertEquals(OemType.PIXEL, OemHelper.detectOem("Google", "google"))
    }
}
