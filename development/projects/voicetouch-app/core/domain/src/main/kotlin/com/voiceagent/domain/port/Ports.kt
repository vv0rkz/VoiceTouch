package com.voiceagent.domain.port

import com.voiceagent.domain.model.ActionPlan
import com.voiceagent.domain.model.AppLanguage
import com.voiceagent.domain.model.ExecutionResult
import com.voiceagent.domain.model.PlanContext
import com.voiceagent.domain.model.ModelDescriptor
import com.voiceagent.domain.model.ModelStatus
import com.voiceagent.domain.model.ModeManager
import com.voiceagent.domain.model.ProviderRole
import com.voiceagent.domain.model.ProviderSummary
import com.voiceagent.domain.model.RecognitionEvent
import com.voiceagent.domain.model.RoutingMode
import com.voiceagent.domain.model.ScreenState
import com.voiceagent.domain.model.ScreenSnapshot
import com.voiceagent.domain.model.ServiceState
import com.voiceagent.domain.model.ToolCall
import com.voiceagent.domain.model.ToolResult
import com.voiceagent.domain.model.ToolSchema
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

public interface LlmProvider {
    public val id: String
    public val displayName: String
    public val role: ProviderRole
    public val isLocal: Boolean
    public val isReady: StateFlow<Boolean>

    public suspend fun prepare(): Result<Unit>

    public suspend fun plan(context: PlanContext): Result<ActionPlan>
}

public interface LlmRouter : LlmProvider {
    public val currentMode: StateFlow<RoutingMode>
    public val availableProviders: StateFlow<List<ProviderSummary>>

    public suspend fun forceMode(mode: RoutingMode?)
}

public interface SpeechRecognizer {
    public val id: String
    public val displayName: String
    public val isLocal: Boolean
    public val isReady: StateFlow<Boolean>

    public fun supportedLanguages(): Set<AppLanguage>

    public suspend fun prepare(): Result<Unit>

    public fun listen(language: AppLanguage): Flow<RecognitionEvent>

    public suspend fun finishCapture() {
        cancel()
    }

    public suspend fun cancel()
}

public interface Speaker {
    public suspend fun say(
        text: String,
        language: AppLanguage,
    )

    public suspend fun stop()
}

public data class ExecutionProgress(
    val stepIndex: Int,
    val totalSteps: Int,
    val currentCall: ToolCall,
)

public interface ActionExecutor {
    public fun observeProgress(): Flow<ExecutionProgress>

    public suspend fun execute(plan: ActionPlan, snapshot: ScreenSnapshot): ExecutionResult
}

public interface ScreenStateProvider {
    public suspend fun currentSnapshot(): ScreenSnapshot

    @Deprecated("Use currentSnapshot()")
    public suspend fun currentState(): ScreenState
}

public interface ToolRegistry {
    public fun schemaForLlm(
        mode: ModeManager.Mode,
        includeDeprecated: Boolean = false,
    ): ToolSchema

    public suspend fun invoke(call: ToolCall): ToolResult
}

public interface ServiceController {
    public val state: StateFlow<ServiceState>
    public val routingMode: StateFlow<RoutingMode>

    public suspend fun start()

    public suspend fun stop()

    public suspend fun finishCapture() {
        stop()
    }

    public suspend fun processText(
        text: String,
        language: AppLanguage,
    )
}

public interface SettingsRepository {
    public val language: Flow<AppLanguage>
    public val preferOfflineStt: Flow<Boolean>
    public val useGpuBackend: Flow<Boolean>
    public val preferredRouterMode: Flow<RoutingMode?>
    public val activeSpeechRecognizerId: Flow<String>
    public val onboardingCompleted: Flow<Boolean>

    public suspend fun setLanguage(lang: AppLanguage)

    public suspend fun setPreferOfflineStt(value: Boolean)

    public suspend fun setUseGpuBackend(value: Boolean)

    public suspend fun setPreferredRouterMode(mode: RoutingMode?)

    public suspend fun setActiveSpeechRecognizerId(id: String)

    public suspend fun setOnboardingCompleted(value: Boolean)
}

public interface ModelRepository {
    public val models: StateFlow<Map<String, ModelStatus>>

    public fun descriptor(id: String): ModelDescriptor

    public fun allDescriptors(): List<ModelDescriptor>

    public suspend fun download(id: String): Result<Unit>

    public suspend fun cancelDownload(id: String): Result<Unit>

    public suspend fun importFrom(
        id: String,
        fileBytes: ByteArray,
    ): Result<Unit>

    public suspend fun remove(id: String): Result<Unit>

    public fun pathOf(id: String): String?
}
