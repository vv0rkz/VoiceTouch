package com.voiceagent.data.llm.routing

import android.content.Context
import com.google.common.truth.Truth.assertThat
import com.voiceagent.data.llm.provider.FunctionGemmaProvider
import com.voiceagent.data.llm.provider.Gemma4Provider
import com.voiceagent.domain.model.ActionPlan
import com.voiceagent.domain.model.AppLanguage
import com.voiceagent.domain.model.ModeManager
import com.voiceagent.domain.model.ModelDescriptor
import com.voiceagent.domain.model.ModelStatus
import com.voiceagent.domain.model.PlanContext
import com.voiceagent.domain.model.RoutingMode
import com.voiceagent.domain.model.ScreenSnapshot
import com.voiceagent.domain.model.ToolCall
import com.voiceagent.domain.model.ToolSchema
import com.voiceagent.domain.model.VoiceCommand
import com.voiceagent.domain.port.ModelRepository
import com.voiceagent.domain.port.SettingsRepository
import io.mockk.mockk
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class HeuristicLlmRouterTest {
    @Test
    fun `cursor mode always uses gemma4`() = runTest {
        val settings = FakeSettingsRepository()
        val quick = FakeFunctionGemmaProvider(ActionPlan("cursor", listOf(ToolCall.CursorTap)), success = true)
        val agent = FakeGemma4Provider(ActionPlan("cursor", listOf(ToolCall.OpenApp("x"))), success = true)
        val router = HeuristicLlmRouter(quick, agent, settings)

        val result = router.plan(
            PlanContext(
                command = VoiceCommand("tap", AppLanguage.En, 1L),
                schema = ToolSchema(emptyList()),
                snapshot = null,
                mode = ModeManager.Mode.CURSOR,
            ),
        ).getOrThrow()

        assertThat(result.calls).containsExactly(ToolCall.OpenApp("x"))
        assertThat(router.currentMode.value).isEqualTo(RoutingMode.Agentic)
        assertThat(agent.lastContext?.mode).isEqualTo(ModeManager.Mode.CURSOR)
        assertThat(quick.lastContext).isNull()
    }

    @Test
    fun `normal mode plans with gemma4 and keeps snapshot`() = runTest {
        val settings = FakeSettingsRepository().apply { preferredRouterMode.value = RoutingMode.Simple }
        val quick = FakeFunctionGemmaProvider(ActionPlan("s1", listOf(ToolCall.OpenApp("clock"))), success = true)
        val agent = FakeGemma4Provider(ActionPlan("s1", listOf(ToolCall.OpenApp("settings"))), success = true)
        val router = HeuristicLlmRouter(quick, agent, settings)
        val snapshot = emptySnapshot("s1", elementsCount = 2)

        val result = router.plan(
            PlanContext(
                command = VoiceCommand("open app", AppLanguage.En, 1L),
                schema = ToolSchema(emptyList()),
                snapshot = snapshot,
                mode = ModeManager.Mode.NORMAL,
            ),
        ).getOrThrow()

        assertThat(result.calls).containsExactly(ToolCall.OpenApp("settings"))
        assertThat(agent.lastContext?.snapshot?.elements?.size).isEqualTo(2)
        assertThat(quick.lastContext).isNull()
    }

    @Test
    fun `back command is planned by provider not router shortcut`() = runTest {
        val settings = FakeSettingsRepository().apply { preferredRouterMode.value = RoutingMode.Simple }
        val quick = FakeFunctionGemmaProvider(ActionPlan("s1", listOf(ToolCall.OpenApp("clock"))), success = true)
        val agent = FakeGemma4Provider(ActionPlan("s1", listOf(ToolCall.Go(com.voiceagent.domain.model.NavTarget.back))), success = true)
        val router = HeuristicLlmRouter(quick, agent, settings)
        val snapshot = emptySnapshot("s1", elementsCount = 1)

        val result = router.plan(
            PlanContext(
                command = VoiceCommand("Нажми назад", AppLanguage.Ru, 1L),
                schema = ToolSchema(emptyList()),
                snapshot = snapshot,
                mode = ModeManager.Mode.NORMAL,
            ),
        ).getOrThrow()

        assertThat(result.calls).containsExactly(ToolCall.Go(com.voiceagent.domain.model.NavTarget.back))
        assertThat(agent.lastContext).isNotNull()
        assertThat(quick.lastContext).isNull()
    }

    @Test
    fun `simple routing mode still uses gemma4`() = runTest {
        val settings = FakeSettingsRepository().apply { preferredRouterMode.value = RoutingMode.Simple }
        val quick = FakeFunctionGemmaProvider(ActionPlan("s1", emptyList()), success = true)
        val agent = FakeGemma4Provider(
            actionPlan = ActionPlan("s1", listOf(ToolCall.Go(com.voiceagent.domain.model.NavTarget.back))),
            success = true,
            prepareSuccess = true,
        )
        val router = HeuristicLlmRouter(quick, agent, settings)

        val result = router.plan(
            PlanContext(
                command = VoiceCommand("go back", AppLanguage.En, 1L),
                schema = ToolSchema(emptyList()),
                snapshot = emptySnapshot("s1", elementsCount = 1),
                mode = ModeManager.Mode.NORMAL,
            ),
        ).getOrThrow()

        assertThat(result.calls).containsExactly(ToolCall.Go(com.voiceagent.domain.model.NavTarget.back))
        assertThat(quick.lastContext).isNull()
    }

    @Test
    fun `returns explicit error when gemma4 unavailable`() = runTest {
        val settings = FakeSettingsRepository().apply { preferredRouterMode.value = RoutingMode.Simple }
        val quick = FakeFunctionGemmaProvider(ActionPlan("s1", emptyList()), success = true)
        val agent = FakeGemma4Provider(
            actionPlan = ActionPlan("s1", listOf(ToolCall.OpenApp("settings"))),
            success = true,
            prepareSuccess = false,
        )
        val router = HeuristicLlmRouter(quick, agent, settings)

        val result = router.plan(
            PlanContext(
                command = VoiceCommand("do action", AppLanguage.En, 1L),
                schema = ToolSchema(emptyList()),
                snapshot = emptySnapshot("s1", elementsCount = 1),
                mode = ModeManager.Mode.NORMAL,
            ),
        )

        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()?.message.orEmpty()).contains("Gemma4 unavailable")
    }
}

