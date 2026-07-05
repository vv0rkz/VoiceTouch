package com.voiceagent.data.speech

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.core.content.ContextCompat
import com.voiceagent.domain.model.AppLanguage
import com.voiceagent.domain.model.RecognitionEvent
import com.voiceagent.domain.model.RecognitionFailure
import com.voiceagent.domain.model.whisperCode
import com.voiceagent.domain.port.SpeechRecognizer
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.File
import javax.inject.Inject

public class WhisperSpeechRecognizer
@Inject
constructor(
    @ApplicationContext private val ctx: Context,
) : SpeechRecognizer {
    override val id: String = "whisper-tiny-local"
    override val displayName: String = "Whisper tiny (on-device)"
    override val isLocal: Boolean = true
    private val _isReady: MutableStateFlow<Boolean> = MutableStateFlow(false)
    override val isReady: StateFlow<Boolean> = _isReady

    private var recognizer: Any? = null
    private var activeRecord: AudioRecord? = null
    private var activeJob: Job? = null
    @Volatile
    private var activeSession: ActiveSession? = null

    override fun supportedLanguages(): Set<AppLanguage> = setOf(AppLanguage.En, AppLanguage.Ru)

    override suspend fun prepare(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            Timber.tag(TAG).d("Preparing Whisper recognizer")
            val modelDir = File(ctx.filesDir, "models/whisper-tiny")
            ensureWhisperModelFiles(modelDir)
            recognizer = createRecognizer(modelDir)
            _isReady.value = true
            Timber.tag(TAG).d("Whisper recognizer prepared")
        }.onFailure {
            _isReady.value = false
            Timber.tag(TAG).w(it, "Whisper recognizer prepare failed")
        }
    }

    override fun listen(language: AppLanguage): Flow<RecognitionEvent> = callbackFlow {
        Timber.tag(TAG).d("Starting Whisper listening language=%s", language)
        if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            Timber.tag(TAG).w("Whisper listening failed: microphone permission denied")
            trySend(RecognitionEvent.Failed(RecognitionFailure.PermissionDenied))
            close()
            return@callbackFlow
        }
        val localRecognizer = recognizer
        if (localRecognizer == null) {
            Timber.tag(TAG).w("Whisper listening failed: recognizer not ready")
            trySend(RecognitionEvent.Failed(RecognitionFailure.ModelNotReady))
            close()
            return@callbackFlow
        }

        val sampleRate = 16_000
        val minBuffer =
            AudioRecord.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            )
        if (minBuffer <= 0) {
            Timber.tag(TAG).w("Whisper listening failed: invalid min buffer=%d", minBuffer)
            trySend(RecognitionEvent.Failed(RecognitionFailure.AudioError))
            close()
            return@callbackFlow
        }

        val record =
            AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                minBuffer * 2,
            )
        activeRecord = record
        val pcmBuffer = ShortArray(1600)
        val allSamples = ArrayList<Float>(sampleRate * 8)
        val rmsHistory = ArrayList<Float>()
        val session =
            ActiveSession(
                recognizer = localRecognizer,
                language = language,
                record = record,
                allSamples = allSamples,
                emit = { event -> trySend(event) },
                closeFlow = { close() },
            )
        activeSession = session
        trySend(RecognitionEvent.Started)
        record.startRecording()

        activeJob =
            launch(Dispatchers.Default) {
                while (isActive) {
                    val read = record.read(pcmBuffer, 0, pcmBuffer.size)
                    if (read <= 0) continue
                    val frame = FloatArray(read)
                    var rmsAccumulator = 0.0
                    for (i in 0 until read) {
                        val normalized = pcmBuffer[i] / 32768.0f
                        frame[i] = normalized
                        rmsAccumulator += normalized * normalized
                    }
                    frame.forEach { allSamples += it }
                    val rms = kotlin.math.sqrt(rmsAccumulator / read).toFloat()
                    rmsHistory += rms
                    if (detectEndOfSpeech(rmsHistory, silenceMs = 3_000L)) {
                        finalizeSession(session)
                        break
                    }
                }
            }

        awaitClose {
            Timber.tag(TAG).d("Stopping Whisper listening")
            runCatching { record.stop() }
            runCatching { record.release() }
            activeRecord = null
            activeJob?.cancel()
            activeJob = null
            if (activeSession === session) {
                activeSession = null
            }
        }
    }

    override suspend fun finishCapture() {
        withContext(Dispatchers.Default) {
            val session = activeSession ?: return@withContext
            Timber.tag(TAG).d("Whisper finish_capture requested")
            finalizeSession(session)
        }
    }

    override suspend fun cancel() {
        withContext(Dispatchers.Default) {
            Timber.tag(TAG).d("Cancelling Whisper recognizer")
            activeJob?.cancel()
            activeJob = null
            runCatching { activeRecord?.stop() }
            runCatching { activeRecord?.release() }
            activeRecord = null
            activeSession = null
        }
    }

    private companion object {
        const val TAG = "WhisperSpeech"
    }

    private fun ensureWhisperModelFiles(modelDir: File) {
        val encoder = File(modelDir, "encoder.int8.onnx")
        val decoder = File(modelDir, "decoder.int8.onnx")
        val tokens = File(modelDir, "tokens.txt")
        if (encoder.exists() && decoder.exists() && tokens.exists()) return

        modelDir.mkdirs()
        copyAssetToFile("models/whisper-tiny/encoder.int8.onnx", encoder)
        copyAssetToFile("models/whisper-tiny/decoder.int8.onnx", decoder)
        copyAssetToFile("models/whisper-tiny/tokens.txt", tokens)
    }

    private fun copyAssetToFile(
        assetPath: String,
        target: File,
    ) {
        if (target.exists()) return
        ctx.assets.open(assetPath).use { input ->
            target.outputStream().use { output -> input.copyTo(output) }
        }
    }

    private fun createRecognizer(modelDir: File): Any {
        val recognizerClass = Class.forName("com.k2fsa.sherpa.onnx.OfflineRecognizer")
        val featureConfigClass = Class.forName("com.k2fsa.sherpa.onnx.FeatureConfig")
        val whisperConfigClass = Class.forName("com.k2fsa.sherpa.onnx.OfflineWhisperModelConfig")
        val modelConfigClass = Class.forName("com.k2fsa.sherpa.onnx.OfflineModelConfig")
        val recognizerConfigClass = Class.forName("com.k2fsa.sherpa.onnx.OfflineRecognizerConfig")
        val assetManagerClass = Class.forName("android.content.res.AssetManager")

        val featureConfig = featureConfigClass.getDeclaredConstructor().newInstance().apply {
            setProperty("sampleRate", 16_000)
            setProperty("featureDim", 80)
            setProperty("dither", 0f)
        }
        val whisperConfig = whisperConfigClass.getDeclaredConstructor().newInstance().apply {
            setProperty("encoder", File(modelDir, "encoder.int8.onnx").absolutePath)
            setProperty("decoder", File(modelDir, "decoder.int8.onnx").absolutePath)
            setProperty("language", "")
            setProperty("task", "transcribe")
            setProperty("tailPaddings", -1)
            setProperty("enableTokenTimestamps", false)
            setProperty("enableSegmentTimestamps", false)
        }
        val modelConfig = modelConfigClass.getDeclaredConstructor().newInstance().apply {
            setProperty("whisper", whisperConfig)
            setProperty("tokens", File(modelDir, "tokens.txt").absolutePath)
            setProperty("numThreads", 1)
            setProperty("debug", false)
            setProperty("provider", "cpu")
        }
        val recognizerConfig = recognizerConfigClass.getDeclaredConstructor().newInstance().apply {
            setProperty("featConfig", featureConfig)
            setProperty("modelConfig", modelConfig)
            setProperty("decodingMethod", "greedy_search")
            setProperty("maxActivePaths", 4)
        }
        return recognizerClass
            .getDeclaredConstructor(assetManagerClass, recognizerConfigClass)
            .newInstance(null, recognizerConfig)
    }

    private fun decodeSamples(
        localRecognizer: Any,
        samples: FloatArray,
        language: AppLanguage,
    ): String {
        val stream = localRecognizer.javaClass.getMethod("createStream").invoke(localRecognizer)
        val acceptWaveform =
            stream.javaClass.methods.firstOrNull { method ->
                method.name == "acceptWaveform" && method.parameterTypes.size == 2
            } ?: return ""
        acceptWaveform.invoke(stream, samples, 16_000)

        val decodeMethod = localRecognizer.javaClass.methods.firstOrNull { it.name == "decode" } ?: return ""
        decodeMethod.invoke(localRecognizer, stream)

        val resultMethod =
            localRecognizer.javaClass.methods.firstOrNull { it.name == "getResult" }
                ?: return ""
        val resultObj = resultMethod.invoke(localRecognizer, stream) ?: return ""
        val textField =
            resultObj.javaClass.methods.firstOrNull { it.name == "getText" || it.name == "text" } ?: return ""
        language.whisperCode() // Kept for explicit per-session language use in future API evolution.
        return textField
            .invoke(resultObj)
            ?.toString()
            .orEmpty()
            .trim()
    }

    private fun finalizeSession(session: ActiveSession) {
        synchronized(session) {
            if (session.finalized) return
            session.finalized = true
        }
        runCatching { session.record.stop() }
        val text = decodeSamples(session.recognizer, session.allSamples.toFloatArray(), session.language)
        Timber.tag(TAG).d("Whisper final text=%s", text)
        if (text.isNotBlank()) {
            session.emit(RecognitionEvent.Final(text))
        } else {
            session.emit(RecognitionEvent.Failed(RecognitionFailure.NoMatch))
        }
        session.emit(RecognitionEvent.Ended)
        session.closeFlow()
    }

    private data class ActiveSession(
        val recognizer: Any,
        val language: AppLanguage,
        val record: AudioRecord,
        val allSamples: MutableList<Float>,
        val emit: (RecognitionEvent) -> Unit,
        val closeFlow: () -> Unit,
        var finalized: Boolean = false,
    )
}

private fun Any.setProperty(
    property: String,
    value: Any,
) {
    val setterName = "set${property.replaceFirstChar { it.titlecase() }}"
    val setter = javaClass.methods.firstOrNull { method ->
        method.name == setterName && method.parameterTypes.size == 1
    } ?: error("Missing setter $setterName on ${javaClass.name}")
    setter.invoke(this, value)
}
