package com.voiceagent.data.models.di

import com.voiceagent.data.models.FileModelRepository
import com.voiceagent.domain.port.ModelRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
public abstract class ModelsModule {
    @Binds
    @Singleton
    public abstract fun bindModelRepository(impl: FileModelRepository): ModelRepository

    public companion object {
        @Provides
        @Singleton
        public fun provideOkHttpClient(): OkHttpClient = OkHttpClient
            .Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()
    }
}
