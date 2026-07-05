package com.voiceagent.domain.model

public object FeatureFlags {
    @Volatile
    public var useNewToolSchema: Boolean = true

    @Volatile
    public var useCanonicalFunctionGemmaPrompt: Boolean = true
}
