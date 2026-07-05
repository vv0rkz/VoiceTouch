package com.voiceagent.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.voiceagent.domain.fake.FakeSettingsRepository
import com.voiceagent.domain.model.AppLanguage
import com.voiceagent.domain.model.ProviderRole
import com.voiceagent.domain.model.RoutingMode
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class SettingsUseCasesTest {
    @Test
    fun `set language updates repository`() = runTest {
        val settings = FakeSettingsRepository()
        val useCase = SetLanguageUseCase(settings)

        useCase(AppLanguage.En)

        assertThat(settings.language.value).isEqualTo(AppLanguage.En)
    }

    @Test
    fun `set router mode preference supports null and forced`() = runTest {
        val settings = FakeSettingsRepository()
        val useCase = SetRouterModePreferenceUseCase(settings)

        useCase(RoutingMode.Forced(ProviderRole.AgenticReasoning))
        assertThat(settings.preferredRouterMode.value).isEqualTo(RoutingMode.Forced(ProviderRole.AgenticReasoning))

        useCase(null)
        assertThat(settings.preferredRouterMode.value).isNull()
    }

    @Test
    fun `set active speech recognizer updates id`() = runTest {
        val settings = FakeSettingsRepository()
        val useCase = SetActiveSpeechRecognizerUseCase(settings)

        useCase("offline-whisper")

        assertThat(settings.activeSpeechRecognizerId.value).isEqualTo("offline-whisper")
    }
}
