package com.voiceagent.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.voiceagent.domain.fake.FakeServiceController
import com.voiceagent.domain.model.RoutingMode
import com.voiceagent.domain.model.ServiceState
import org.junit.jupiter.api.Test

class ObserveUseCasesTest {
    @Test
    fun `observe service state returns controller state`() {
        val controller = FakeServiceController(initialState = ServiceState.Listening)
        val useCase = ObserveServiceStateUseCase(controller)

        assertThat(useCase().value).isEqualTo(ServiceState.Listening)
    }

    @Test
    fun `observe routing mode returns controller mode`() {
        val controller = FakeServiceController(initialRoutingMode = RoutingMode.Agentic)
        val useCase = ObserveRoutingModeUseCase(controller)

        assertThat(useCase().value).isEqualTo(RoutingMode.Agentic)
    }
}
