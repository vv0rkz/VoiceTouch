package com.voicetouch.feature.dashboard

import com.google.common.truth.Truth.assertThat
import com.voiceagent.domain.model.ServiceState
import org.junit.jupiter.api.Test

class DashboardReducerTest {
    @Test
    fun dismissError_resets_error_to_idle() {
        val state = DashboardState.initial().copy(serviceState = ServiceState.Error("boom"))
        val reduced = reduceDashboard(state, DashboardIntent.DismissError)
        assertThat(reduced.serviceState).isEqualTo(ServiceState.Idle)
    }

    @Test
    fun dismissError_keeps_idle_unchanged() {
        val state = DashboardState.initial()
        val reduced = reduceDashboard(state, DashboardIntent.DismissError)
        assertThat(reduced).isEqualTo(state)
    }

    @Test
    fun openSettings_intent_does_not_mutate_state() {
        val state = DashboardState.initial().copy(isReady = false)
        val reduced = reduceDashboard(state, DashboardIntent.OpenSettings)
        assertThat(reduced).isEqualTo(state)
    }
}
