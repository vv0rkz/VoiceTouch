package com.voiceagent.data.llm.routing

import com.voiceagent.data.llm.provider.FunctionGemmaProvider
import com.voiceagent.data.llm.provider.Gemma4Provider
import com.voiceagent.domain.model.ActionPlan
import com.voiceagent.domain.model.ModeManager
import com.voiceagent.domain.model.PlanContext
import com.voiceagent.domain.model.ProviderRole
import com.voiceagent.domain.model.ProviderSummary
import com.voiceagent.domain.model.RoutingMode
import com.voiceagent.domain.port.LlmRouter
import com.voiceagent.domain.port.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import timber.log.Timber
import javax.inject.Inject

public class HeuristicLlmRouter @Inject constructor(
    private val functionGemma: FunctionGemmaProvider,
    private val gemma4: Gemma4Provider,
    private val settings: SettingsRepository,
) : LlmRouter {
    override val id: String = "router"
    override val displayName: String = "Auto Router"
    override val role: ProviderRole = ProviderRole.AgenticReasoning
    override val isLocal: Boolean = true
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _currentMode: MutableStateFlow<RoutingMode> = MutableStateFlow(RoutingMode.Simple)
    override val currentMode: StateFlow<RoutingMode> = _currentMode
    private val _available: MutableStateFlow<List<ProviderSummary>> = MutableStateFlow(emptyList())
    override val availableProviders: StateFlow<List<ProviderSummary>> = _available

    override val isReady: StateFlow<Boolean> = combine(functionGemma.isReady, gemma4.isReady) { a, b ->
        _available.value = listOf(
            ProviderSummary(functionGemma.id, functionGemma.displayName, functionGemma.role, true, a),
            ProviderSummary(gemma4.id, gemma4.displayName, gemma4.role, true, b),
        )
        a || b
    }.stateIn(scope, SharingStarted.Eagerly, false)

    override suspend fun prepare(): Result<Unit> {
        Timber.tag(TAG).d("Preparing Gemma4 provider (FunctionGemma disabled in router)")
        val g4Result = gemma4.prepare()
        Timber.tag(TAG).d("Provider prepare results gemma4=%s", g4Result.isSuccess)
        return if (g4Result.isSuccess) Result.success(Unit) else {
            Result.failure(IllegalStateException("Gemma4 unavailable: ${g4Result.errorMessage()}"))
        }
    }

    override suspend fun forceMode(mode: RoutingMode?) {
        settings.setPreferredRouterMode(mode)
        _currentMode.value = mode ?: RoutingMode.Simple
    }

    override suspend fun plan(context: PlanContext): Result<ActionPlan> {
        val startedAt = System.nanoTime()
        if (context.mode == ModeManager.Mode.CURSOR) {
            _currentMode.value = RoutingMode.Agentic
            val cursorResult = gemma4.plan(context)
            cursorResult.onSuccess {
                val elapsedMs = (System.nanoTime() - startedAt) / 1_000_000
                Timber.tag(TAG).d("Cursor mode planned by Gemma4 calls=%d totalLatencyMs=%d", it.calls.size, elapsedMs)
            }.onFailure {
                val elapsedMs = (System.nanoTime() - startedAt) / 1_000_000
                Timber.tag(TAG).w(it, "Cursor mode Gemma4 failed totalLatencyMs=%d", elapsedMs)
            }
            return cursorResult
        }

        val snapshot = context.snapshot ?: return Result.failure(IllegalStateException("normal mode requires snapshot"))
        val preferred = settings.preferredRouterMode.first()
        Timber.tag(TAG).d(
            "Planning command selectedRole=%s preferred=%s text=%s",
            ProviderRole.AgenticReasoning,
            preferred,
            context.command.rawText,
        )
        _currentMode.value = RoutingMode.Agentic
        if (!gemma4.isReady.value) {
            val prepareResult = gemma4.prepare()
            if (prepareResult.isFailure) {
                return Result.failure(
                    IllegalStateException("Gemma4 unavailable: ${prepareResult.errorMessage()}", prepareResult.exceptionOrNull()),
                )
            }
        }
        val primary = gemma4.plan(context.copy(snapshot = snapshot))
        primary.onSuccess {
            val elapsedMs = (System.nanoTime() - startedAt) / 1_000_000
            Timber.tag(TAG).d("Primary plan succeeded calls=%d role=%s totalLatencyMs=%d", it.calls.size, ProviderRole.AgenticReasoning, elapsedMs)
        }.onFailure {
            val elapsedMs = (System.nanoTime() - startedAt) / 1_000_000
            Timber.tag(TAG).w(it, "Primary plan failed role=%s totalLatencyMs=%d", ProviderRole.AgenticReasoning, elapsedMs)
        }
        return primary
    }

    private companion object {
        const val TAG = "LlmRouter"
    }
}

private fun Result<*>.errorMessage(): String = exceptionOrNull()?.deepMessage() ?: "unknown"

private fun Throwable.deepMessage(): String {
    var current: Throwable = this
    while (current.cause != null) {
        current = requireNotNull(current.cause)
    }
    return current.message ?: message ?: current::class.simpleName ?: "unknown"
}
