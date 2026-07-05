package com.voiceagent.data.speech

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test

class VadTest {
    @Test
    fun `detectEndOfSpeech returns true when enough silence frames`() {
        val history = List(40) { 0.08f } + List(30) { 0.001f }
        assertThat(detectEndOfSpeech(history, silenceMs = 3_000L)).isTrue()
    }

    @Test
    fun `detectEndOfSpeech returns false when silence duration is shorter`() {
        val history = List(20) { 0.08f } + List(20) { 0.001f }
        assertThat(detectEndOfSpeech(history, silenceMs = 3_000L)).isFalse()
    }

    @Test
    fun `detectEndOfSpeech returns false when recent frame above threshold`() {
        val history = List(29) { 0.001f } + listOf(0.05f)
        assertThat(detectEndOfSpeech(history, silenceMs = 3_000L)).isFalse()
    }
}
