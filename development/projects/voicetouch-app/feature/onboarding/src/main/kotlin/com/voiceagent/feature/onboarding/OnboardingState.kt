package com.voiceagent.feature.onboarding

import com.voiceagent.domain.model.AppLanguage
import com.voiceagent.domain.model.ModelDescriptor
import com.voiceagent.domain.model.ModelStatus

public data class OnboardingState(
    val language: AppLanguage = AppLanguage.En,
    val accessibilityEnabled: Boolean = false,
    val models: Map<String, ModelStatus> = emptyMap(),
    val modelDescriptors: List<ModelDescriptor> = emptyList(),
    val micPermissionGranted: Boolean = false,
    val notifPermissionGranted: Boolean = false,
)

public sealed interface TryItResult {
    public data object Success : TryItResult

    public data class Failed(val reason: String) : TryItResult

    public data object NoMicPermission : TryItResult

    public data object NoAccessibility : TryItResult

    public data object NoModels : TryItResult
}

public sealed interface TryItProgress {
    public data object Listening : TryItProgress

    public data class Partial(val text: String) : TryItProgress

    public data class Recognized(val text: String) : TryItProgress

    public data object Planning : TryItProgress

    public data object Executing : TryItProgress
}
