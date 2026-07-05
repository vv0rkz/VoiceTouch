package com.voiceagent.domain.usecase

import com.voiceagent.domain.model.ActionPlan
import com.voiceagent.domain.model.AppLanguage
import com.voiceagent.domain.model.ExecutionResult
import com.voiceagent.domain.model.FeatureFlags
import com.voiceagent.domain.model.ModeManager
import com.voiceagent.domain.model.PlanContext
import com.voiceagent.domain.model.RoutingMode
import com.voiceagent.domain.model.ScreenSnapshot
import com.voiceagent.domain.model.VoiceCommand
import com.voiceagent.domain.port.ActionExecutor
import com.voiceagent.domain.port.LlmRouter
import com.voiceagent.domain.port.ScreenStateProvider
import com.voiceagent.domain.port.SettingsRepository
import com.voiceagent.domain.port.ToolRegistry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject

public class ExecuteTextCommandUseCase
@Inject
constructor(
    private val router: LlmRouter,
    private val toolRegistry: ToolRegistry,
    private val executor: ActionExecutor,
    private val screenStateProvider: ScreenStateProvider,
    private val settings: SettingsRepository,
    private val modeManager: ModeManager,
) {
    public operator fun invoke(text: String): Flow<ProcessingStep> = flow {
        val startedAt = System.nanoTime()
        val language = settings.language.first()
        Timber.tag(TAG).d("Received text command language=%s text=%s", language, text)
        emit(ProcessingStep.Received(text = text, lang = language))
        emit(ProcessingStep.Routed(mode = router.currentMode.value))

        val command =
            VoiceCommand(
                rawText = text,
                language = language,
                capturedAtEpochMs = System.currentTimeMillis(),
            )
        val plan = planWithRecovery(command, language).getOrElse { error ->
            Timber.tag(TAG).w(error, "Failed to create plan language=%s text=%s", language, text)
            emit(ProcessingStep.Failed(error.message ?: "Failed to create plan"))
            return@flow
        }
        if (plan.calls.isEmpty()) {
            Timber.tag(TAG).w("No action was planned language=%s text=%s", language, text)
            emit(ProcessingStep.Failed("No action was planned"))
            return@flow
        }
        Timber.tag(TAG).d("Plan created calls=%d mode=%s", plan.calls.size, router.currentMode.value)
        Timber.tag(TAG).d("Plan calls detail=%s", plan.calls.joinToString(separator = ",") { it::class.simpleName ?: "unknown" })
        emit(ProcessingStep.Planned(plan))

        val executionStartedAt = System.nanoTime()
        val snapshot = if (modeManager.current() == ModeManager.Mode.CURSOR) {
            cursorPlaceholderSnapshot()
        } else {
            screenStateProvider.currentSnapshot()
        }
        val result = withContext(Dispatchers.Default) { executor.execute(plan, snapshot) }
        val executionMs = (System.nanoTime() - executionStartedAt) / 1_000_000
        val totalMs = (System.nanoTime() - startedAt) / 1_000_000
        Timber.tag(TAG).d(
            "Command executed result=%s executionMs=%d totalMs=%d",
            result::class.simpleName,
            executionMs,
            totalMs,
        )
        Timber.tag(TAG).d("Command executed detail=%s", result)
        emit(ProcessingStep.Executed(result))
    }

    private suspend fun planWithRecovery(
        command: VoiceCommand,
        language: AppLanguage,
    ): Result<ActionPlan> {
        val mode = modeManager.current()
        val schema = toolRegistry.schemaForLlm(mode, includeDeprecated = !FeatureFlags.useNewToolSchema)
        val snapshot = if (mode == ModeManager.Mode.CURSOR) null else screenStateProvider.currentSnapshot()
        val firstAttempt = withContext(Dispatchers.Default) {
            router.plan(
                PlanContext(
                    command = command,
                    schema = schema,
                    snapshot = snapshot,
                    mode = mode,
                ),
            )
        }
        if (firstAttempt.isSuccess) return firstAttempt

        Timber.tag(TAG).w(
            firstAttempt.exceptionOrNull(),
            "First plan attempt failed, preparing router language=%s text=%s",
            language,
            command.rawText,
        )
        // Models may be downloaded during onboarding after app startup.
        val prepareResult = withContext(Dispatchers.Default) { router.prepare() }
        prepareResult.onFailure {
            Timber.tag(TAG).w(it, "Router prepare failed before retry language=%s", language)
        }.onSuccess {
            Timber.tag(TAG).d("Router prepare succeeded before retry language=%s", language)
        }
        val retry = withContext(Dispatchers.Default) {
            router.plan(
                PlanContext(
                    command = command,
                    schema = schema,
                    snapshot = snapshot,
                    mode = mode,
                ),
            )
        }
        retry.onFailure {
            Timber.tag(TAG).w(it, "Retry plan attempt failed language=%s text=%s", language, command.rawText)
        }
        return retry
    }

    private companion object {
        const val TAG = "ExecuteTextCommand"
    }

    private fun cursorPlaceholderSnapshot(): ScreenSnapshot = ScreenSnapshot(
        screenId = "cursor",
        timestamp = System.currentTimeMillis(),
        windowGeneration = 0L,
        appPackage = "",
        activityName = null,
        elements = emptyList(),
        truncated = false,
        totalVisible = 0,
    )
}

public sealed interface ProcessingStep {
    public data class Received(
        val text: String,
        val lang: AppLanguage,
    ) : ProcessingStep

    public data class Routed(
        val mode: RoutingMode,
    ) : ProcessingStep

    public data class Planned(
        val plan: ActionPlan,
    ) : ProcessingStep

    public data class Executed(
        val result: ExecutionResult,
    ) : ProcessingStep

    public data class Failed(
        val reason: String,
    ) : ProcessingStep
}
