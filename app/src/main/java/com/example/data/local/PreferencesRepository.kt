package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.resqPrefsDataStore by preferencesDataStore(name = "project_resq_prefs")

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val DARK_MODE_ENABLED = booleanPreferencesKey("dark_mode_enabled")
        val PAPER_FONT_SCALE = floatPreferencesKey("paper_font_scale")
    }

    val darkModeFlow: Flow<Boolean?> = context.resqPrefsDataStore.data.map { prefs ->
        if (prefs.contains(Keys.DARK_MODE_ENABLED)) prefs[Keys.DARK_MODE_ENABLED] else null
    }

    val paperFontScaleFlow: Flow<Float> = context.resqPrefsDataStore.data.map { prefs ->
        prefs[Keys.PAPER_FONT_SCALE] ?: 1.0f
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.resqPrefsDataStore.edit { prefs ->
            prefs[Keys.DARK_MODE_ENABLED] = enabled
        }
    }

    suspend fun setPaperFontScale(scale: Float) {
        context.resqPrefsDataStore.edit { prefs ->
            prefs[Keys.PAPER_FONT_SCALE] = scale.coerceIn(0.85f, 1.45f)
        }
    }
}
