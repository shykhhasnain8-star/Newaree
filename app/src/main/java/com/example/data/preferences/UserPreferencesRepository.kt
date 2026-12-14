package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AreeThemePreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.areeDataStore: DataStore<Preferences> by preferencesDataStore(name = "aree_settings")

data class UserSettings(
    val themePreset: AreeThemePreset = AreeThemePreset.WARM_SAND,
    val globalNotificationsEnabled: Boolean = true,
    val globalSoundEnabled: Boolean = true,
    val globalVibrationEnabled: Boolean = true,
    val use24HourFormat: Boolean = false
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_PRESET = stringPreferencesKey("theme_preset")
        val GLOBAL_NOTIFICATIONS = booleanPreferencesKey("global_notifications")
        val GLOBAL_SOUND = booleanPreferencesKey("global_sound")
        val GLOBAL_VIBRATION = booleanPreferencesKey("global_vibration")
        val USE_24_HOUR = booleanPreferencesKey("use_24_hour")
    }

    val settingsFlow: Flow<UserSettings> = context.areeDataStore.data.map { prefs ->
        UserSettings(
            themePreset = AreeThemePreset.fromName(prefs[Keys.THEME_PRESET]),
            globalNotificationsEnabled = prefs[Keys.GLOBAL_NOTIFICATIONS] ?: true,
            globalSoundEnabled = prefs[Keys.GLOBAL_SOUND] ?: true,
            globalVibrationEnabled = prefs[Keys.GLOBAL_VIBRATION] ?: true,
            use24HourFormat = prefs[Keys.USE_24_HOUR] ?: false
        )
    }

    suspend fun setThemePreset(preset: AreeThemePreset) {
        context.areeDataStore.edit { it[Keys.THEME_PRESET] = preset.name }
    }

    suspend fun setGlobalNotificationsEnabled(enabled: Boolean) {
        context.areeDataStore.edit { it[Keys.GLOBAL_NOTIFICATIONS] = enabled }
    }

    suspend fun setGlobalSoundEnabled(enabled: Boolean) {
        context.areeDataStore.edit { it[Keys.GLOBAL_SOUND] = enabled }
    }

    suspend fun setGlobalVibrationEnabled(enabled: Boolean) {
        context.areeDataStore.edit { it[Keys.GLOBAL_VIBRATION] = enabled }
    }

    suspend fun setUse24HourFormat(use24Hour: Boolean) {
        context.areeDataStore.edit { it[Keys.USE_24_HOUR] = use24Hour }
    }
}
