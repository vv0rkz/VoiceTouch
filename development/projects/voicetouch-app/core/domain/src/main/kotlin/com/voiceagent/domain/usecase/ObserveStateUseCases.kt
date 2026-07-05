package com.voiceagent.domain.usecase

import com.voiceagent.domain.model.RoutingMode
import com.voiceagent.domain.model.ServiceState
import com.voiceagent.domain.port.ServiceController
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

public class ObserveServiceStateUseCase
@Inject
constructor(
    private val controller: ServiceController,
) {
    public operator fun invoke(): StateFlow<ServiceState> = controller.state
}

public class ObserveRoutingModeUseCase
@Inject
constructor(
    private val controller: ServiceController,
) {
    public operator fun invoke(): StateFlow<RoutingMode> = controller.routingMode
}
