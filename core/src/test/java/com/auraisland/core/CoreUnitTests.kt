package com.auraisland.core

import com.auraisland.core.bluetooth.BluetoothAccessoryCatalog
import com.auraisland.core.color.ColorExtractor
import com.auraisland.core.model.AuraSettings
import com.auraisland.core.model.BluetoothDeviceCategory
import com.auraisland.core.model.HeadphoneBrand
import com.auraisland.core.model.IslandMode
import com.auraisland.core.model.IslandThemeStyle
import com.auraisland.core.model.LiveActivity
import com.auraisland.core.model.PillThemeStyle
import com.auraisland.core.model.RingerState
import com.auraisland.core.oem.OemHelper
import com.auraisland.core.oem.OemType
import com.auraisland.core.state.IslandStateEngine
import com.auraisland.core.update.UpdateChecker
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
        assertEquals("charging", engine.uiState.value.primaryActivity?.id)
        assertEquals("media", engine.uiState.value.secondaryActivity?.id)

        engine.swapPrimaryAndSecondary()
        assertEquals("media", engine.uiState.value.primaryActivity?.id)
        assertEquals("charging", engine.uiState.value.secondaryActivity?.id)

        engine.expand()
        assertEquals(IslandMode.EXPANDED, engine.uiState.value.mode)
        engine.collapse()
        assertEquals(IslandMode.MINIMAL, engine.uiState.value.mode)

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
    fun islandStateEngine_autoCollapseResetsOnTouchAndRespectsSuppressions() = runTest {
        val engine = IslandStateEngine(this, autoCollapseSecondsProvider = { 4 })
        engine.postActivity(
            LiveActivity.MediaActivity(
                packageName = "com.spotify.music",
                title = "Song",
                artist = "Artist",
                isPlaying = true,
                durationMs = 100_000L,
                positionMs = 0L,
                positionUpdatedAtElapsedMs = 0L
            )
        )
        engine.expand()
        assertEquals(IslandMode.EXPANDED, engine.uiState.value.mode)

        advanceTimeBy(3_000L)
        engine.resetAutoCollapseTimer()
        advanceTimeBy(2_000L)
        assertEquals(IslandMode.EXPANDED, engine.uiState.value.mode)

        advanceTimeBy(2_500L)
        assertEquals(IslandMode.COMPACT, engine.uiState.value.mode)

        engine.setShadeSuppressed(true)
        assertEquals(IslandMode.IDLE, engine.uiState.value.mode)
        engine.setShadeSuppressed(false)
        assertEquals(IslandMode.COMPACT, engine.uiState.value.mode)

        engine.setSystemChipSuppressed(true)
        assertEquals(IslandMode.IDLE, engine.uiState.value.mode)
        engine.setSystemChipSuppressed(false)
        assertEquals(IslandMode.COMPACT, engine.uiState.value.mode)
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
    fun settingsSerialization_roundTripPreservesV2Values() {
        val json = Json { encodeDefaults = true; ignoreUnknownKeys = true }
        val original = AuraSettings(
            themeStyle = IslandThemeStyle.FROSTED_GLASS,
            pillTheme = PillThemeStyle.AURORA,
            glassOpacity = 0.65f,
            borderWidthDp = 2.0f,
            offsetXDp = -3.5f,
            offsetYDp = 11f,
            quickDockApps = listOf("com.whatsapp", "com.spotify.music"),
            excludedNotificationPackages = setOf("com.example.noisy")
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

    @Test
    fun bluetoothCatalog_classifiesAllMajorHeadphoneBrandsAndCars() {
        val anker = BluetoothAccessoryCatalog.classify("Soundcore Space Q45")
        assertEquals(HeadphoneBrand.ANKER_SOUNDCORE, anker.brand)
        assertEquals(BluetoothDeviceCategory.OVER_EAR_HEADPHONES, anker.category)

        val ugreen = BluetoothAccessoryCatalog.classify("UGREEN HiTune Max5")
        assertEquals(HeadphoneBrand.UGREEN, ugreen.brand)

        val huawei = BluetoothAccessoryCatalog.classify("HUAWEI FreeBuds Pro 3")
        assertEquals(HeadphoneBrand.HUAWEI_FREEBUDS, huawei.brand)
        assertEquals(BluetoothDeviceCategory.TWS_EARBUDS, huawei.category)

        val samsung = BluetoothAccessoryCatalog.classify("Galaxy Buds3 Pro")
        assertEquals(HeadphoneBrand.SAMSUNG_BUDS, samsung.brand)

        val airpodsMax = BluetoothAccessoryCatalog.classify("AirPods Max")
        assertEquals(HeadphoneBrand.APPLE_AIRPODS, airpodsMax.brand)
        assertEquals(BluetoothDeviceCategory.OVER_EAR_HEADPHONES, airpodsMax.category)

        val sony = BluetoothAccessoryCatalog.classify("WH-1000XM5")
        assertEquals(HeadphoneBrand.SONY, sony.brand)
        assertEquals(BluetoothDeviceCategory.OVER_EAR_HEADPHONES, sony.category)

        assertEquals(HeadphoneBrand.JBL, BluetoothAccessoryCatalog.classify("JBL Tune 770NC").brand)
        assertEquals(HeadphoneBrand.XIAOMI_REDMI, BluetoothAccessoryCatalog.classify("Redmi Buds 5 Pro").brand)
        assertEquals(HeadphoneBrand.QCY, BluetoothAccessoryCatalog.classify("QCY MeloBuds Pro").brand)
        assertEquals(HeadphoneBrand.BASEUS, BluetoothAccessoryCatalog.classify("Baseus Bowie M2s").brand)
        assertEquals(HeadphoneBrand.NOTHING_EAR, BluetoothAccessoryCatalog.classify("Nothing Ear (a)").brand)
        assertEquals(HeadphoneBrand.MARSHALL, BluetoothAccessoryCatalog.classify("Marshall Major V").brand)

        val car = BluetoothAccessoryCatalog.classify("BMW 320i MBUX", BluetoothAccessoryCatalog.DEVICE_CLASS_AUDIO_VIDEO_CAR_AUDIO)
        assertEquals(BluetoothDeviceCategory.CAR_AUDIO, car.category)
    }

    @Test
    fun updateChecker_comparesSemanticVersionsAccurately() {
        assertTrue(UpdateChecker.isNewerVersion("v2.0.0", "1.0.1"))
        assertTrue(UpdateChecker.isNewerVersion("v2.1.0", "2.0.0"))
        assertTrue(UpdateChecker.isNewerVersion("2.0.1", "2.0.0"))
        assertFalse(UpdateChecker.isNewerVersion("v2.0.0", "2.0.0"))
        assertFalse(UpdateChecker.isNewerVersion("v1.9.9", "2.0.0"))
    }

    @Test
    fun islandLayoutMath_huaweiP40LeftEdgeExpandsStrictlyRightWithoutClipping() {
        val p40Settings = AuraSettings(
            detectedAnchor = com.auraisland.core.model.AnchorMode.LEFT_EDGE,
            cutoutEdgeMarginDp = 12f,
            cutoutWidthDp = 64f,
            compactWidthDp = 112f,
            wideExpandedCard = true
        )
        val media = LiveActivity.MediaActivity(
            packageName = "com.spotify.music",
            title = "Midnight City",
            artist = "M83",
            isPlaying = true,
            durationMs = 250_000L,
            positionMs = 105_000L,
            positionUpdatedAtElapsedMs = 0L
        )
        val timer = LiveActivity.TimerActivity(
            label = "Kahve",
            endAtElapsedMs = 60_000L,
            totalDurationMs = 60_000L,
            remainingMsWhenPaused = 60_000L,
            isRunning = true
        )
        listOf(360f, 412f, 440f).forEach { screenW ->
            val idle = com.auraisland.core.layout.IslandLayoutMath.computeHorizontalBoundsDp(IslandMode.IDLE, null, p40Settings, screenW)
            val compact = com.auraisland.core.layout.IslandLayoutMath.computeHorizontalBoundsDp(IslandMode.COMPACT, media, p40Settings, screenW)
            val minimal = com.auraisland.core.layout.IslandLayoutMath.computeHorizontalBoundsDp(IslandMode.MINIMAL, timer, p40Settings, screenW)
            val expanded = com.auraisland.core.layout.IslandLayoutMath.computeHorizontalBoundsDp(IslandMode.EXPANDED, media, p40Settings, screenW)

            listOf(idle, compact, minimal, expanded).forEach { b ->
                assertTrue("Left out of bounds ($b) on width $screenW", b.leftDp >= 4f)
                assertTrue("Right out of bounds ($b) on width $screenW", b.rightDp <= screenW - 4f)
            }
            assertEquals("P40 left edge must stay locked between IDLE and COMPACT", idle.leftDp, compact.leftDp, 0.01f)
            assertTrue("P40 must expand strictly rightward", compact.rightDp > idle.rightDp)
        }
    }

    @Test
    fun islandLayoutMath_centerDevicesA17A36S25UltraStayWithinBounds() {
        val media = LiveActivity.MediaActivity(
            packageName = "com.spotify.music",
            title = "Midnight City",
            artist = "M83",
            isPlaying = true,
            durationMs = 250_000L,
            positionMs = 105_000L,
            positionUpdatedAtElapsedMs = 0L
        )
        val faceId = LiveActivity.FaceIdActivity(status = com.auraisland.core.model.FaceIdStatus.UNLOCKED)

        // Galaxy A17 5G (360dp), A36 5G (384dp), S25 Ultra (412dp, 440dp)
        listOf(360f, 384f, 412f, 440f).forEach { screenW ->
            listOf(true, false).forEach { wide ->
                val settings = AuraSettings(
                    detectedAnchor = com.auraisland.core.model.AnchorMode.CENTER,
                    compactWidthDp = 120f,
                    wideExpandedCard = wide
                )
                listOf(IslandMode.IDLE, IslandMode.COMPACT, IslandMode.MINIMAL, IslandMode.EXPANDED).forEach { mode ->
                    val b = com.auraisland.core.layout.IslandLayoutMath.computeHorizontalBoundsDp(mode, media, settings, screenW)
                    assertTrue("Center left out of bounds ($b) on $screenW wide=$wide mode=$mode", b.leftDp >= 4f)
                    assertTrue("Center right out of bounds ($b) on $screenW wide=$wide mode=$mode", b.rightDp <= screenW - 4f)
                }
                val faceBounds = com.auraisland.core.layout.IslandLayoutMath.computeHorizontalBoundsDp(IslandMode.EXPANDED, faceId, settings, screenW)
                assertEquals(150f, faceBounds.widthDp, 0.01f)
                assertEquals(screenW / 2f, (faceBounds.leftDp + faceBounds.rightDp) / 2f, 0.5f)
            }
        }
    }

    @Test
    fun islandStateEngine_multiActivityBundleAndClearAll() = runTest {
        val engine = IslandStateEngine(this)
        val media = LiveActivity.MediaActivity(
            packageName = "com.spotify.music",
            title = "Midnight City",
            artist = "M83",
            isPlaying = true,
            durationMs = 250_000L,
            positionMs = 105_000L,
            positionUpdatedAtElapsedMs = 0L
        )
        val timer = LiveActivity.TimerActivity(
            label = "Kahve",
            endAtElapsedMs = 60_000L,
            totalDurationMs = 60_000L,
            remainingMsWhenPaused = 60_000L,
            isRunning = true
        )
        val charging = LiveActivity.ChargingActivity(level = 76, isCharging = true, isFastCharging = true)

        engine.postMultiActivityBundle(listOf(media, timer, charging), autoDismissAfterMs = 10_000L)
        assertEquals(IslandMode.MINIMAL, engine.uiState.value.mode)
        assertNotNull(engine.uiState.value.primaryActivity)
        assertNotNull(engine.uiState.value.secondaryActivity)

        engine.clearAllActivities()
        assertEquals(IslandMode.IDLE, engine.uiState.value.mode)
        assertNull(engine.uiState.value.primaryActivity)
        assertNull(engine.uiState.value.secondaryActivity)
    }

    @Test
    fun updateChecker_parseJsonAndOfflineErrorSafety() = runTest {
        val newerJson = """
            {
              "tag_name": "v2.5.0",
              "body": "Performans iyileştirmeleri",
              "html_url": "https://github.com/emr9402/AuraIsland/releases/tag/v2.5.0",
              "assets": [
                {
                  "name": "AuraIsland-v2.5.0.apk",
                  "browser_download_url": "https://github.com/emr9402/AuraIsland/releases/download/v2.5.0/AuraIsland-v2.5.0.apk"
                }
              ]
            }
        """.trimIndent()
        val parsed = UpdateChecker.parseReleaseJson(newerJson, currentVersion = "2.1.0")
        assertNotNull(parsed)
        assertEquals("2.5.0", parsed?.versionName)
        assertTrue(parsed?.apkDownloadUrl?.endsWith(".apk") == true)

        val older = UpdateChecker.parseReleaseJson(newerJson, currentVersion = "3.0.0")
        assertNull(older)

        val same = UpdateChecker.parseReleaseJson(newerJson, currentVersion = "2.5.0")
        assertNull(same)

        val malformed = UpdateChecker.parseReleaseJson("{invalid json", currentVersion = "2.1.0")
        assertNull(malformed)

        val offlineResult = UpdateChecker.checkLatestRelease(
            currentVersion = "2.1.0",
            endpointUrl = "http://127.0.0.1:1/unreachable",
            timeoutMs = 400
        )
        assertNull(offlineResult)
    }
}
