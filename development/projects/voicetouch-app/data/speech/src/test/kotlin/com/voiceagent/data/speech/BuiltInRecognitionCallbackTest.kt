package com.voiceagent.data.speech

import android.speech.SpeechRecognizer
import com.google.common.truth.Truth.assertThat
import com.voiceagent.domain.model.RecognitionEvent
import com.voiceagent.domain.model.RecognitionFailure
import org.junit.jupiter.api.Test

class BuiltInRecognitionCallbackTest {
    @Test
    fun `emits partial and final through callback adapter`() {
        val events = mutableListOf<RecognitionEvent>()
        var closed = false
        val callback =
            BuiltInRecognitionCallback(
                emit = { events += it },
                close = { closed = true },
            )

        callback.onReady()
        callback.onPartial("hel")
        callback.onFinal("hello")

        assertThat(events)
            .containsExactly(
                RecognitionEvent.Started,
                RecognitionEvent.Partial("hel"),
                RecognitionEvent.Final("hello"),
            ).inOrder()
        assertThat(closed).isTrue()
    }

    @Test
    fun `maps android error codes`() {
        val failure = SpeechRecognizer.ERROR_SPEECH_TIMEOUT.toFailure()
        assertThat(failure).isEqualTo(com.voiceagent.domain.model.RecognitionFailure.Timeout)

        val clientFailure = SpeechRecognizer.ERROR_CLIENT.toFailure()
        assertThat(clientFailure).isEqualTo(RecognitionFailure.Unknown("android_error_client"))
    }
}
