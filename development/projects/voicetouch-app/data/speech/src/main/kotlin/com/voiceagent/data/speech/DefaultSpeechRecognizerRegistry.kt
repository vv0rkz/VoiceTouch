package com.voiceagent.data.speech

import com.voiceagent.domain.port.SettingsRepository
import com.voiceagent.domain.port.SpeechRecognizer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

public class DefaultSpeechRecognizerRegistry
@Inject
constructor(
    providers: Set<@JvmSuppressWildcards SpeechRecognizer>,
    private val settings: SettingsRepository,
) {
    public val available: List<SpeechRecognizer> = providers.toList()

    public val active: Flow<SpeechRecognizer> =
        settings.activeSpeechRecognizerId.map { id ->
            available.firstOrNull { it.id == id } ?: available.first { it.id == "whisper-tiny-local" }
        }
}
