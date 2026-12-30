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
                assertEquals(146f, faceBounds.widthDp, 0.01f)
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

    @Test
    fun islandLayoutMath_belowCutoutAndDeadZoneAvoidanceForGalaxyA17() {
        val a17Below = AuraSettings(
            detectedAnchor = com.auraisland.core.model.AnchorMode.CENTER,
            cutoutPlacementMode = com.auraisland.core.model.CutoutPlacementMode.BELOW_CUTOUT,
            cutoutWidthDp = 38f,
            cutoutTopDp = 0f,
            cutoutBottomDp = 50f,
            offsetYDp = 0f,
            compactWidthDp = 96f,
            maxCompactWidthDp = 144f
        )
        val belowTop = com.auraisland.core.layout.IslandLayoutMath.computeEffectiveTopOffsetDp(a17Below)
        assertEquals(54f, belowTop, 0.01f)
        val belowBounds = com.auraisland.core.layout.IslandLayoutMath.computeHorizontalBoundsDp(IslandMode.COMPACT, null, a17Below, 360f)
        val belowSafe = com.auraisland.core.layout.IslandLayoutMath.computeCutoutSafeZones(
            belowBounds.leftDp, belowBounds.rightDp, belowTop, belowTop + 36f, a17Below, 360f
        )
        assertFalse("BELOW_CUTOUT must not intersect 50dp U-notch", belowSafe.intersectsCutout)

        // When user switches to OVER_CUTOUT, camera region becomes a strict dead zone
        val a17Over = a17Below.copy(cutoutPlacementMode = com.auraisland.core.model.CutoutPlacementMode.OVER_CUTOUT)
        val overTop = com.auraisland.core.layout.IslandLayoutMath.computeEffectiveTopOffsetDp(a17Over)
        assertEquals(4f, overTop, 0.01f)
        listOf(-20f, 0f, 20f).forEach { offsetX ->
            val shifted = a17Over.copy(offsetXDp = offsetX)
            val b = com.auraisland.core.layout.IslandLayoutMath.computeHorizontalBoundsDp(IslandMode.COMPACT, null, shifted, 360f)
            val z = com.auraisland.core.layout.IslandLayoutMath.computeCutoutSafeZones(
                b.leftDp, b.rightDp, overTop, overTop + 36f, shifted, 360f
            )
            assertTrue("OVER_CUTOUT must detect 50dp U-notch overlap for offsetX=$offsetX", z.intersectsCutout)
            assertTrue("Dead zone must cover full camera + padding (>= 38dp)", z.deadZoneGapDp >= 38f)
            assertEquals(
                "Safe regions + dead zone must equal island width",
                b.widthDp,
                z.leftSafeWidthDp + z.deadZoneGapDp + z.rightSafeWidthDp,
                0.5f
            )
        }
    }

    @Test
    fun islandLayoutMath_compactWidthRespects68To150DpRange() {
        val narrow = AuraSettings(compactWidthDp = 50f, maxCompactWidthDp = 68f)
        assertEquals(68f, com.auraisland.core.layout.IslandLayoutMath.computeTargetWidthDp(IslandMode.IDLE, null, narrow, 360f), 0.01f)
        assertEquals(68f, com.auraisland.core.layout.IslandLayoutMath.computeTargetWidthDp(IslandMode.COMPACT, null, narrow, 360f), 0.01f)

        val wide = AuraSettings(compactWidthDp = 120f, maxCompactWidthDp = 240f)
        assertEquals(150f, com.auraisland.core.layout.IslandLayoutMath.computeTargetWidthDp(IslandMode.COMPACT, null, wide, 360f), 0.01f)
    }

    @Test
    fun dropletPhysics_transitionsAcrossAll3StagesAndReverseCollapse() {
        val attached = com.auraisland.core.animation.DropletPhysics.computeFrame(0f, true, 348f, 196f, 34f, 46f)
        assertEquals(com.auraisland.core.animation.DropletPhase.ATTACHED, attached.phase)
        assertEquals(0f, attached.contentAlpha, 0.01f)

        val detach = com.auraisland.core.animation.DropletPhysics.computeFrame(0.15f, true, 348f, 196f, 34f, 46f)
        assertEquals(com.auraisland.core.animation.DropletPhase.DETACHING_DROPLET, detach.phase)
        assertTrue("Neck bridge must be visible while detaching", detach.neckAlpha > 0f)
        assertEquals(0f, detach.contentAlpha, 0.01f)

        val falling = com.auraisland.core.animation.DropletPhysics.computeFrame(0.52f, true, 348f, 196f, 34f, 46f)
        assertEquals(com.auraisland.core.animation.DropletPhase.FALLING_GROWING, falling.phase)
        assertTrue("Droplet must fall downward while growing", falling.translationYDp > detach.translationYDp)
        assertTrue("Droplet must grow wider while falling", falling.widthDp > detach.widthDp)
        assertEquals(0f, falling.neckAlpha, 0.01f)

        val expanded = com.auraisland.core.animation.DropletPhysics.computeFrame(1.0f, true, 348f, 196f, 34f, 46f)
        assertEquals(com.auraisland.core.animation.DropletPhase.EXPANDED_CARD, expanded.phase)
        assertEquals(348f, expanded.widthDp, 0.01f)
        assertEquals(196f, expanded.heightDp, 0.01f)
        assertEquals(1f, expanded.contentAlpha, 0.01f)

        val collapsing = com.auraisland.core.animation.DropletPhysics.computeFrame(0.5f, false, 348f, 196f, 34f, 46f)
        assertEquals(com.auraisland.core.animation.DropletPhase.COLLAPSING_DROPLET, collapsing.phase)
    }

    @Test
    fun batteryAdvisor_evaluatesDrainAndAppliesOledEcoPreset() {
        val heavy = AuraSettings(
            pillTheme = PillThemeStyle.FLUID_GLASS,
            blurEnabled = true,
            borderGlowMode = com.auraisland.core.model.BorderGlowMode.ALWAYS,
            idleDisplayMode = com.auraisland.core.model.IdleDisplayMode.PILL,
            cardTheme = com.auraisland.core.model.CardThemeStyle.CRYSTAL_GLASS
        )
        val heavyEval = com.auraisland.core.battery.BatteryAdvisor.evaluate(heavy)
        assertEquals(com.auraisland.core.battery.BatteryRating.HIGH_DRAIN, heavyEval.rating)

        val eco = com.auraisland.core.battery.BatteryAdvisor.applyOledEcoPreset(heavy)
        val ecoEval = com.auraisland.core.battery.BatteryAdvisor.evaluate(eco)
        assertEquals(com.auraisland.core.battery.BatteryRating.EXCELLENT, ecoEval.rating)
        assertTrue(ecoEval.score >= 85)
        assertEquals(PillThemeStyle.BLACK, eco.pillTheme)
        assertFalse(eco.blurEnabled)
        assertEquals(com.auraisland.core.model.IdleDisplayMode.HIDDEN, eco.idleDisplayMode)
    }

    @Test
    fun v30_expansionLayoutsAndLegacyStandardFallback() {
        val layouts = com.auraisland.core.model.ExpansionLayoutStyle.entries
        assertEquals(4, layouts.size)
        assertTrue(layouts.contains(com.auraisland.core.model.ExpansionLayoutStyle.DROPLET))
        assertTrue(layouts.contains(com.auraisland.core.model.ExpansionLayoutStyle.SATELLITE))
        assertTrue(layouts.contains(com.auraisland.core.model.ExpansionLayoutStyle.SPLIT))
        assertTrue(layouts.contains(com.auraisland.core.model.ExpansionLayoutStyle.CLASSIC))

        val json = Json { ignoreUnknownKeys = true; coerceInputValues = true; encodeDefaults = true }
        val legacyJson = """{"expansionLayoutStyle":"STANDARD"}"""
        val decoded = json.decodeFromString<AuraSettings>(legacyJson)
        assertEquals(com.auraisland.core.model.ExpansionLayoutStyle.DROPLET, decoded.expansionLayoutStyle)
    }

    @Test
    fun v30_dropletPhysicsOrbRimAlphaProgression() {
        val detach = com.auraisland.core.animation.DropletPhysics.computeFrame(0.16f, true, 348f, 198f, 34f, 46f)
        val mid = com.auraisland.core.animation.DropletPhysics.computeFrame(0.52f, true, 348f, 198f, 34f, 46f)
        val settled = com.auraisland.core.animation.DropletPhysics.computeFrame(1.0f, true, 348f, 198f, 34f, 46f)

        assertTrue("Detaching droplet orb must have strong bright rim", detach.orbRimAlpha > 0.7f)
        assertTrue("Falling droplet rim must fade smoothly while growing", mid.orbRimAlpha < detach.orbRimAlpha && mid.orbRimAlpha > settled.orbRimAlpha)
        assertEquals(0f, settled.orbRimAlpha, 0.01f)
    }

    @Test
    fun v30_stateEngineCyclesMultiCardsAndManagesRecordingAndNavigation() = runTest {
        val engine = IslandStateEngine(this)
        val call = LiveActivity.CallActivity(
            id = "call_1",
            key = "call_1",
            callerName = "Ali",
            subtitle = "Arama",
            isIncoming = true,
            startedAtElapsedMs = 0L
        )
        val recording = LiveActivity.RecordingActivity(
            label = "Ekran kaydı",
            startedAtElapsedMs = 1_000L,
            isRecording = true,
            isPaused = false
        )
        val nav = LiveActivity.NavigationActivity(
            roadName = "Atatürk Caddesi",
            distanceText = "350 m",
            etaText = "12 dk"
        )
        engine.postMultiActivityBundle(listOf(call, recording, nav))
        engine.expand()
        assertEquals(3, engine.uiState.value.activeActivities.size)
        val firstId = engine.uiState.value.primaryActivity?.id
        assertEquals("call_1", firstId)

        engine.cycleActivity(1)
        assertEquals("recording", engine.uiState.value.primaryActivity?.id)

        engine.cycleActivity(1)
        assertEquals("navigation", engine.uiState.value.primaryActivity?.id)

        engine.cycleActivity(1)
        assertEquals("call_1", engine.uiState.value.primaryActivity?.id)

        engine.cycleActivity(-1)
        assertEquals("navigation", engine.uiState.value.primaryActivity?.id)

        // Pause & resume recording
        engine.toggleRecordingPause(elapsedNowMs = 11_000L)
        val pausedRec = engine.getActivity("recording") as LiveActivity.RecordingActivity
        assertTrue(pausedRec.isPaused)
        assertEquals(10_000L, pausedRec.accumulatedMs)

        engine.toggleRecordingPause(elapsedNowMs = 20_000L)
        val resumedRec = engine.getActivity("recording") as LiveActivity.RecordingActivity
        assertFalse(resumedRec.isPaused)
        assertEquals(20_000L, resumedRec.startedAtElapsedMs)

        // Exit navigation
        engine.exitNavigation()
        assertNull(engine.getActivity("navigation"))
        assertEquals(2, engine.uiState.value.activeActivities.size)

        // Stop recording
        engine.stopRecording()
        assertNull(engine.getActivity("recording"))
        assertEquals(1, engine.uiState.value.activeActivities.size)
    }

    @Test
    fun v30_flashlightStrengthMathAnd5LevelTorchState() = runTest {
        assertEquals(0, com.auraisland.core.hardware.FlashlightStrengthMath.levelToPercent(0))
        assertEquals(20, com.auraisland.core.hardware.FlashlightStrengthMath.levelToPercent(1))
        assertEquals(60, com.auraisland.core.hardware.FlashlightStrengthMath.levelToPercent(3))
        assertEquals(100, com.auraisland.core.hardware.FlashlightStrengthMath.levelToPercent(5))

        assertEquals(1, com.auraisland.core.hardware.FlashlightStrengthMath.levelToHardwareStrength(1, 5))
        assertEquals(3, com.auraisland.core.hardware.FlashlightStrengthMath.levelToHardwareStrength(3, 5))
        assertEquals(5, com.auraisland.core.hardware.FlashlightStrengthMath.levelToHardwareStrength(5, 5))
        assertEquals(6, com.auraisland.core.hardware.FlashlightStrengthMath.levelToHardwareStrength(3, 10))
        assertEquals(1, com.auraisland.core.hardware.FlashlightStrengthMath.levelToHardwareStrength(4, 1))

        val engine = IslandStateEngine(this)
        engine.setTorchState(on = true, level = 4, supportsVariableStrength = true)
        assertTrue(engine.uiState.value.isTorchOn)
        assertEquals(4, engine.uiState.value.torchLevel)
        val torchAct = engine.getActivity("flashlight") as LiveActivity.FlashlightActivity
        assertEquals(80, torchAct.brightnessPercent)

        engine.setTorchState(on = false, level = 0, supportsVariableStrength = true)
        assertFalse(engine.uiState.value.isTorchOn)
        assertNull(engine.getActivity("flashlight"))
    }

    @Test
    fun v30_activeModulesCountFaceIdStyleAndNoCutoutGeometry() {
        val defaults = AuraSettings()
        assertEquals(11, defaults.activeModulesCount())
        assertEquals(11, AuraSettings.TOTAL_MODULES_COUNT)
        assertEquals(com.auraisland.core.model.FaceIdDisplayStyle.LARGE_CARD, defaults.faceIdDisplayStyle)

        val reduced = defaults.copy(enableRecording = false, enableNavigation = false, faceIdDisplayStyle = com.auraisland.core.model.FaceIdDisplayStyle.PILL)
        assertEquals(9, reduced.activeModulesCount())
        assertEquals(com.auraisland.core.model.FaceIdDisplayStyle.PILL, reduced.faceIdDisplayStyle)

        // no_cutout must have zero dead zone
        val noCutout = defaults.copy(selectedPresetId = "no_cutout", cutoutPlacementMode = com.auraisland.core.model.CutoutPlacementMode.OVER_CUTOUT)
        val safe = com.auraisland.core.layout.IslandLayoutMath.computeCutoutSafeZones(100f, 220f, 0f, 36f, noCutout, 360f)
        assertFalse(safe.intersectsCutout)

        // computeCutoutRectDp valid for CENTER and LEFT_EDGE
        val centerRect = com.auraisland.core.layout.IslandLayoutMath.computeCutoutRectDp(defaults, 360f)
        assertTrue(centerRect.widthDp >= 12f && centerRect.heightDp >= 12f)
        assertEquals(180f, (centerRect.leftDp + centerRect.rightDp) / 2f, 0.5f)

        val leftSettings = defaults.copy(detectedAnchor = com.auraisland.core.model.AnchorMode.LEFT_EDGE, cutoutEdgeMarginDp = 10f, cutoutWidthDp = 56f)
        val leftRect = com.auraisland.core.layout.IslandLayoutMath.computeCutoutRectDp(leftSettings, 360f)
        assertEquals(10f, leftRect.leftDp, 0.1f)
        assertEquals(66f, leftRect.rightDp, 0.1f)
    }

    @Test
    fun v31_compactExpandedCardDimensionsAndScaleOptions() {
        val defaults = AuraSettings()
        assertFalse(defaults.wideExpandedCard)
        assertEquals(com.auraisland.core.model.ExpandedCardWidthPreset.NORMAL, defaults.expandedCardWidthPreset)
        assertEquals(296f, defaults.expandedCardWidthDp, 0.01f)
        assertEquals(com.auraisland.core.model.UiScaleOption.NORMAL, defaults.expandedCardScale)
        assertEquals(com.auraisland.core.model.UiScaleOption.NORMAL, defaults.cardFontScale)
        assertEquals(16f, com.auraisland.core.layout.IslandLayoutMath.OVERLAY_SAFETY_BUFFER_DP, 0.01f)

        val media = LiveActivity.MediaActivity(
            packageName = "com.spotify.music",
            title = "Test",
            artist = "Artist",
            isPlaying = true,
            durationMs = 180_000L,
            positionMs = 30_000L,
            positionUpdatedAtElapsedMs = 0L
        )
        val notif = LiveActivity.NotificationActivity(
            id = "n1",
            key = "n1",
            packageName = "com.whatsapp",
            appName = "WhatsApp",
            senderName = "Ali",
            groupName = null,
            messageText = "Selam",
            timestampMs = 0L
        )
        val charging = LiveActivity.ChargingActivity(level = 76, isCharging = true, isFastCharging = true)
        val call = LiveActivity.CallActivity(
            id = "c1",
            key = "c1",
            callerName = "Ali",
            subtitle = "Arama",
            isIncoming = true,
            startedAtElapsedMs = 0L
        )

        // Default compact widths & heights match iPhone proportions
        assertEquals(296f, com.auraisland.core.layout.IslandLayoutMath.computeTargetWidthDp(IslandMode.EXPANDED, media, defaults, 412f), 0.01f)
        assertTrue(com.auraisland.core.layout.IslandLayoutMath.computeExpandedHeightDp(media, defaults, false, false) <= 156f)
        assertTrue(com.auraisland.core.layout.IslandLayoutMath.computeExpandedHeightDp(notif, defaults, false, false) <= 126f)
        assertTrue(com.auraisland.core.layout.IslandLayoutMath.computeExpandedHeightDp(charging, defaults, false, false) <= 92f)
        assertTrue(com.auraisland.core.layout.IslandLayoutMath.computeExpandedHeightDp(call, defaults, false, false) <= 92f)

        // Width presets & slider clamping 240..360
        val narrow = defaults.copy(expandedCardWidthPreset = com.auraisland.core.model.ExpandedCardWidthPreset.NARROW, expandedCardWidthDp = 272f)
        assertEquals(272f, com.auraisland.core.layout.IslandLayoutMath.computeTargetWidthDp(IslandMode.EXPANDED, media, narrow, 412f), 0.01f)

        val full = defaults.copy(expandedCardWidthPreset = com.auraisland.core.model.ExpandedCardWidthPreset.FULL_WIDTH, wideExpandedCard = true)
        assertEquals(388f, com.auraisland.core.layout.IslandLayoutMath.computeTargetWidthDp(IslandMode.EXPANDED, media, full, 412f), 0.01f)

        val clampedLow = defaults.copy(expandedCardWidthDp = 180f)
        assertEquals(240f, com.auraisland.core.layout.IslandLayoutMath.computeTargetWidthDp(IslandMode.EXPANDED, media, clampedLow, 412f), 0.01f)
        val clampedHigh = defaults.copy(expandedCardWidthDp = 420f)
        assertEquals(360f, com.auraisland.core.layout.IslandLayoutMath.computeTargetWidthDp(IslandMode.EXPANDED, media, clampedHigh, 412f), 0.01f)

        // Scale options adjust expanded height cleanly
        val smallScale = defaults.copy(expandedCardScale = com.auraisland.core.model.UiScaleOption.SMALL)
        val largeScale = defaults.copy(expandedCardScale = com.auraisland.core.model.UiScaleOption.LARGE)
        val normalH = com.auraisland.core.layout.IslandLayoutMath.computeExpandedHeightDp(media, defaults, false, false)
        assertTrue(com.auraisland.core.layout.IslandLayoutMath.computeExpandedHeightDp(media, smallScale, false, false) < normalH)
        assertTrue(com.auraisland.core.layout.IslandLayoutMath.computeExpandedHeightDp(media, largeScale, false, false) > normalH)

        // JSON round-trip for new v3.1 fields
        val json = Json { ignoreUnknownKeys = true; coerceInputValues = true; encodeDefaults = true }
        val custom = defaults.copy(
            expandedCardWidthPreset = com.auraisland.core.model.ExpandedCardWidthPreset.NARROW,
            expandedCardWidthDp = 272f,
            expandedCardScale = com.auraisland.core.model.UiScaleOption.SMALL,
            cardFontScale = com.auraisland.core.model.UiScaleOption.LARGE
        )
        val encoded = json.encodeToString(AuraSettings.serializer(), custom)
        val decoded = json.decodeFromString<AuraSettings>(encoded)
        assertEquals(custom.expandedCardWidthPreset, decoded.expandedCardWidthPreset)
        assertEquals(custom.expandedCardWidthDp, decoded.expandedCardWidthDp, 0.01f)
        assertEquals(custom.expandedCardScale, decoded.expandedCardScale)
        assertEquals(custom.cardFontScale, decoded.cardFontScale)
    }

    @Test
    fun v32_gpuSpringDefaultsOledBatteryAndTouchableRegionMath() = runTest {
        val defaults = AuraSettings()
        assertEquals(com.auraisland.core.model.AnimationSpeed.BALANCED, defaults.animationSpeed)
        assertEquals(360f, defaults.animationSpeed.stiffness, 0.01f)
        assertEquals(0.78f, defaults.animationSpeed.baseDamping, 0.01f)
        assertEquals(PillThemeStyle.BLACK, defaults.pillTheme)
        assertEquals(com.auraisland.core.model.CardThemeStyle.PURE_BLACK, defaults.cardTheme)

        val defaultBattery = com.auraisland.core.battery.BatteryAdvisor.evaluate(defaults)
        assertTrue("Default v3.2 OLED settings should score >= 65 (GOOD), got ${defaultBattery.score}", defaultBattery.score >= 65)
        assertEquals(com.auraisland.core.battery.BatteryRating.GOOD, defaultBattery.rating)

        val media = LiveActivity.MediaActivity(
            packageName = "com.spotify.music",
            title = "Track",
            artist = "Artist",
            isPlaying = true,
            durationMs = 180_000L,
            positionMs = 10_000L,
            positionUpdatedAtElapsedMs = 0L
        )
        val charging = LiveActivity.ChargingActivity(level = 76, isCharging = true, isFastCharging = true)

        val anchors = listOf(
            com.auraisland.core.model.AnchorMode.CENTER,
            com.auraisland.core.model.AnchorMode.LEFT_EDGE,
            com.auraisland.core.model.AnchorMode.RIGHT_EDGE
        )
        val modes = listOf(IslandMode.IDLE, IslandMode.COMPACT, IslandMode.MINIMAL, IslandMode.EXPANDED)
        for (screenW in listOf(360f, 412f)) {
            for (anchor in anchors) {
                val s = defaults.copy(detectedAnchor = anchor)
                for (mode in modes) {
                    val primary = if (mode == IslandMode.IDLE) null else media
                    val rect = com.auraisland.core.layout.IslandLayoutMath.computeTouchableRectDp(
                        mode = mode,
                        primary = primary,
                        settings = s,
                        screenWidthDp = screenW,
                        hasMultiActivities = mode == IslandMode.MINIMAL
                    )
                    assertTrue("leftDp >= 0 for $anchor/$mode/$screenW", rect.leftDp >= 0f)
                    assertTrue("rightDp <= $screenW for $anchor/$mode/$screenW", rect.rightDp <= screenW)
                    assertTrue("rightDp > leftDp for $anchor/$mode/$screenW", rect.rightDp > rect.leftDp)
                    assertTrue("bottomDp > topDp for $anchor/$mode/$screenW", rect.bottomDp > rect.topDp)
                    if (mode != IslandMode.EXPANDED) {
                        assertTrue(
                            "Compact touch rect must stay narrower than screen for $anchor/$mode/$screenW",
                            (rect.rightDp - rect.leftDp) < screenW
                        )
                    }
                }
            }
        }

        // Compact & minimal modes share unified pill width (no secondary bubble button)
        val compactW = com.auraisland.core.layout.IslandLayoutMath.computeTargetWidthDp(IslandMode.COMPACT, media, defaults, 412f)
        val minimalW = com.auraisland.core.layout.IslandLayoutMath.computeTargetWidthDp(IslandMode.MINIMAL, media, defaults, 412f)
        assertEquals(compactW, minimalW, 0.01f)

        // Swipe cycling works in COMPACT and MINIMAL modes as well as EXPANDED
        val engine = IslandStateEngine(this)
        engine.postMultiActivityBundle(listOf(media, charging))
        assertEquals(2, engine.uiState.value.activeActivities.size)
        val firstId = engine.uiState.value.primaryActivity?.id
        engine.cycleActivity(1)
        val secondId = engine.uiState.value.primaryActivity?.id
        assertTrue(firstId != secondId)
        engine.cycleActivity(-1)
        assertEquals(firstId, engine.uiState.value.primaryActivity?.id)
    }
}
