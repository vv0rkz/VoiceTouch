package com.voiceagent.data.llm.di

import com.voiceagent.data.llm.provider.FunctionGemmaProvider
import com.voiceagent.data.llm.provider.Gemma4Provider
import com.voiceagent.data.llm.routing.HeuristicLlmRouter
import com.voiceagent.domain.port.LlmProvider
import com.voiceagent.domain.port.LlmRouter
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
public abstract class LlmModule {
    @Binds
    @IntoSet
    public abstract fun bindFunctionGemma(impl: FunctionGemmaProvider): LlmProvider

    @Binds
    @IntoSet
    public abstract fun bindGemma4(impl: Gemma4Provider): LlmProvider

    @Binds
    public abstract fun bindRouter(impl: HeuristicLlmRouter): LlmRouter

    public companion object {
        @Provides
        @Singleton
        public fun provideDefaultProvider(router: HeuristicLlmRouter): LlmProvider = router
    }
}
