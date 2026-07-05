package com.voiceagent.feature.onboarding

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.voiceagent.data.accessibility.isEnabled
import com.voiceagent.domain.model.AppLanguage
import com.voiceagent.domain.model.ExecutionResult
import com.voiceagent.domain.model.ModelStatus
import com.voiceagent.domain.model.RecognitionEvent
import com.voiceagent.domain.model.RecognitionFailure
import com.voiceagent.domain.port.ModelRepository
import com.voiceagent.domain.port.SettingsRepository
import com.voiceagent.domain.port.SpeechRecognizer
import com.voiceagent.domain.usecase.ExecuteTextCommandUseCase
import com.voiceagent.domain.usecase.ProcessingStep
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
public class OnboardingViewModel
@Inject
constructor(
    private val settings: SettingsRepository,
    private val modelRepository: ModelRepository,
    private val recognizer: SpeechRecognizer,
    private val executeTextCommand: ExecuteTextCommandUseCase,
    @ApplicationContext private val ctx: Context,
) : ViewModel() {
    private val _state: MutableStateFlow<OnboardingState> = MutableStateFlow(OnboardingState())
    public val state: StateFlow<OnboardingState> = _state.asStateFlow()

    init {
        _state.update { it.copy(modelDescriptors = modelRepository.allDescriptors()) }
        viewModelScope.launch {
            combine(
                settings.language,
                modelRepository.models,
            ) { lang, models -> lang to models }
                .collect { (lang, models) ->
                    _state.update { it.copy(language = lang, models = models) }
                }
        }
        refreshAccessibility()
    }

    public fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch { settings.setLanguage(lang) }
    }

    public fun refreshAccessibility() {
        _state.update { it.copy(accessibilityEnabled = isEnabled(ctx)) }
    }

    public fun refreshPermissions(micGranted: Boolean, notifGranted: Boolean) {
        _state.update {
            it.copy(
                micPermissionGranted = micGranted,
                notifPermissionGranted = notifGranted,
            )
        }
    }

    public fun downloadModel(id: String) {
        Timber.tag(TAG).d("Onboarding model download requested id=%s", id)
        viewModelScope.launch { modelRepository.download(id) }
    }

    public fun cancelModelDownload(id: String) {
        viewModelScope.launch { modelRepository.cancelDownload(id) }
    }

    public suspend fun runTryItNow(
        command: String,
        lang: AppLanguage,
        onProgress: (TryItProgress) -> Unit = {},
    ): TryItResult = executeTryItCommand(
        command = command,
        lang = lang,
        onProgress = onProgress,
    )

    public suspend fun runVoiceTryItNow(
        lang: AppLanguage,
        onProgress: (TryItProgress) -> Unit = {},
    ): TryItResult {
        val precondition = checkTryItPreconditions(requireMic = true)
        if (precondition != null) return precondition

        return try {
            if (!recognizer.isReady.value) {
                Timber.tag(TAG).d("Preparing recognizer before onboarding voice try id=%s", recognizer.id)
                recognizer.prepare().getOrElse {
                    Timber.tag(TAG).w(it, "Recognizer prepare failed before onboarding voice try")
                    return TryItResult.Failed(it.message ?: "Speech recognizer is not ready")
                }
            }

            onProgress(TryItProgress.Listening)
            val event = recognizer
                .listen(lang)
                .firstOrNull { event ->
                    when (event) {
                        is RecognitionEvent.Partial -> {
                            onProgress(TryItProgress.Partial(event.text))
                            false
                        }

                        is RecognitionEvent.Final,
                        is RecognitionEvent.Failed,
                        -> true

                        else -> false
                    }
                }
                ?: return TryItResult.Failed("No recognition event")

            when (event) {
                is RecognitionEvent.Final -> {
                    val text = event.text.trim()
                    if (text.isEmpty()) return TryItResult.Failed("No speech recognized")
                    Timber.tag(TAG).d("Onboarding voice try recognized text=%s", text)
                    onProgress(TryItProgress.Recognized(text))
                    executeTryItCommand(command = text, lang = lang, onProgress = onProgress)
                }

                is RecognitionEvent.Failed -> {
                    Timber.tag(TAG).w("Onboarding voice try recognition failed reason=%s", event.reason)
                    TryItResult.Failed(event.reason.toHumanReason())
                }

                else -> TryItResult.Failed("Unexpected recognition event")
            }
        } catch (t: Throwable) {
            Timber.tag(TAG).w(t, "Onboarding voice try failed")
            TryItResult.Failed(t.message ?: "error")
        }
    }

    private suspend fun executeTryItCommand(
        command: String,
        lang: AppLanguage,
        onProgress: (TryItProgress) -> Unit,
    ): TryItResult {
        val precondition = checkTryItPreconditions(requireMic = false)
        if (precondition != null) return precondition

        return try {
            Timber.tag(TAG).d("Onboarding try command language=%s text=%s", lang, command)
            var lastResult: TryItResult = TryItResult.Failed("unknown")
            onProgress(TryItProgress.Planning)
            executeTextCommand(command).collect { step ->
                when (step) {
                    is ProcessingStep.Planned -> onProgress(TryItProgress.Executing)
                    else -> Unit
                }
                lastResult = mapProcessingStep(step, lastResult)
            }
            lastResult
        } catch (t: Throwable) {
            Timber.tag(TAG).w(t, "Onboarding try command failed")
            TryItResult.Failed(t.message ?: "error")
        }
    }

    private fun checkTryItPreconditions(requireMic: Boolean): TryItResult? {
        if (!state.value.accessibilityEnabled) return TryItResult.NoAccessibility
        val hasAnyModel = state.value.models.values.any { it is ModelStatus.Installed }
        if (!hasAnyModel) return TryItResult.NoModels
        if (requireMic &&
            ctx.checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED
        ) {
            return TryItResult.NoMicPermission
        }
        return null
    }

    private companion object {
        const val TAG = "OnboardingTryIt"
    }
}

internal fun mapProcessingStep(step: ProcessingStep, current: TryItResult): TryItResult = when (step) {
    is ProcessingStep.Executed -> {
        when (val result = step.result) {
            ExecutionResult.Success -> TryItResult.Success
            is ExecutionResult.Clarification -> TryItResult.Failed(result.question)
            is ExecutionResult.NotFound -> TryItResult.Failed(result.reason)
            is ExecutionResult.Error -> TryItResult.Failed(result.message)
        }
    }

    is ProcessingStep.Failed -> TryItResult.Failed(step.reason)
    else -> current
}

private fun RecognitionFailure.toHumanReason(): String = when (this) {
    RecognitionFailure.NoMatch -> "No match"
    RecognitionFailure.AudioError -> "Audio error"
    RecognitionFailure.Timeout -> "Timeout"
    RecognitionFailure.PermissionDenied -> "Microphone permission denied"
    RecognitionFailure.ModelNotReady -> "Speech recognizer is not ready"
    is RecognitionFailure.Unknown -> cause
}
