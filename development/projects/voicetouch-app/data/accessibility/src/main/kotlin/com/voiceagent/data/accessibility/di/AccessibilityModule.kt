package com.voiceagent.data.accessibility.di

import com.voiceagent.data.accessibility.AccessibilityActionExecutor
import com.voiceagent.data.accessibility.AccessibilityScreenStateProvider
import com.voiceagent.domain.port.ActionExecutor
import com.voiceagent.domain.port.ScreenStateProvider
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
public abstract class AccessibilityModule {
    @Binds
    public abstract fun bindExecutor(impl: AccessibilityActionExecutor): ActionExecutor

    @Binds
    public abstract fun bindScreenState(impl: AccessibilityScreenStateProvider): ScreenStateProvider
}
