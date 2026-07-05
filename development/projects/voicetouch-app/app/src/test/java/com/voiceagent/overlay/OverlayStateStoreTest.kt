package com.voiceagent.overlay

import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class OverlayStateStoreTest {
    @Test
    fun `show and hide control visibility`() {
        val store = OverlayStateStore()

        store.show()
        assertThat(store.state.value.isVisible).isTrue()

        store.hide()
        assertThat(store.state.value.isVisible).isFalse()
        assertThat(store.state.value.phase).isEqualTo(OverlayPhase.IDLE)
    }

    @Test
    fun `phase and bubble updates are applied`() {
        val store = OverlayStateStore()

        store.setPhase(OverlayPhase.LISTENING, "I hear you")
        store.setPressing(true)
        store.pulseCue("executing")

        val state = store.state.value
        assertThat(state.phase).isEqualTo(OverlayPhase.LISTENING)
        assertThat(state.bubbleText).isEqualTo("I hear you")
        assertThat(state.isPressing).isTrue()
        assertThat(state.cueText).isEqualTo("executing")
        assertThat(state.cuePulseToken).isEqualTo(1L)
    }

    @Test
    fun `show confused pins message in orb state`() {
        val store = OverlayStateStore()

        store.showConfused("Need clarification", ttlMs = 5_000)

        val state = store.state.value
        assertThat(state.phase).isEqualTo(OverlayPhase.CONFUSED)
        assertThat(state.bubbleText).isEqualTo("Need clarification")
    }

    @Test
    fun `show confused clears bubble after ttl`() = runBlocking {
        val store = OverlayStateStore()

        store.showConfused("Need clarification", ttlMs = 20)
        delay(80)

        val state = store.state.value
        assertThat(state.phase).isEqualTo(OverlayPhase.IDLE)
        assertThat(state.bubbleText).isEmpty()
    }
}
