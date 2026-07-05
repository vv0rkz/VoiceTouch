package com.voiceagent.service

import com.voiceagent.domain.port.ServiceController
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
public abstract class ServiceModule {
    @Binds
    public abstract fun bindController(impl: VoiceSessionController): ServiceController
}
