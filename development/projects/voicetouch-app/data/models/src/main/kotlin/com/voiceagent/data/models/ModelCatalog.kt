package com.voiceagent.data.models

import com.voiceagent.domain.model.ModelDescriptor

public object ModelCatalog {
    public val FunctionGemma: ModelDescriptor = ModelDescriptor(
        id = "functiongemma",
        displayName = "FunctionGemma 270M",
        sourceUrl = "https://huggingface.co/Thorge-AI/functiongemma-270m-it-mobile-actions.litertlm/resolve/main/mobile-actions_q8_ekv1024.litertlm",
        expectedSizeBytes = 284_426_240L,
        sha256 = null,
        targetFileName = "functiongemma.litertlm",
    )

    public val Gemma4E2B: ModelDescriptor = ModelDescriptor(
        id = "gemma-4-e2b",
        displayName = "Gemma 4 E2B",
        sourceUrl = "https://huggingface.co/litert-community/gemma-4-E2B-it-litert-lm/resolve/main/gemma-4-E2B-it.litertlm",
        expectedSizeBytes = 2_773_468_928L,
        sha256 = null,
        targetFileName = "gemma-4-e2b.litertlm",
    )

    public val All: List<ModelDescriptor> = listOf(FunctionGemma, Gemma4E2B)
}
