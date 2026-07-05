package com.voiceagent.data.llm.routing

import com.google.common.truth.Truth.assertThat
import com.voiceagent.domain.model.AppLanguage
import com.voiceagent.domain.model.ProviderRole
import org.junit.jupiter.api.Test

class CommandComplexityClassifierTest {
    @Test
    fun `classifier has balanced ru and en examples`() {
        val cases =
            listOf(
                "open settings" to ProviderRole.QuickCommand,
                "press back" to ProviderRole.QuickCommand,
                "scroll down and click next" to ProviderRole.AgenticReasoning,
                "open chrome then search weather" to ProviderRole.AgenticReasoning,
                "открой настройки" to ProviderRole.QuickCommand,
                "нажми назад" to ProviderRole.QuickCommand,
                "открой почту и потом отправь письмо" to ProviderRole.AgenticReasoning,
                "найди контакт а затем позвони" to ProviderRole.AgenticReasoning,
                "click" to ProviderRole.QuickCommand,
                "open app and then scroll and click" to ProviderRole.AgenticReasoning,
            )
        cases.forEach { (text, expected) ->
            val lang = if (text.any { it.code > 127 }) AppLanguage.Ru else AppLanguage.En
            assertThat(CommandComplexityClassifier.classify(text, lang)).isEqualTo(expected)
        }
    }
}
