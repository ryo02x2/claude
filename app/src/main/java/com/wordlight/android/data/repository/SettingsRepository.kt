package com.wordlight.android.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.wordlight.android.data.model.KeyboardSettings
import com.wordlight.android.data.model.KeyboardTheme
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object PreferencesKeys {
        val KEYBOARD_HEIGHT_MM = floatPreferencesKey("keyboard_height_mm")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val THEME = stringPreferencesKey("theme")
    }

    val settingsFlow: Flow<KeyboardSettings> = context.dataStore.data.map { preferences ->
        KeyboardSettings(
            keyboardHeightMm = preferences[PreferencesKeys.KEYBOARD_HEIGHT_MM] ?: 50f,
            vibrationEnabled = preferences[PreferencesKeys.VIBRATION_ENABLED] ?: true,
            soundEnabled = preferences[PreferencesKeys.SOUND_ENABLED] ?: false,
            theme = try {
                KeyboardTheme.valueOf(preferences[PreferencesKeys.THEME] ?: KeyboardTheme.SYSTEM.name)
            } catch (e: IllegalArgumentException) {
                KeyboardTheme.SYSTEM
            }
        )
    }

    suspend fun updateKeyboardHeight(heightMm: Float) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.KEYBOARD_HEIGHT_MM] = heightMm.coerceIn(30f, 80f)
        }
    }

    suspend fun updateVibration(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.VIBRATION_ENABLED] = enabled
        }
    }

    suspend fun updateSound(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun updateTheme(theme: KeyboardTheme) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.THEME] = theme.name
        }
    }
}
