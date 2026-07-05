package com.voiceagent.data.speech

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import com.voiceagent.domain.model.AppLanguage
import com.voiceagent.domain.model.RecognitionEvent
import com.voiceagent.domain.model.RecognitionFailure
import com.voiceagent.domain.model.tag
import com.voiceagent.domain.port.SpeechRecognizer
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject
import android.speech.SpeechRecognizer as AndroidSpeechRecognizer

public class AndroidBuiltInSpeechRecognizer
@Inject
constructor(
    @ApplicationContext private val ctx: Context,
) : SpeechRecognizer {
    override val id: String = "android-builtin"
    override val displayName: String = "Android built-in"
    override val isLocal: Boolean = Build.VERSION.SDK_INT >= 33
    private val _isReady: MutableStateFlow<Boolean> = MutableStateFlow(false)
    override val isReady: StateFlow<Boolean> = _isReady

    private var recognizer: AndroidSpeechRecognizer? = null
    private val mainHandler: Handler = Handler(Looper.getMainLooper())
    @Volatile
    private var gracefulFinishRequested: Boolean = false

    override fun supportedLanguages(): Set<AppLanguage> = setOf(AppLanguage.En, AppLanguage.Ru)

    override suspend fun prepare(): Result<Unit> = withContext(Dispatchers.Main) {
        runCatching {
            Timber.tag(TAG).d("Preparing Android built-in recognizer")
            if (!AndroidSpeechRecognizer.isRecognitionAvailable(ctx)) {
                error("SpeechRecognizer unavailable")
            }
            recognizer = AndroidSpeechRecognizer.createSpeechRecognizer(ctx)
            _isReady.value = true
            Timber.tag(TAG).d("Android built-in recognizer prepared")
        }.onFailure {
            _isReady.value = false
            Timber.tag(TAG).w(it, "Android built-in recognizer prepare failed")
        }
    }

    override fun listen(language: AppLanguage): Flow<RecognitionEvent> = callbackFlow {
        Timber.tag(TAG).d("Starting Android built-in listening language=%s", language)
        gracefulFinishRequested = false
        val sr =
            recognizer ?: run {
                Timber.tag(TAG).w("Android built-in recognizer not prepared")
                trySend(RecognitionEvent.Failed(RecognitionFailure.ModelNotReady))
                close()
                return@callbackFlow
            }
        var terminalDispatched = false

        val listener =
            object : RecognitionListener {
                val callback =
                    BuiltInRecognitionCallback(
                        emit = { trySend(it) },
                        close = { close() },
                    )

                override fun onReadyForSpeech(params: Bundle?) {
                    Timber.tag(TAG).d("Android built-in ready for speech")
                    callback.onReady()
                }

                override fun onBeginningOfSpeech() = Unit

                override fun onRmsChanged(rmsdB: Float) = Unit

                override fun onBufferReceived(buffer: ByteArray?) = Unit

                override fun onEndOfSpeech() {
                    callback.onEnded()
                }

                override fun onError(error: Int) {
                    if (error == AndroidSpeechRecognizer.ERROR_CLIENT && gracefulFinishRequested) {
                        Timber.tag(TAG).d("Android client error after graceful finish; treating as no match")
                        terminalDispatched = true
                        callback.onError(AndroidSpeechRecognizer.ERROR_NO_MATCH)
                        return
                    }
                    Timber.tag(TAG).w("Android built-in recognition error=%d", error)
                    terminalDispatched = true
                    callback.onError(error)
                }

                override fun onResults(results: Bundle?) {
                    val text = results.extractBestText()
                    Timber.tag(TAG).d("Android built-in final text=%s", text)
                    terminalDispatched = true
                    callback.onFinal(text)
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val text = partialResults.extractBestText()
                    Timber.tag(TAG).d("Android built-in partial text=%s", text)
                    callback.onPartial(text)
                }

                override fun onEvent(
                    eventType: Int,
                    params: Bundle?,
                ) = Unit
            }
        val intent =
            Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, language.tag())
                putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            }
        mainHandler.post {
            runCatching {
                sr.setRecognitionListener(listener)
                sr.startListening(intent)
            }.onFailure {
                Timber.tag(TAG).w(it, "Android built-in startListening failed")
                trySend(RecognitionEvent.Failed(RecognitionFailure.AudioError))
                close()
            }
        }

        awaitClose {
            Timber.tag(TAG).d("Stopping Android built-in listening")
            mainHandler.post {
                runCatching { sr.setRecognitionListener(null) }
                if (!terminalDispatched) {
                    if (gracefulFinishRequested) {
                        runCatching { sr.stopListening() }
                    } else {
                        runCatching { sr.cancel() }
                    }
                }
            }
            gracefulFinishRequested = false
        }
    }

    override suspend fun finishCapture() {
        withContext(Dispatchers.Main) {
            gracefulFinishRequested = true
            Timber.tag(TAG).d("Finishing Android built-in recognition")
            recognizer?.stopListening()
        }
    }

    override suspend fun cancel() {
        withContext(Dispatchers.Main) {
            Timber.tag(TAG).d("Cancelling Android built-in recognizer")
            recognizer?.cancel()
        }
    }

    private companion object {
        const val TAG = "AndroidSpeech"
    }
}

private fun Bundle?.extractBestText(): String {
    val list = this?.getStringArrayList(AndroidSpeechRecognizer.RESULTS_RECOGNITION)
    return list?.firstOrNull().orEmpty()
}
