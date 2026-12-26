package com.auraisland.presets

import android.content.Context
import android.os.Build
import com.auraisland.presets.model.DevicePreset
import kotlinx.serialization.json.Json

class DevicePresetRepository(
    private val rawJsonProvider: () -> String
) {
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    private var cachedPresets: List<DevicePreset>? = null

    fun getAllPresets(): List<DevicePreset> {
        cachedPresets?.let { return it }
        val parsed = try {
            json.decodeFromString<List<DevicePreset>>(rawJsonProvider())
        } catch (_: Throwable) {
            emptyList()
        }
        cachedPresets = parsed
        return parsed
    }

    fun getBrands(): List<String> {
        return getAllPresets().map { it.brand }.distinct()
    }

    fun search(query: String, brand: String? = null): List<DevicePreset> {
        val q = query.trim().lowercase()
        return getAllPresets().filter { preset ->
            val brandMatches = brand.isNullOrBlank() || preset.brand.equals(brand, ignoreCase = true)
            val queryMatches = q.isEmpty() ||
                preset.brand.lowercase().contains(q) ||
                preset.modelName.lowercase().contains(q) ||
                preset.modelPatterns.any { it.lowercase().contains(q) }
            brandMatches && queryMatches
        }
    }

    fun findById(id: String?): DevicePreset? {
        if (id.isNullOrBlank()) return null
        return getAllPresets().firstOrNull { it.id == id }
    }

    fun matchCurrentDevice(
        manufacturer: String = Build.MANUFACTURER.orEmpty(),
        model: String = Build.MODEL.orEmpty()
    ): DevicePreset {
        val presets = getAllPresets()
        val mfgUpper = manufacturer.uppercase()
        val modelUpper = model.uppercase()

        // 1. Exact/prefix match against modelPatterns
        presets.firstOrNull { preset ->
            preset.modelPatterns.any { pattern ->
                val p = pattern.uppercase()
                p.isNotBlank() && (modelUpper.contains(p) || p.contains(modelUpper) && modelUpper.length >= 4)
            }
        }?.let { return it }

        // 2. Fuzzy match by brand + model words
        val sameBrand = presets.filter { it.brand.uppercase() == mfgUpper || mfgUpper.contains(it.brand.uppercase()) }
        sameBrand.firstOrNull { preset ->
            preset.modelName.uppercase().split("/", " ").any { token ->
                token.length >= 3 && modelUpper.contains(token)
            }
        }?.let { return it }

        // 3. First preset for matching brand
        sameBrand.firstOrNull()?.let { return it }

        // 4. Generic center punch-hole fallback
        return presets.firstOrNull { it.id == "generic_center_hole" }
            ?: DevicePreset(
                id = "generic_center_hole",
                brand = "Genel",
                modelName = "Merkez Kamera Deliği (Evrensel)"
            )
    }

    companion object {
        const val ASSET_FILE_NAME = "device_presets.json"

        fun fromContext(context: Context): DevicePresetRepository {
            val appCtx = context.applicationContext
            return DevicePresetRepository {
                appCtx.assets.open(ASSET_FILE_NAME).bufferedReader().use { it.readText() }
            }
        }
    }
}
