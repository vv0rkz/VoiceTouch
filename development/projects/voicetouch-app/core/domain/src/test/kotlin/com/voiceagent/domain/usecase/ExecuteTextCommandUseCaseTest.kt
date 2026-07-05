package com.voiceagent.domain.usecase

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.voiceagent.domain.fake.FakeActionExecutor
import com.voiceagent.domain.fake.FakeLlmRouter
import com.voiceagent.domain.fake.FakeScreenStateProvider
import com.voiceagent.domain.fake.FakeSettingsRepository
import com.voiceagent.domain.fake.FakeToolRegistry
import com.voiceagent.domain.model.ActionPlan
import com.voiceagent.domain.model.ExecutionResult
import com.voiceagent.domain.model.ModeManager
import com.voiceagent.domain.model.ToolCall
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class ExecuteTextCommandUseCaseTest {
    @Test
    fun `happy path emits all steps`() = runTest {
        val useCase =
            ExecuteTextCommandUseCase(
                router =
                FakeLlmRouter(
                    planResult =
                    Result.success(
                        ActionPlan(
                            snapshotId = "s1",
                            calls = listOf(ToolCall.TapByText("tap")),
                        ),
                    ),
                ),
                toolRegistry = FakeToolRegistry(),
                executor = FakeActionExecutor(ExecutionResult.Success),
                screenStateProvider = FakeScreenStateProvider(),
                settings = FakeSettingsRepository(),
                modeManager = ModeManager(),
            )

        useCase("tap button").test {
            assertThat(awaitItem()).isInstanceOf(ProcessingStep.Received::class.java)
            assertThat(awaitItem()).isInstanceOf(ProcessingStep.Routed::class.java)
            assertThat(awaitItem()).isInstanceOf(ProcessingStep.Planned::class.java)
            assertThat(awaitItem()).isInstanceOf(ProcessingStep.Executed::class.java)
            awaitComplete()
        }
    }

    @Test
    fun `failure path emits failed step when planning fails`() = runTest {
        val useCase =
            ExecuteTextCommandUseCase(
                router = FakeLlmRouter(planResult = Result.failure(IllegalStateException("router down"))),
                toolRegistry = FakeToolRegistry(),
                executor = FakeActionExecutor(),
                screenStateProvider = FakeScreenStateProvider(),
                settings = FakeSettingsRepository(),
                modeManager = ModeManager(),
            )

        useCase("tap button").test {
            skipItems(2)
            val failed = awaitItem() as ProcessingStep.Failed
            assertThat(failed.reason).contains("router down")
            awaitComplete()
        }
    }

    @Test
    fun `empty plan emits failed step`() = runTest {
        val useCase =
            ExecuteTextCommandUseCase(
                router = FakeLlmRouter(planResult = Result.success(ActionPlan.Empty)),
                toolRegistry = FakeToolRegistry(),
                executor = FakeActionExecutor(),
                screenStateProvider = FakeScreenStateProvider(),
                settings = FakeSettingsRepository(),
                modeManager = ModeManager(),
            )

        useCase("tap button").test {
            skipItems(2)
            val failed = awaitItem() as ProcessingStep.Failed
            assertThat(failed.reason).isEqualTo("No action was planned")
            awaitComplete()
        }
    }
}
