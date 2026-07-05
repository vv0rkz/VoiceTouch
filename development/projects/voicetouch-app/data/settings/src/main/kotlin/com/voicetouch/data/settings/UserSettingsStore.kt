package com.voicetouch.data.settings

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("voice_agent_settings")

class UserSettingsStore(
    private val context: Context,
) {
    private val accessibilityKey = booleanPreferencesKey("accessibility_enabled")

    val accessibilityEnabled: Flow<Boolean> =
        context.dataStore.data.map { prefs ->
            prefs[accessibilityKey] ?: false
        }

    suspend fun setAccessibilityEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[accessibilityKey] = enabled }
    }
}