private class FakeSettingsRepository : SettingsRepository {
    override val language: Flow<AppLanguage> = MutableStateFlow(AppLanguage.En)
    override val preferOfflineStt: Flow<Boolean> = MutableStateFlow(true)
    override val useGpuBackend: Flow<Boolean> = MutableStateFlow(false)
    override val preferredRouterMode: MutableStateFlow<RoutingMode?> = MutableStateFlow(null)
    override val activeSpeechRecognizerId: Flow<String> = MutableStateFlow("fake")
    override val onboardingCompleted: Flow<Boolean> = MutableStateFlow(false)
    override suspend fun setLanguage(lang: AppLanguage) = Unit
    override suspend fun setPreferOfflineStt(value: Boolean) = Unit
    override suspend fun setUseGpuBackend(value: Boolean) = Unit
    override suspend fun setPreferredRouterMode(mode: RoutingMode?) {
        preferredRouterMode.value = mode
    }
    override suspend fun setActiveSpeechRecognizerId(id: String) = Unit
    override suspend fun setOnboardingCompleted(value: Boolean) = Unit
}

private class FakeModelRepository : ModelRepository {
    override val models: StateFlow<Map<String, ModelStatus>> = MutableStateFlow(emptyMap())
    override fun descriptor(id: String): ModelDescriptor = error("unused")
    override fun allDescriptors(): List<ModelDescriptor> = emptyList()
    override suspend fun download(id: String): Result<Unit> = Result.success(Unit)
    override suspend fun cancelDownload(id: String): Result<Unit> = Result.success(Unit)
    override suspend fun importFrom(id: String, fileBytes: ByteArray): Result<Unit> = Result.success(Unit)
    override suspend fun remove(id: String): Result<Unit> = Result.success(Unit)
    override fun pathOf(id: String): String? = "/tmp/$id.task"
}

private class FakeFunctionGemmaProvider(
    private val actionPlan: ActionPlan,
    private val success: Boolean,
) : FunctionGemmaProvider(mockk<Context>(relaxed = true), FakeModelRepository(), FakeSettingsRepository()) {
    var lastContext: PlanContext? = null
    override suspend fun prepare(): Result<Unit> = Result.success(Unit)
    override suspend fun plan(context: PlanContext): Result<ActionPlan> {
        lastContext = context
        return if (success) Result.success(actionPlan) else Result.failure(IllegalStateException("fg failed"))
    }
}

private class FakeGemma4Provider(
    private val actionPlan: ActionPlan,
    private val success: Boolean,
    private val prepareSuccess: Boolean = true,
) : Gemma4Provider(mockk<Context>(relaxed = true), FakeModelRepository(), FakeSettingsRepository()) {
    var lastContext: PlanContext? = null
    override suspend fun prepare(): Result<Unit> =
        if (prepareSuccess) Result.success(Unit) else Result.failure(IllegalStateException("gemma-4-e2b model not installed"))

    override suspend fun plan(context: PlanContext): Result<ActionPlan> {
        lastContext = context
        return if (success) Result.success(actionPlan) else Result.failure(IllegalStateException("g4 failed"))
    }
}

private fun emptySnapshot(id: String, elementsCount: Int): ScreenSnapshot = ScreenSnapshot(
    screenId = id,
    timestamp = 1L,
    windowGeneration = 1L,
    appPackage = "pkg",
    activityName = "Act",
    elements = List(elementsCount) { index ->
        com.voiceagent.domain.model.ScreenElement(
            id = index + 1,
            type = com.voiceagent.domain.model.ElementType.BUTTON,
            label = "b$index",
            actions = setOf(com.voiceagent.domain.model.ElementAction.TAP),
            state = com.voiceagent.domain.model.ElementState(),
            bounds = com.voiceagent.domain.model.Rect(0, 0, 1, 1),
        )
    },
    truncated = false,
    totalVisible = elementsCount,
)
