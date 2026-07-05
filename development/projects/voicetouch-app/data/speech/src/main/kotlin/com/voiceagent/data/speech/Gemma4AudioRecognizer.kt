package com.voiceagent.data.speech

import com.voiceagent.domain.model.AppLanguage
import com.voiceagent.domain.model.RecognitionEvent
import com.voiceagent.domain.port.SpeechRecognizer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

public class Gemma4AudioRecognizer
@Inject
constructor() : SpeechRecognizer {
    override val id: String = "gemma4-audio-skeleton"
    override val displayName: String = "Gemma4 audio (skeleton)"
    override val isLocal: Boolean = true
    private val readiness: MutableStateFlow<Boolean> = MutableStateFlow(false)
    override val isReady: StateFlow<Boolean> = readiness

    override fun supportedLanguages(): Set<AppLanguage> = setOf(AppLanguage.En, AppLanguage.Ru)

    // TODO(phase2): Integrate MediaPipe/Gemma native streaming audio input once API is stable.
    override suspend fun prepare(): Result<Unit> = Result.failure(
        NotImplementedError(
            "Phase 2: использовать нативный audio input Gemma 4 E2B, когда MediaPipe API его стабилизирует",
        ),
    )

    // TODO(phase2): Implement real-time decoding and partial/final event emission.
    override fun listen(language: AppLanguage): Flow<RecognitionEvent> = throw NotImplementedError(
        "Phase 2: использовать нативный audio input Gemma 4 E2B, когда MediaPipe API его стабилизирует",
    )

    // TODO(phase2): Add graceful cancellation support for active recognition session.
    override suspend fun cancel(): Unit = throw NotImplementedError(
        "Phase 2: использовать нативный audio input Gemma 4 E2B, когда MediaPipe API его стабилизирует",
    )
}
