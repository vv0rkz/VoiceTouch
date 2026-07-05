package com.voiceagent.feature.onboarding

import com.google.common.truth.Truth.assertThat
import com.voiceagent.domain.model.ExecutionResult
import com.voiceagent.domain.usecase.ProcessingStep
import org.junit.jupiter.api.Test

class OnboardingTryItMapperTest {
    @Test
    fun `executed completed maps to success`() {
        val result = mapProcessingStep(
            step = ProcessingStep.Executed(ExecutionResult.Completed(emptyList())),
            current = TryItResult.Failed("x"),
        )

        assertThat(result).isEqualTo(TryItResult.Success)
    }

    @Test
    fun `executed aborted maps to failed with reason`() {
        val result = mapProcessingStep(
            step = ProcessingStep.Executed(ExecutionResult.Aborted("not possible")),
            current = TryItResult.Success,
        )

        assertThat(result).isEqualTo(TryItResult.Failed("not possible"))
    }

    @Test
    fun `failed step maps to failed with reason`() {
        val result = mapProcessingStep(
            step = ProcessingStep.Failed("router error"),
            current = TryItResult.Success,
        )

        assertThat(result).isEqualTo(TryItResult.Failed("router error"))
    }
}
