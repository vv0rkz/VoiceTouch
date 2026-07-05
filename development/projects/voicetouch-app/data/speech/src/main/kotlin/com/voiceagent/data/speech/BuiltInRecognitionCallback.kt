package com.voiceagent.data.speech

import com.voiceagent.domain.model.RecognitionEvent
import com.voiceagent.domain.model.RecognitionFailure

internal class BuiltInRecognitionCallback(
    private val emit: (RecognitionEvent) -> Unit,
    private val close: () -> Unit,
) {
    fun onReady() {
        emit(RecognitionEvent.Started)
    }

    fun onPartial(text: String) {
        if (text.isNotBlank()) {
            emit(RecognitionEvent.Partial(text))
        }
    }

    fun onFinal(text: String) {
        emit(RecognitionEvent.Final(text))
        close()
    }

    fun onEnded() {
        emit(RecognitionEvent.Ended)
    }

    fun onError(code: Int) {
        emit(RecognitionEvent.Failed(code.toFailure()))
        close()
    }
}

internal fun Int.toFailure(): RecognitionFailure = when (this) {
    android.speech.SpeechRecognizer.ERROR_AUDIO -> RecognitionFailure.AudioError
    android.speech.SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> RecognitionFailure.Timeout
    android.speech.SpeechRecognizer.ERROR_NO_MATCH -> RecognitionFailure.NoMatch
    android.speech.SpeechRecognizer.ERROR_CLIENT -> RecognitionFailure.Unknown("android_error_client")
    android.speech.SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> RecognitionFailure.PermissionDenied
    else -> RecognitionFailure.Unknown("android_error_$this")
}
