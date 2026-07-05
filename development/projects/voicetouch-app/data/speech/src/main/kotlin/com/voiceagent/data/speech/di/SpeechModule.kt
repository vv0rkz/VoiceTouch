package com.voiceagent.data.speech.di

import com.voiceagent.data.speech.AndroidBuiltInSpeechRecognizer
import com.voiceagent.data.speech.AndroidTextToSpeaker
import com.voiceagent.data.speech.DefaultSpeechRecognizerRegistry
import com.voiceagent.data.speech.WhisperSpeechRecognizer
import com.voiceagent.domain.port.Speaker
import com.voiceagent.domain.port.SpeechRecognizer
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
public abstract class SpeechModule {
    @Binds
    @IntoSet
    public abstract fun bindWhisper(impl: WhisperSpeechRecognizer): SpeechRecognizer

    @Binds
    @IntoSet
    public abstract fun bindAndroid(impl: AndroidBuiltInSpeechRecognizer): SpeechRecognizer

    @Binds
    public abstract fun bindSpeaker(impl: AndroidTextToSpeaker): Speaker

    public companion object {
        @Provides
        @Singleton
        public fun provideActiveRecognizer(registry: DefaultSpeechRecognizerRegistry): SpeechRecognizer = // Prefer Android built-in for stable PTT UX; settings-driven runtime switching can come next.
            registry.available.firstOrNull { it.id == "android-builtin" }
                ?: registry.available.first { it.id == "whisper-tiny-local" }
    }
}
