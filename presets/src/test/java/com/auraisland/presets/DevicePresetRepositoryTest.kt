package com.auraisland.presets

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
    fun devicePresetsJson_containsAtLeast45ValidEntries() {
        val repo = loadRepo()
        val all = repo.getAllPresets()
        assertTrue("Expected >= 45 presets, got ${all.size}", all.size >= 45)
        all.forEach { preset ->
            assertTrue("Width must be positive for ${preset.id}", preset.compactWidthDp > 60f)
            assertTrue("Height must be positive for ${preset.id}", preset.compactHeightDp >= 28f)
            assertTrue("Corner radius must be positive for ${preset.id}", preset.cornerRadiusDp >= 12f)
        }
    }

    @Test
    fun matchCurrentDevice_matchesSamsungHuaweiXiaomiPixelHonor() {
        val repo = loadRepo()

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
    fun matchCurrentDevice_unknownBrandFallsBackToGenericCenter() {
        val repo = loadRepo()
        val fallback = repo.matchCurrentDevice("UnknownVendor", "MysteryPhone X")
        assertEquals("generic_center_hole", fallback.id)
    }
}
