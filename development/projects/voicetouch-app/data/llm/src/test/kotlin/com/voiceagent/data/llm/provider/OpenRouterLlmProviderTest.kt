package com.voiceagent.data.llm.provider

import com.google.common.truth.Truth.assertThat
import com.voiceagent.domain.model.AppLanguage
import com.voiceagent.domain.model.ModeManager
import com.voiceagent.domain.model.PlanContext
import com.voiceagent.domain.model.RoutingMode
import com.voiceagent.domain.model.ToolDescriptor
import com.voiceagent.domain.model.ToolSchema
import com.voiceagent.domain.model.VoiceCommand
import com.voiceagent.domain.port.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class OpenRouterLlmProviderTest {
    private lateinit var server: MockWebServer

    @BeforeEach
    fun setUp() {
        server = MockWebServer()
        server.start()
    }

    @AfterEach
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `plan parses tool calls from response`() = runTest {
        server.enqueue(
            MockResponse().setBody(
                """{"choices":[{"message":{"content":"ok","tool_calls":[{"function":{"name":"click"}}]}}]}""",
            ),
        )
        val provider =
            OpenRouterLlmProvider(
                settings = FakeSettings("sk-test"),
                baseUrl = server.url("/").toString().removeSuffix("/"),
            )

        val result =
            provider
                .plan(
                    PlanContext(
                        command = VoiceCommand("click ok", AppLanguage.En, 1L),
                        schema = ToolSchema(listOf(ToolDescriptor("click", "Click", emptyList()))),
                        snapshot = null,
                        mode = ModeManager.Mode.NORMAL,
                    ),
                ).getOrThrow()

        assertThat(result.calls.first()).isEqualTo(com.voiceagent.domain.model.ToolCall.NotFound("openrouter tool click not mapped"))
    }
}

private class FakeSettings(
    private val key: String,
) : SettingsRepository {
    override val language: Flow<AppLanguage> = MutableStateFlow(AppLanguage.En)
    override val preferOfflineStt: Flow<Boolean> = MutableStateFlow(true)
    override val useGpuBackend: Flow<Boolean> = MutableStateFlow(false)
    override val preferredRouterMode: Flow<RoutingMode?> = MutableStateFlow(null)
    override val activeSpeechRecognizerId: Flow<String> = MutableStateFlow(key)
    override val onboardingCompleted: Flow<Boolean> = MutableStateFlow(false)

    override suspend fun setLanguage(lang: AppLanguage) = Unit

    override suspend fun setPreferOfflineStt(value: Boolean) = Unit

    override suspend fun setUseGpuBackend(value: Boolean) = Unit

    override suspend fun setPreferredRouterMode(mode: RoutingMode?) = Unit

    override suspend fun setActiveSpeechRecognizerId(id: String) = Unit

    override suspend fun setOnboardingCompleted(value: Boolean) = Unit
}
