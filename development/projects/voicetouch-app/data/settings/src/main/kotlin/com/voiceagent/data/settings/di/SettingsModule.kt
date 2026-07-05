package com.voiceagent.data.settings.di

import com.voiceagent.data.settings.DefaultSettingsRepository
import com.voiceagent.domain.port.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
public abstract class SettingsModule {
    @Binds
    @Singleton
    public abstract fun bindSettingsRepository(impl: DefaultSettingsRepository): SettingsRepository
}
