package com.voicetouch.feature.settings

import android.content.Context
import androidx.lifecycle.viewModelScope
import com.voiceagent.data.accessibility.isEnabled
import com.voiceagent.data.accessibility.openSettings
import com.voiceagent.domain.model.AppLanguage
import com.voiceagent.domain.model.ModelDescriptor
import com.voiceagent.domain.model.ModelStatus
import com.voiceagent.domain.model.RoutingMode
import com.voiceagent.domain.port.ModelRepository
import com.voiceagent.domain.port.SettingsRepository
import com.voiceagent.domain.port.SpeechRecognizer
import com.voicetouch.core.common.mvi.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

data class SpeechRecognizerSummary(
    val id: String,
    val displayName: String,
    val isReady: Boolean,
)

data class SettingsState(
    val language: AppLanguage,
    val preferredRouterMode: RoutingMode?,
    val activeSpeechRecognizerId: String,
    val availableRecognizers: List<SpeechRecognizerSummary>,
    val modelDescriptors: List<ModelDescriptor>,
    val preferOfflineStt: Boolean,
    val useGpu: Boolean,
    val models: Map<String, ModelStatus>,
    val accessibilityEnabled: Boolean,
) {
    companion object {
        fun initial(): SettingsState = SettingsState(
            language = AppLanguage.Ru,
            preferredRouterMode = null,
            activeSpeechRecognizerId = "",
            availableRecognizers = emptyList(),
            modelDescriptors = emptyList(),
            preferOfflineStt = true,
            useGpu = false,
            models = emptyMap(),
            accessibilityEnabled = false,
        )
    }
}

sealed interface SettingsIntent {
    data class SetLanguage(val language: AppLanguage) : SettingsIntent
    data class SetRouterMode(val mode: RoutingMode?) : SettingsIntent
    data class SetRecognizer(val id: String) : SettingsIntent
    data class TogglePreferOffline(val value: Boolean) : SettingsIntent
    data class ToggleGpu(val value: Boolean) : SettingsIntent
    data class DownloadModel(val id: String) : SettingsIntent
    data class CancelModelDownload(val id: String) : SettingsIntent
    data class RemoveModel(val id: String) : SettingsIntent
    data object ResetOnboarding : SettingsIntent
    data object OpenAccessibilitySettings : SettingsIntent
}

sealed interface SettingsEffect

fun reduceSettings(state: SettingsState, intent: SettingsIntent): SettingsState = when (intent) {
    is SettingsIntent.SetLanguage -> state.copy(language = intent.language)
    is SettingsIntent.SetRouterMode -> state.copy(preferredRouterMode = intent.mode)
    is SettingsIntent.SetRecognizer -> state.copy(activeSpeechRecognizerId = intent.id)
    is SettingsIntent.TogglePreferOffline -> state.copy(preferOfflineStt = intent.value)
    is SettingsIntent.ToggleGpu -> state.copy(useGpu = intent.value)
    else -> state
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settings: SettingsRepository,
    private val modelRepository: ModelRepository,
    recognizers: Set<@JvmSuppressWildcards SpeechRecognizer>,
    @ApplicationContext private val ctx: Context,
) : MviViewModel<SettingsState, SettingsIntent, SettingsEffect>(SettingsState.initial()) {
    private val recognizerList = recognizers.toList()

    init {
        setState {
            it.copy(
                availableRecognizers = recognizerList.map { recognizer ->
                    SpeechRecognizerSummary(
                        id = recognizer.id,
                        displayName = recognizer.displayName,
                        isReady = recognizer.isReady.value,
                    )
                },
                modelDescriptors = modelRepository.allDescriptors(),
                accessibilityEnabled = isEnabled(ctx),
            )
        }
        viewModelScope.launch { settings.language.collect { setState { st -> st.copy(language = it) } } }
        viewModelScope.launch { settings.preferredRouterMode.collect { setState { st -> st.copy(preferredRouterMode = it) } } }
        viewModelScope.launch { settings.activeSpeechRecognizerId.collect { setState { st -> st.copy(activeSpeechRecognizerId = it) } } }
        viewModelScope.launch { settings.preferOfflineStt.collect { setState { st -> st.copy(preferOfflineStt = it) } } }
        viewModelScope.launch { settings.useGpuBackend.collect { setState { st -> st.copy(useGpu = it) } } }
        viewModelScope.launch { modelRepository.models.collect { setState { st -> st.copy(models = it) } } }
    }

    override fun onIntent(intent: SettingsIntent) {
        setState { reduceSettings(it, intent) }
        when (intent) {
            is SettingsIntent.SetLanguage -> viewModelScope.launch { settings.setLanguage(intent.language) }
            is SettingsIntent.SetRouterMode -> viewModelScope.launch { settings.setPreferredRouterMode(intent.mode) }
            is SettingsIntent.SetRecognizer -> viewModelScope.launch { settings.setActiveSpeechRecognizerId(intent.id) }
            is SettingsIntent.TogglePreferOffline -> viewModelScope.launch { settings.setPreferOfflineStt(intent.value) }
            is SettingsIntent.ToggleGpu -> viewModelScope.launch { settings.setUseGpuBackend(intent.value) }
            is SettingsIntent.DownloadModel -> {
                Timber.tag("SettingsModels").d("Settings model download requested id=%s", intent.id)
                viewModelScope.launch { modelRepository.download(intent.id) }
            }
            is SettingsIntent.CancelModelDownload -> viewModelScope.launch { modelRepository.cancelDownload(intent.id) }
            is SettingsIntent.RemoveModel -> viewModelScope.launch { modelRepository.remove(intent.id) }
            SettingsIntent.ResetOnboarding -> viewModelScope.launch { settings.setOnboardingCompleted(false) }
            SettingsIntent.OpenAccessibilitySettings -> openSettings(ctx)
        }
    }
}
