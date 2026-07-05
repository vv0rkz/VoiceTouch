package com.voicetouch.voiceagent

import android.app.Application
import com.voiceagent.domain.port.LlmRouter
import com.voiceagent.domain.port.SpeechRecognizer
import com.voicetouch.core.common.coroutines.ApplicationScope
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltAndroidApp
class VoiceAgentApp : Application() {
    @Inject
    @ApplicationScope
    lateinit var appScope: CoroutineScope

    @Inject
    lateinit var router: LlmRouter

    @Inject
    lateinit var recognizer: SpeechRecognizer

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) Timber.plant(Timber.DebugTree())
        appScope.launch { recognizer.prepare() }
        appScope.launch { router.prepare() }
    }
}
