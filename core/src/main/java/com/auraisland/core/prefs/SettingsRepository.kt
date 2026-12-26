package com.auraisland.core.prefs

import android.content.Context
import android.content.SharedPreferences
import com.auraisland.core.model.AuraSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class SettingsRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        coerceInputValues = true
    }

    private val _settings = MutableStateFlow(loadFromPrefs())
    val settings: StateFlow<AuraSettings> = _settings.asStateFlow()

    @Synchronized
    fun update(transform: (AuraSettings) -> AuraSettings) {
        val next = transform(_settings.value)
        _settings.value = next
        saveToPrefs(next)
    }

    @Synchronized
    fun replace(newSettings: AuraSettings) {
        _settings.value = newSettings
        saveToPrefs(newSettings)
    }

    @Synchronized
    fun resetToDefaults() {
        val defaults = AuraSettings(onboardingCompleted = true)
        _settings.value = defaults
        saveToPrefs(defaults)
    }

    private fun loadFromPrefs(): AuraSettings {
        val raw = prefs.getString(KEY_SETTINGS_JSON, null) ?: return AuraSettings()
        return try {
            json.decodeFromString<AuraSettings>(raw)
        } catch (_: Throwable) {
            AuraSettings()
        }
    }

    private fun saveToPrefs(value: AuraSettings) {
        val encoded = json.encodeToString(value)
        prefs.edit().putString(KEY_SETTINGS_JSON, encoded).apply()
    }

    companion object {
        private const val PREFS_NAME = "aura_island_prefs"
        private const val KEY_SETTINGS_JSON = "settings_json_v1"
    }
}
