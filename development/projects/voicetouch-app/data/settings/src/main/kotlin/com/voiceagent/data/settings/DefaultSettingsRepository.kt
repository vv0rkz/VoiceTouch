package com.voiceagent.data.settings

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.voiceagent.domain.model.AppLanguage
import com.voiceagent.domain.model.RoutingMode
import com.voiceagent.domain.port.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

private val Context.dataStore by preferencesDataStore("voice_agent_settings")

public class DefaultSettingsRepository
@Inject
constructor(
    @ApplicationContext private val context: Context,
) : SettingsRepository {
    private val languageState: MutableStateFlow<AppLanguage> = MutableStateFlow(AppLanguage.Ru)
    private val preferOfflineSttState: MutableStateFlow<Boolean> = MutableStateFlow(true)
    private val useGpuBackendState: MutableStateFlow<Boolean> = MutableStateFlow(false)
    private val preferredRouterModeState: MutableStateFlow<RoutingMode?> = MutableStateFlow(null)
    private val activeSpeechRecognizerIdState: MutableStateFlow<String> = MutableStateFlow("android-builtin")
    private val onboardingCompletedKey = booleanPreferencesKey("onboarding_completed")

    override val language: Flow<AppLanguage> = languageState
    override val preferOfflineStt: Flow<Boolean> = preferOfflineSttState
    override val useGpuBackend: Flow<Boolean> = useGpuBackendState
    override val preferredRouterMode: Flow<RoutingMode?> = preferredRouterModeState
    override val activeSpeechRecognizerId: Flow<String> = activeSpeechRecognizerIdState
    override val onboardingCompleted: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[onboardingCompletedKey] ?: false
    }

    override suspend fun setLanguage(lang: AppLanguage) {
        languageState.value = lang
    }

    override suspend fun setPreferOfflineStt(value: Boolean) {
        preferOfflineSttState.value = value
    }

    override suspend fun setUseGpuBackend(value: Boolean) {
        useGpuBackendState.value = value
    }

    override suspend fun setPreferredRouterMode(mode: RoutingMode?) {
        preferredRouterModeState.value = mode
    }

    override suspend fun setActiveSpeechRecognizerId(id: String) {
        activeSpeechRecognizerIdState.value = id
    }

    override suspend fun setOnboardingCompleted(value: Boolean) {
        context.dataStore.edit { prefs -> prefs[onboardingCompletedKey] = value }
    }
}
