package com.voiceagent.domain.usecase

import com.voiceagent.domain.model.ActionPlan
import com.voiceagent.domain.model.AppLanguage
import com.voiceagent.domain.model.ErrorCode
import com.voiceagent.domain.model.ExecutionResult
import com.voiceagent.domain.model.FeatureFlags
import com.voiceagent.domain.model.ModeManager
import com.voiceagent.domain.model.PlanContext
import com.voiceagent.domain.model.RecognitionEvent
import com.voiceagent.domain.model.RecognitionFailure
import com.voiceagent.domain.model.ScreenSnapshot
import com.voiceagent.domain.model.VoiceCommand
import com.voiceagent.domain.port.ActionExecutor
import com.voiceagent.domain.port.LlmRouter
import com.voiceagent.domain.port.ScreenStateProvider
import com.voiceagent.domain.port.SettingsRepository
import com.voiceagent.domain.port.SpeechRecognizer
import com.voiceagent.domain.port.ToolRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

public class ProcessVoiceCommandUseCase
@Inject
constructor(
    private val recognizer: SpeechRecognizer,
    private val router: LlmRouter,
    private val toolRegistry: ToolRegistry,
    private val executor: ActionExecutor,
    private val screenStateProvider: ScreenStateProvider,
    private val settings: SettingsRepository,
    private val modeManager: ModeManager,
) {
    public suspend operator fun invoke(): ExecutionResult {
        val language = settings.language.first()
        val recognitionResult = listenSingleUtterance(language)
        if (recognitionResult is RecognitionOutcome.Failed) {
            val reason = recognitionResult.failure.toHumanReason()
            return ExecutionResult.Error(ErrorCode.INTERNAL, reason)
        }

        val text = (recognitionResult as RecognitionOutcome.FinalText).text.trim()
        if (text.isEmpty()) {
            return ExecutionResult.NotFound("Empty utterance")
        }

        val command =
            VoiceCommand(
                rawText = text,
                language = language,
                capturedAtEpochMs = System.currentTimeMillis(),
            )
        val mode = modeManager.current()
        val snapshot = if (mode == ModeManager.Mode.CURSOR) null else screenStateProvider.currentSnapshot()
        val plan =
            router
                .plan(
                    PlanContext(
                        command = command,
                        schema = toolRegistry.schemaForLlm(mode, includeDeprecated = !FeatureFlags.useNewToolSchema),
                        snapshot = snapshot,
                        mode = mode,
                    ),
                ).getOrElse { error ->
                    val reason = error.message ?: "Failed to create action plan"
                    return ExecutionResult.Error(ErrorCode.INTERNAL, reason)
                }

        if (plan.calls.isEmpty()) {
            return ExecutionResult.NotFound("Plan is empty")
        }

        val result = executor.execute(plan, snapshot ?: ScreenSnapshot(
            screenId = "cursor",
            timestamp = System.currentTimeMillis(),
            windowGeneration = 0L,
            appPackage = "",
            activityName = null,
            elements = emptyList(),
            truncated = false,
            totalVisible = 0,
        ))
        return result
    }

    private suspend fun listenSingleUtterance(language: AppLanguage): RecognitionOutcome {
        val event =
            recognizer
                .listen(language)
                .firstOrNull { it is RecognitionEvent.Final || it is RecognitionEvent.Failed }
                ?: return RecognitionOutcome.Failed(RecognitionFailure.Unknown("No recognition event"))

        return when (event) {
            is RecognitionEvent.Final -> RecognitionOutcome.FinalText(event.text)
            is RecognitionEvent.Failed -> RecognitionOutcome.Failed(event.reason)
            else -> RecognitionOutcome.Failed(RecognitionFailure.Unknown("Unexpected recognition state"))
        }
    }
}

private sealed interface RecognitionOutcome {
    data class FinalText(
        val text: String,
    ) : RecognitionOutcome

    data class Failed(
        val failure: RecognitionFailure,
    ) : RecognitionOutcome
}

private fun RecognitionFailure.toHumanReason(): String = when (this) {
    RecognitionFailure.NoMatch -> "No match"
    RecognitionFailure.AudioError -> "Audio error"
    RecognitionFailure.Timeout -> "Timeout"
    RecognitionFailure.PermissionDenied -> "Permission denied"
    RecognitionFailure.ModelNotReady -> "Model not ready"
    is RecognitionFailure.Unknown -> cause
}

