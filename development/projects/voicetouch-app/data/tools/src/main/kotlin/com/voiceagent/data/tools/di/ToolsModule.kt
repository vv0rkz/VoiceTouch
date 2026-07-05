package com.voiceagent.data.tools.di

import com.voiceagent.data.tools.DefaultToolRegistry
import com.voiceagent.domain.port.ToolRegistry
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
public abstract class ToolsModule {
    @Binds
    public abstract fun bindToolRegistry(impl: DefaultToolRegistry): ToolRegistry
}
