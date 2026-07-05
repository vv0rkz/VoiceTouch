package com.voiceagent.data.llm.routing

import com.voiceagent.domain.model.AppLanguage
import com.voiceagent.domain.model.ProviderRole

public object CommandComplexityClassifier {
    private val ruConnectors = listOf(" и ", " потом", " затем", " после", " а затем", " и потом", " а также")
    private val enConnectors = listOf(" and ", " then", " after that", " afterwards", " next")
    private val commandVerbs =
        setOf(
            "open",
            "press",
            "click",
            "scroll",
            "type",
            "go",
            "find",
            "send",
            "select",
            "turn",
            "открой",
            "нажми",
            "кликни",
            "прокрути",
            "введи",
            "перейди",
            "найди",
            "отправь",
            "выбери",
            "включи",
            "выключи",
            "wait",
            "подожди",
            "stop",
        )

    public fun classify(
        text: String,
        language: AppLanguage,
    ): ProviderRole {
        val normalized = " ${text.trim().lowercase()} "
        val tokens = normalized.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        val connectorDetected =
            when (language) {
                AppLanguage.Ru -> ruConnectors.any { normalized.contains(it) }
                AppLanguage.En -> enConnectors.any { normalized.contains(it) }
            }
        val verbCount = tokens.count { token -> commandVerbs.contains(token) }
        val simple = tokens.size <= 6 && verbCount <= 1 && !connectorDetected
        return if (simple) ProviderRole.QuickCommand else ProviderRole.AgenticReasoning
    }
}
