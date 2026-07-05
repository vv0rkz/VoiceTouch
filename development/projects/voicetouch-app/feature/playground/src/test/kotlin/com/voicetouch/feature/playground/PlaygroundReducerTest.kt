package com.voicetouch.feature.playground

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test

class PlaygroundReducerTest {
    @Test
    fun updateInput_changes_text() {
        val state = PlaygroundState.initial(emptyList())
        val reduced = reducePlayground(state, PlaygroundIntent.UpdateInput("abc"))
        assertThat(reduced.inputText).isEqualTo("abc")
    }

    @Test
    fun submit_sets_executing_true() {
        val state = PlaygroundState.initial(emptyList())
        val reduced = reducePlayground(state, PlaygroundIntent.Submit)
        assertThat(reduced.isExecuting).isTrue()
    }

    @Test
    fun clear_empties_log() {
        val state = PlaygroundState.initial(emptyList()).copy(log = listOf(PlaygroundLogEntry.Failed("x")))
        val reduced = reducePlayground(state, PlaygroundIntent.Clear)
        assertThat(reduced.log).isEmpty()
    }
}
