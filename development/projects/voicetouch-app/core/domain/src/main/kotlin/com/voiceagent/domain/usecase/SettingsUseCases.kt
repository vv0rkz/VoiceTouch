package com.voiceagent.domain.usecase

import com.voiceagent.domain.model.AppLanguage
import com.voiceagent.domain.model.RoutingMode
import com.voiceagent.domain.port.SettingsRepository
import javax.inject.Inject

public class SetLanguageUseCase
@Inject
constructor(
    private val settings: SettingsRepository,
) {
    public suspend operator fun invoke(lang: AppLanguage) {
        settings.setLanguage(lang)
    }
}

public class SetRouterModePreferenceUseCase
@Inject
constructor(
    private val settings: SettingsRepository,
) {
    public suspend operator fun invoke(mode: RoutingMode?) {
        settings.setPreferredRouterMode(mode)
    }
}

public class SetActiveSpeechRecognizerUseCase
@Inject
constructor(
    private val settings: SettingsRepository,
) {
    public suspend operator fun invoke(id: String) {
        settings.setActiveSpeechRecognizerId(id)
    }
}
