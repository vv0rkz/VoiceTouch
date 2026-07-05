package com.voiceagent.data.speech

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.voiceagent.domain.model.AppLanguage
import com.voiceagent.domain.model.tag
import com.voiceagent.domain.port.Speaker
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import kotlin.coroutines.resume

public class AndroidTextToSpeaker
@Inject
constructor(
    @ApplicationContext private val ctx: Context,
) : Speaker {
    private var tts: TextToSpeech? = null

    override suspend fun say(
        text: String,
        language: AppLanguage,
    ) {
        val engine = ensureTts()
        withContext(Dispatchers.Main) {
            suspendCancellableCoroutine<Unit> { continuation ->
                val utteranceId = UUID.randomUUID().toString()
                engine.language = Locale.forLanguageTag(language.tag())
                engine.setOnUtteranceProgressListener(
                    object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) = Unit

                        override fun onDone(utteranceId: String?) {
                            continuation.resume(Unit)
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            continuation.resume(Unit)
                        }

                        override fun onError(
                            utteranceId: String?,
                            errorCode: Int,
                        ) {
                            continuation.resume(Unit)
                        }
                    },
                )
                engine.speak(text, TextToSpeech.QUEUE_FLUSH, Bundle(), utteranceId)
            }
        }
    }

    override suspend fun stop() {
        withContext(Dispatchers.Main) {
            tts?.stop()
        }
    }

    private suspend fun ensureTts(): TextToSpeech = tts ?: withContext(Dispatchers.Main) {
        suspendCancellableCoroutine { continuation ->
            lateinit var created: TextToSpeech
            created =
                TextToSpeech(ctx) { status ->
                    if (status == TextToSpeech.SUCCESS) {
                        tts = created
                        continuation.resume(created)
                    } else {
                        continuation.resume(created)
                    }
                }
        }
    }
}
