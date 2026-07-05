package com.voiceagent.domain.fake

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
import com.voiceagent.domain.model.ScreenSnapshot
import com.voiceagent.domain.model.ScreenState
import com.voiceagent.domain.model.ServiceState
import com.voiceagent.domain.model.ToolCall
import com.voiceagent.domain.model.ToolResult
import com.voiceagent.domain.model.ToolSchema
import com.voiceagent.domain.port.ActionExecutor
import com.voiceagent.domain.port.ExecutionProgress
import com.voiceagent.domain.port.LlmRouter
import com.voiceagent.domain.port.ModelRepository
import com.voiceagent.domain.port.ScreenStateProvider
import com.voiceagent.domain.port.ServiceController
import com.voiceagent.domain.port.SettingsRepository
import com.voiceagent.domain.port.Speaker
import com.voiceagent.domain.port.SpeechRecognizer
import com.voiceagent.domain.port.ToolRegistry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf

public class FakeLlmRouter(
    private var planResult: Result<ActionPlan> = Result.success(ActionPlan.Empty),
    initialMode: RoutingMode = RoutingMode.Simple,
) : LlmRouter {
    override val id: String = "fake-router"
    override val displayName: String = "Fake Router"
    override val role: ProviderRole = ProviderRole.QuickCommand
    override val isLocal: Boolean = true
    override val isReady: StateFlow<Boolean> = MutableStateFlow(true)
    override val currentMode: MutableStateFlow<RoutingMode> = MutableStateFlow(initialMode)
    override val availableProviders: StateFlow<List<ProviderSummary>> =
        MutableStateFlow(
            listOf(
                ProviderSummary(
                    id = id,
                    displayName = displayName,
                    role = role,
                    isLocal = isLocal,
                    isReady = true,
                ),
            ),
        )

    public val plannedCommands: MutableList<PlanContext> = mutableListOf()

    public fun setPlanResult(result: Result<ActionPlan>) {
        planResult = result
    }

    override suspend fun prepare(): Result<Unit> = Result.success(Unit)

    override suspend fun plan(context: PlanContext): Result<ActionPlan> {
        plannedCommands += context
        return planResult
    }

    override suspend fun forceMode(mode: RoutingMode?) {
        currentMode.value = mode ?: RoutingMode.Simple
    }
}

public class FakeSpeechRecognizer(
    private var events: List<RecognitionEvent> = emptyList(),
) : SpeechRecognizer {
    override val id: String = "fake-stt"
    override val displayName: String = "Fake STT"
    override val isLocal: Boolean = true
    override val isReady: StateFlow<Boolean> = MutableStateFlow(true)

    override fun supportedLanguages(): Set<AppLanguage> = setOf(AppLanguage.En, AppLanguage.Ru)

    override suspend fun prepare(): Result<Unit> = Result.success(Unit)

    override fun listen(language: AppLanguage): Flow<RecognitionEvent> = flowOf(*events.toTypedArray())

    override suspend fun cancel() = Unit

    public fun setEvents(newEvents: List<RecognitionEvent>) {
        events = newEvents
    }
}

public class FakeSpeaker : Speaker {
    public val said: MutableList<Pair<String, AppLanguage>> = mutableListOf()

    override suspend fun say(
        text: String,
        language: AppLanguage,
    ) {
        said += text to language
    }

    override suspend fun stop() = Unit
}

public class FakeActionExecutor(
    public var nextResult: ExecutionResult = ExecutionResult.Success,
) : ActionExecutor {
    public val executedPlans: MutableList<ActionPlan> = mutableListOf()

    override fun observeProgress(): Flow<ExecutionProgress> = emptyFlow()

    override suspend fun execute(plan: ActionPlan, snapshot: ScreenSnapshot): ExecutionResult {
        executedPlans += plan
        return nextResult
    }
}

public class FakeToolRegistry(
    private var schemaToReturn: ToolSchema = ToolSchema(emptyList()),
    private var invokeResult: ToolResult = ToolResult.Ok(),
) : ToolRegistry {
    public val invokedCalls: MutableList<ToolCall> = mutableListOf()

    override fun schemaForLlm(mode: ModeManager.Mode, includeDeprecated: Boolean): ToolSchema = schemaToReturn

    override suspend fun invoke(call: ToolCall): ToolResult {
        invokedCalls += call
        return invokeResult
    }
}

public class FakeScreenStateProvider(
    private var screenState: ScreenState = ScreenState("", null, emptyList(), null),
) : ScreenStateProvider {
    override suspend fun currentSnapshot(): ScreenSnapshot = ScreenSnapshot(
        screenId = "fake-snapshot",
        timestamp = 0L,
        windowGeneration = 0L,
        appPackage = "",
        activityName = null,
        elements = emptyList(),
        truncated = false,
        totalVisible = 0,
    )

    @Deprecated("Use currentSnapshot()")
    override suspend fun currentState(): ScreenState = screenState
}

public class FakeServiceController(
    initialState: ServiceState = ServiceState.Idle,
    initialRoutingMode: RoutingMode = RoutingMode.Simple,
) : ServiceController {
    override val state: MutableStateFlow<ServiceState> = MutableStateFlow(initialState)
    override val routingMode: MutableStateFlow<RoutingMode> = MutableStateFlow(initialRoutingMode)

    override suspend fun start() = Unit

    override suspend fun stop() = Unit

    override suspend fun processText(
        text: String,
        language: AppLanguage,
    ) = Unit
}

public class FakeSettingsRepository(
    languageValue: AppLanguage = AppLanguage.Ru,
    routingMode: RoutingMode? = null,
) : SettingsRepository {
    override val language: MutableStateFlow<AppLanguage> = MutableStateFlow(languageValue)
    override val preferOfflineStt: MutableStateFlow<Boolean> = MutableStateFlow(true)
    override val useGpuBackend: MutableStateFlow<Boolean> = MutableStateFlow(false)
    override val preferredRouterMode: MutableStateFlow<RoutingMode?> = MutableStateFlow(routingMode)
    override val activeSpeechRecognizerId: MutableStateFlow<String> = MutableStateFlow("fake-stt")
    override val onboardingCompleted: MutableStateFlow<Boolean> = MutableStateFlow(false)

    override suspend fun setLanguage(lang: AppLanguage) {
        language.value = lang
    }

    override suspend fun setPreferOfflineStt(value: Boolean) {
        preferOfflineStt.value = value
    }

    override suspend fun setUseGpuBackend(value: Boolean) {
        useGpuBackend.value = value
    }

    override suspend fun setPreferredRouterMode(mode: RoutingMode?) {
        preferredRouterMode.value = mode
    }

    override suspend fun setActiveSpeechRecognizerId(id: String) {
        activeSpeechRecognizerId.value = id
    }

    override suspend fun setOnboardingCompleted(value: Boolean) {
        onboardingCompleted.value = value
    }
}

public class FakeModelRepository : ModelRepository {
    override val models: MutableStateFlow<Map<String, ModelStatus>> = MutableStateFlow(emptyMap())

    override fun descriptor(id: String): ModelDescriptor = error("Not implemented for tests")

    override fun allDescriptors(): List<ModelDescriptor> = emptyList()

    override suspend fun download(id: String): Result<Unit> = Result.success(Unit)

    override suspend fun cancelDownload(id: String): Result<Unit> = Result.success(Unit)

    override suspend fun importFrom(
        id: String,
        fileBytes: ByteArray,
    ): Result<Unit> = Result.success(Unit)

    override suspend fun remove(id: String): Result<Unit> = Result.success(Unit)

    override fun pathOf(id: String): String? = null
}
