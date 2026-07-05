package com.voiceagent.service

import android.content.Context
import com.google.common.truth.Truth.assertThat
import com.voiceagent.domain.model.ActionPlan
import com.voiceagent.domain.model.AppLanguage
import com.voiceagent.domain.model.ExecutionResult
import com.voiceagent.domain.model.ModeManager
import com.voiceagent.domain.model.PlanContext
import com.voiceagent.domain.model.ProviderRole
import com.voiceagent.domain.model.ProviderSummary
import com.voiceagent.domain.model.RecognitionEvent
import com.voiceagent.domain.model.RecognitionFailure
import com.voiceagent.domain.model.RoutingMode
import com.voiceagent.domain.model.ScreenSnapshot
import com.voiceagent.domain.model.ServiceState
import com.voiceagent.domain.model.ToolCall
import com.voiceagent.domain.model.ToolResult
import com.voiceagent.domain.model.ToolSchema
import com.voiceagent.domain.port.ActionExecutor
import com.voiceagent.domain.port.ExecutionProgress
import com.voiceagent.domain.port.LlmRouter
import com.voiceagent.domain.port.ScreenStateProvider
import com.voiceagent.domain.port.SettingsRepository
import com.voiceagent.domain.port.Speaker
import com.voiceagent.domain.port.SpeechRecognizer
import com.voiceagent.domain.port.ToolRegistry
import com.voiceagent.overlay.OverlayPhase
import com.voiceagent.overlay.OverlayStateStore
import io.mockk.mockk
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.channels.trySendBlocking
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class VoiceSessionControllerTest {
    @Test
    fun `stop during listening switches to idle and cancels recognizer`() = runBlocking {
        val recognizer = BlockingSpeechRecognizer()
        val controller = newController(recognizer = recognizer)

        controller.start()
        delay(80)
        assertThat(controller.state.value).isEqualTo(ServiceState.Listening)

        controller.stop()

        assertThat(controller.state.value).isEqualTo(ServiceState.Idle)
        assertThat(recognizer.cancelCalled).isTrue()
    }

    @Test
    fun `empty plan keeps service idle`() = runBlocking {
        val recognizer = BlockingSpeechRecognizer()
        val controller = newController(
            recognizer = recognizer,
            router = TestRouter(Result.success(ActionPlan.Empty)),
        )

        controller.processText("непонятно", AppLanguage.Ru)

        assertThat(controller.state.value).isEqualTo(ServiceState.Idle)
    }

    @Test
    fun `clarification keeps orb in confused state and not done`() = runBlocking {
        val overlay = OverlayStateStore()
        val recognizer = BlockingSpeechRecognizer()
        val controller = newController(
            recognizer = recognizer,
            router = TestRouter(Result.success(ActionPlan(snapshotId = "", calls = listOf(ToolCall.Clarify("Уточните"))))),
            executor = TestExecutor(ExecutionResult.Clarification("Уточните действие")),
            overlayStore = overlay,
        )

        controller.processText("выполни", AppLanguage.Ru)

        assertThat(controller.state.value).isEqualTo(ServiceState.Idle)
        assertThat(overlay.state.value.phase).isEqualTo(OverlayPhase.CONFUSED)
        assertThat(overlay.state.value.bubbleText).contains("Уточните")
    }

    @Test
    fun `finish requested before start is applied after session starts`() = runBlocking {
        val recognizer = FinishAwareSpeechRecognizer()
        val controller = newController(recognizer = recognizer)

        controller.finishCapture()
        controller.start()
        delay(120)

        assertThat(recognizer.finishCaptureCalled).isTrue()
        controller.stop()
        assertThat(controller.state.value).isEqualTo(ServiceState.Idle)
    }

    @Test
    fun `ended before failed does not keep listening forever`() = runBlocking {
        val recognizer = FinishAwareSpeechRecognizer(emitEndedBeforeFailure = true)
        val controller = newController(recognizer = recognizer)

        controller.start()
        delay(80)
        controller.finishCapture()
        delay(150)

        assertThat(controller.state.value).isEqualTo(ServiceState.Idle)
        assertThat(recognizer.finishCaptureCalled).isTrue()
    }

    private fun newController(
        recognizer: SpeechRecognizer,
        router: TestRouter = TestRouter(),
        executor: TestExecutor = TestExecutor(),
        overlayStore: OverlayStateStore = OverlayStateStore(),
    ): VoiceSessionController = VoiceSessionController(
        recognizer = recognizer,
        router = router,
        toolRegistry = TestToolRegistry(),
        executor = executor,
        screenStateProvider = TestScreenStateProvider(),
        speaker = TestSpeaker(),
        settings = TestSettings(),
        modeManager = ModeManager(),
        overlayStateStore = overlayStore,
        ctx = mockk<Context>(relaxed = true),
    )
}

private class BlockingSpeechRecognizer : SpeechRecognizer {
    override val id: String = "test-block"
    override val displayName: String = "Test Blocking"
    override val isLocal: Boolean = true
    override val isReady: StateFlow<Boolean> = MutableStateFlow(true)
    var cancelCalled: Boolean = false

