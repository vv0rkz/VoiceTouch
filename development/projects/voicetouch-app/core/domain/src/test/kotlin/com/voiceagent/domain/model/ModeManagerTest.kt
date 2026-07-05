package com.voiceagent.domain.model

import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class ModeManagerTest {
    @Test
    fun `default mode is normal`() {
        val manager = ModeManager()
        assertThat(manager.current()).isEqualTo(ModeManager.Mode.NORMAL)
    }

    @Test
    fun `set cursor true and false updates current mode`() = runTest {
        val manager = ModeManager()
        manager.setCursor(true)
        assertThat(manager.current()).isEqualTo(ModeManager.Mode.CURSOR)
        manager.setCursor(false)
        assertThat(manager.current()).isEqualTo(ModeManager.Mode.NORMAL)
    }

    @Test
    fun `set cursor true twice remains cursor`() = runTest {
        val manager = ModeManager()
        manager.setCursor(true)
        manager.setCursor(true)
        assertThat(manager.current.value).isEqualTo(ModeManager.Mode.CURSOR)
    }
}
