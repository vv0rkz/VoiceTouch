package com.voicetouch.feature.settings

import com.google.common.truth.Truth.assertThat
import com.voiceagent.domain.model.AppLanguage
import com.voiceagent.domain.model.RoutingMode
import org.junit.jupiter.api.Test

class SettingsReducerTest {
    @Test
    fun setLanguage_updates_state() {
        val state = SettingsState.initial()
        val reduced = reduceSettings(state, SettingsIntent.SetLanguage(AppLanguage.En))
        assertThat(reduced.language).isEqualTo(AppLanguage.En)
    }

    @Test
    fun setRouterMode_updates_state() {
        val state = SettingsState.initial()
        val reduced = reduceSettings(state, SettingsIntent.SetRouterMode(RoutingMode.Agentic))
        assertThat(reduced.preferredRouterMode).isEqualTo(RoutingMode.Agentic)
    }

    @Test
    fun toggleGpu_updates_state() {
        val state = SettingsState.initial().copy(useGpu = false)
        val reduced = reduceSettings(state, SettingsIntent.ToggleGpu(true))
        assertThat(reduced.useGpu).isTrue()
    }
}