    override fun supportedLanguages(): Set<AppLanguage> = setOf(AppLanguage.En, AppLanguage.Ru)

    override suspend fun prepare(): Result<Unit> = Result.success(Unit)

    override fun listen(language: AppLanguage): Flow<RecognitionEvent> = callbackFlow {
        trySend(RecognitionEvent.Started)
        awaitClose { }
    }

    override suspend fun cancel() {
        cancelCalled = true
    }
}

private class FinishAwareSpeechRecognizer(
    private val emitEndedBeforeFailure: Boolean = false,
) : SpeechRecognizer {
    override val id: String = "finish-aware"
    override val displayName: String = "Finish Aware"
    override val isLocal: Boolean = true
    override val isReady: StateFlow<Boolean> = MutableStateFlow(true)
    var cancelCalled: Boolean = false
    var finishCaptureCalled: Boolean = false
    private var sink: ((RecognitionEvent) -> Unit)? = null
    private var closeSink: (() -> Unit)? = null

    override fun supportedLanguages(): Set<AppLanguage> = setOf(AppLanguage.En, AppLanguage.Ru)

    override suspend fun prepare(): Result<Unit> = Result.success(Unit)

    override fun listen(language: AppLanguage): Flow<RecognitionEvent> = callbackFlow {
        sink = { event -> trySendBlocking(event) }
        closeSink = { close() }
        trySend(RecognitionEvent.Started)
        awaitClose {
            sink = null
            closeSink = null
        }
    }

    override suspend fun finishCapture() {
        finishCaptureCalled = true
        if (emitEndedBeforeFailure) sink?.invoke(RecognitionEvent.Ended)
        sink?.invoke(RecognitionEvent.Failed(RecognitionFailure.NoMatch))
        closeSink?.invoke()
    }

    override suspend fun cancel() {
        cancelCalled = true
        closeSink?.invoke()
    }
}

private class TestRouter(
    private var nextPlan: Result<ActionPlan> = Result.success(ActionPlan.Empty),
) : LlmRouter {
    override val id: String = "test-router"
    override val displayName: String = "Test Router"
    override val role: ProviderRole = ProviderRole.QuickCommand
    override val isLocal: Boolean = true
    override val isReady: StateFlow<Boolean> = MutableStateFlow(true)
    override val currentMode: StateFlow<RoutingMode> = MutableStateFlow(RoutingMode.Simple)
    override val availableProviders: StateFlow<List<ProviderSummary>> = MutableStateFlow(emptyList())

    override suspend fun prepare(): Result<Unit> = Result.success(Unit)

    override suspend fun plan(context: PlanContext): Result<ActionPlan> = nextPlan

    override suspend fun forceMode(mode: RoutingMode?) = Unit
}

private class TestExecutor(
    private val result: ExecutionResult = ExecutionResult.Success,
) : ActionExecutor {
    override fun observeProgress(): Flow<ExecutionProgress> = emptyFlow()

    override suspend fun execute(plan: ActionPlan, snapshot: ScreenSnapshot): ExecutionResult = result
}

private class TestSpeaker : Speaker {
    override suspend fun say(text: String, language: AppLanguage) = Unit
    override suspend fun stop() = Unit
}

private class TestToolRegistry : ToolRegistry {
    override fun schemaForLlm(mode: ModeManager.Mode, includeDeprecated: Boolean): ToolSchema = ToolSchema(emptyList())
    override suspend fun invoke(call: ToolCall): ToolResult = ToolResult.Ok()
}

private class TestScreenStateProvider : ScreenStateProvider {
    override suspend fun currentSnapshot(): ScreenSnapshot = ScreenSnapshot(
        screenId = "s1",
        timestamp = 1L,
        windowGeneration = 0L,
        appPackage = "pkg",
        activityName = null,
        elements = emptyList(),
        truncated = false,
        totalVisible = 0,
    )

    override suspend fun currentState() = throw UnsupportedOperationException("legacy")
}

private class TestSettings : SettingsRepository {
    override val language: Flow<AppLanguage> = flowOf(AppLanguage.Ru)
    override val preferOfflineStt: Flow<Boolean> = flowOf(true)
    override val useGpuBackend: Flow<Boolean> = flowOf(false)
    override val preferredRouterMode: Flow<RoutingMode?> = flowOf(null)
    override val activeSpeechRecognizerId: Flow<String> = flowOf("test")
    override val onboardingCompleted: Flow<Boolean> = flowOf(false)
    override suspend fun setLanguage(lang: AppLanguage) = Unit
    override suspend fun setPreferOfflineStt(value: Boolean) = Unit
    override suspend fun setUseGpuBackend(value: Boolean) = Unit
    override suspend fun setPreferredRouterMode(mode: RoutingMode?) = Unit
    override suspend fun setActiveSpeechRecognizerId(id: String) = Unit
    override suspend fun setOnboardingCompleted(value: Boolean) = Unit
}
