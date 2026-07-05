package com.voiceagent.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.voiceagent.domain.fake.FakeActionExecutor
import com.voiceagent.domain.fake.FakeLlmRouter
import com.voiceagent.domain.fake.FakeScreenStateProvider
import com.voiceagent.domain.fake.FakeSettingsRepository
import com.voiceagent.domain.fake.FakeSpeaker
import com.voiceagent.domain.fake.FakeSpeechRecognizer
import com.voiceagent.domain.fake.FakeToolRegistry
import com.voiceagent.domain.model.ActionPlan
import com.voiceagent.domain.model.AppLanguage
import com.voiceagent.domain.model.ErrorCode
import com.voiceagent.domain.model.ExecutionResult
import com.voiceagent.domain.model.ModeManager
import com.voiceagent.domain.model.RecognitionEvent
import com.voiceagent.domain.model.RecognitionFailure
import com.voiceagent.domain.model.ToolCall
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class ProcessVoiceCommandUseCaseTest {
    @Test
    fun `happy path executes plan and confirms`() = runTest {
        val recognizer =
            FakeSpeechRecognizer(
                events = listOf(RecognitionEvent.Final(text = "open settings")),
            )
        val router =
            FakeLlmRouter(
                planResult =
                Result.success(
                    ActionPlan(
                        snapshotId = "s1",
                        calls = listOf(ToolCall.OpenApp("settings")),
                    ),
                ),
            )
        val executor =
            FakeActionExecutor(
                nextResult = ExecutionResult.Success,
            )
        val speaker = FakeSpeaker()
        val useCase =
            ProcessVoiceCommandUseCase(
                recognizer = recognizer,
                router = router,
                toolRegistry = FakeToolRegistry(),
                executor = executor,
                screenStateProvider = FakeScreenStateProvider(),
                speaker = speaker,
                settings = FakeSettingsRepository(languageValue = AppLanguage.Ru),
                modeManager = ModeManager(),
            )

        val result = useCase()

        assertThat(result).isEqualTo(ExecutionResult.Success)
        assertThat(executor.executedPlans).hasSize(1)
        assertThat(speaker.said.last().first).isEqualTo("Готово")
    }

    @Test
    fun `failure path on recognition failure returns error`() = runTest {
        val recognizer =
            FakeSpeechRecognizer(
                events = listOf(RecognitionEvent.Failed(RecognitionFailure.Timeout)),
            )
        val useCase =
            ProcessVoiceCommandUseCase(
                recognizer = recognizer,
                router = FakeLlmRouter(),
                toolRegistry = FakeToolRegistry(),
                executor = FakeActionExecutor(),
                screenStateProvider = FakeScreenStateProvider(),
                speaker = FakeSpeaker(),
                settings = FakeSettingsRepository(languageValue = AppLanguage.Ru),
                modeManager = ModeManager(),
            )

        val result = useCase()

        assertThat(result).isEqualTo(ExecutionResult.Error(ErrorCode.INTERNAL, "Timeout"))
    }
}
