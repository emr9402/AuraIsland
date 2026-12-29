package com.auraisland.presets

import com.auraisland.core.model.AnchorMode
import com.auraisland.presets.model.CutoutType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class DevicePresetRepositoryTest {

    private fun loadRepo(): DevicePresetRepository {
        val candidates = listOf(
            File("src/main/assets/device_presets.json"),
            File("presets/src/main/assets/device_presets.json")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Could not locate device_presets.json")
        val content = file.readText()
        return DevicePresetRepository { content }
    }

    @Test
    fun devicePresetsJson_containsAtLeast50ValidEntries() {
        val repo = loadRepo()
        val all = repo.getAllPresets()
        assertTrue("Expected >= 50 presets, got ${all.size}", all.size >= 50)
        all.forEach { preset ->
            assertTrue("Width must be positive for ${preset.id}", preset.compactWidthDp > 60f)
            assertTrue("Height must be positive for ${preset.id}", preset.compactHeightDp >= 28f)
            assertTrue("Corner radius must be positive for ${preset.id}", preset.cornerRadiusDp >= 12f)
            assertTrue("Cutout width must be positive for ${preset.id}", preset.cutoutWidthDp >= 20f)
        }
    }

    @Test
    fun matchCurrentDevice_matchesSamsungA17A36P40Mate60XiaomiPixelHonor() {
        val repo = loadRepo()

        assertEquals("samsung_a17_5g", repo.matchCurrentDevice("samsung", "SM-A176B").id)
        assertEquals("samsung_a36_5g", repo.matchCurrentDevice("samsung", "SM-A366B").id)
        val p40 = repo.matchCurrentDevice("HUAWEI", "ELS-NX9")
        assertEquals("huawei_p40_pro", p40.id)
        assertEquals(AnchorMode.LEFT_EDGE, p40.anchorMode)
        assertEquals(CutoutType.LEFT_PILL, p40.cutoutType)

        assertEquals("samsung_s24_ultra", repo.matchCurrentDevice("samsung", "SM-S928B").id)
        assertEquals("samsung_s25_ultra", repo.matchCurrentDevice("samsung", "SM-S938B").id)
        assertEquals("samsung_s26_ultra", repo.matchCurrentDevice("samsung", "SM-S948B").id)
        assertEquals("huawei_mate_60_pro", repo.matchCurrentDevice("HUAWEI", "ALN-AL00").id)
        assertEquals(CutoutType.TRIPLE_HOLE, repo.matchCurrentDevice("HUAWEI", "ALN-AL00").cutoutType)
        assertEquals("huawei_pura_70", repo.matchCurrentDevice("HUAWEI", "ADY-AL00").id)
        assertEquals("xiaomi_14", repo.matchCurrentDevice("Xiaomi", "23127PN0CG").id)
        assertEquals("pixel_9", repo.matchCurrentDevice("Google", "Pixel 9 Pro").id)
        assertEquals("honor_magic_pill", repo.matchCurrentDevice("HONOR", "BVL-N49").id)
    }

    @Test
    fun classifyAnchor_detectsLeftCenterAndRightCameras() {
        assertEquals(AnchorMode.LEFT_EDGE, DisplayCutoutDetector.classifyAnchor(180f, 1080))
        assertEquals(AnchorMode.CENTER, DisplayCutoutDetector.classifyAnchor(540f, 1080))
        assertEquals(AnchorMode.RIGHT_EDGE, DisplayCutoutDetector.classifyAnchor(920f, 1080))
    }

    @Test
    fun matchCurrentDevice_unknownBrandFallsBackToGenericCenter() {
        val repo = loadRepo()
        val fallback = repo.matchCurrentDevice("UnknownVendor", "MysteryPhone X")
        assertEquals("generic_center_hole", fallback.id)
    }

    @Test
    fun devicePresetsJson_containsNoCutoutPresetWithCutoutTypeNone() {
        val repo = loadRepo()
        val noCutout = repo.getAllPresets().firstOrNull { it.id == "no_cutout" }
        assertTrue("no_cutout preset must exist", noCutout != null)
        assertEquals(CutoutType.NONE, noCutout?.cutoutType)
        assertEquals(AnchorMode.CENTER, noCutout?.anchorMode)
    }
}
