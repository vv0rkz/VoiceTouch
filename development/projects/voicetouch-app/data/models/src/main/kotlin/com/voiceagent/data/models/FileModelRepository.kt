package com.voiceagent.data.models

import android.content.Context
import com.voiceagent.domain.model.ModelDescriptor
import com.voiceagent.domain.model.ModelStatus
import com.voiceagent.domain.port.ModelRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody
import okio.buffer
import okio.source
import timber.log.Timber
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import java.util.zip.ZipFile
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs

@Singleton
public class FileModelRepository private constructor(
    private val client: OkHttpClient,
    modelsRoot: File,
    descriptorList: List<ModelDescriptor>,
) : ModelRepository {
    @Inject
    public constructor(
        @ApplicationContext ctx: Context,
        client: OkHttpClient,
    ) : this(
        client = client,
        modelsRoot = File(ctx.filesDir, "models"),
        descriptorList = ModelCatalog.All,
    )

    internal constructor(
        modelsRoot: File,
        client: OkHttpClient,
        descriptorList: List<ModelDescriptor>,
        @Suppress("UNUSED_PARAMETER") testOnly: Boolean,
    ) : this(
        client = client,
        modelsRoot = modelsRoot,
        descriptorList = descriptorList,
    )

    private val modelsDir: File = modelsRoot.also { it.mkdirs() }
    private val descriptors: List<ModelDescriptor> = descriptorList
    private val descriptorsById: Map<String, ModelDescriptor> = descriptorList.associateBy { it.id }
    private val activeCalls: ConcurrentHashMap<String, Call> = ConcurrentHashMap()
    private val cancelledDownloads: MutableSet<String> = ConcurrentHashMap.newKeySet()
    private val _models: MutableStateFlow<Map<String, ModelStatus>> = MutableStateFlow(emptyMap())
    override val models: StateFlow<Map<String, ModelStatus>> = _models

    init {
        refreshInstalledStatuses()
    }

    override fun descriptor(id: String): ModelDescriptor = requireNotNull(descriptorsById[id]) { "Unknown model id: $id" }

    override fun allDescriptors(): List<ModelDescriptor> = descriptors

    override suspend fun download(id: String): Result<Unit> = withContext(Dispatchers.IO) {
        val model = runCatching { descriptor(id) }.getOrElse { return@withContext Result.failure(it) }
        val target = File(modelsDir, model.targetFileName)
        val part = File(modelsDir, "${model.targetFileName}.part")
        val previousStatus = models.value[id]

        Timber.tag(TAG).d(
            "Download requested id=%s targetExists=%s partExists=%s status=%s",
            id,
            target.exists(),
            part.exists(),
            previousStatus?.javaClass?.simpleName,
        )

        if (isInstalled(model, target)) {
            Timber.tag(TAG).d("Model already installed id=%s path=%s size=%d", id, target.absolutePath, target.length())
            updateStatus(model.id, ModelStatus.Installed(target.absolutePath, target.length()))
            return@withContext Result.success(Unit)
        }
        if (target.exists()) {
            Timber.tag(TAG).w("Deleting invalid target model id=%s path=%s size=%d", id, target.absolutePath, target.length())
            target.delete()
        }
        if (previousStatus is ModelStatus.Failed && part.exists()) {
            Timber.tag(TAG).w("Deleting partial file before retry id=%s size=%d", id, part.length())
            part.delete()
        }
        if (part.exists() && isLikelyComplete(model, part)) {
            Timber.tag(TAG).w("Deleting likely corrupt complete partial id=%s size=%d", id, part.length())
            part.delete()
        }

        runCatching {
            val existingBytes = part.takeIf { it.exists() }?.length() ?: 0L
            val expected = model.expectedSizeBytes
            Timber.tag(TAG).d(
                "Starting model download id=%s url=%s existingBytes=%d expectedBytes=%d",
                model.id,
                model.sourceUrl,
                existingBytes,
                expected,
            )
            updateStatus(
                model.id,
                ModelStatus.Downloading(progressOf(existingBytes, expected), existingBytes, expected),
            )

            var lastProgressNanos = 0L
            val progressClient =
                client
                    .newBuilder()
                    .addNetworkInterceptor(
                        ProgressInterceptor { bytesRead, totalBytes ->
                            val now = System.nanoTime()
                            if (now - lastProgressNanos < 200_000_000L &&
                                bytesRead != totalBytes
                            ) {
                                return@ProgressInterceptor
                            }
                            lastProgressNanos = now
                            updateStatus(
                                model.id,
                                ModelStatus.Downloading(
                                    progress = progressOf(bytesRead, totalBytes),
                                    bytesDownloaded = bytesRead,
                                    totalBytes = totalBytes,
                                ),
                            )
                        },
                    ).build()

            val requestBuilder = Request.Builder().url(model.sourceUrl)
            if (existingBytes > 0L) requestBuilder.header("Range", "bytes=$existingBytes-")
            val request = requestBuilder.build()

            val call = progressClient.newCall(request)
            activeCalls[model.id] = call
            try {
                call.execute().use { response ->
                    Timber.tag(TAG).d(
                        "Model download response id=%s http=%d contentLength=%d",
                        model.id,
                        response.code,
                        response.body?.contentLength() ?: -1,
                    )
                    if (!response.isSuccessful) error("Download failed: HTTP ${response.code}")
                    val append = existingBytes > 0L && response.code == 206
                    val totalBytes = totalFrom(response, existingBytes)
                    writeResponseBody(part, requireNotNull(response.body), append)

                    val finalSize = part.length()
                    Timber.tag(TAG).d("Model download body written id=%s size=%d total=%d", model.id, finalSize, totalBytes)
                    updateStatus(
                        model.id,
                        ModelStatus.Downloading(progressOf(finalSize, totalBytes), finalSize, totalBytes),
                    )
                }
            } finally {
                activeCalls.remove(model.id, call)
            }

            if (model.sha256 != null) {
                val actual = sha256(part)
                check(actual.equals(model.sha256, ignoreCase = true)) {
                    "SHA-256 mismatch for ${model.id}"
                }
            }
            validateModelFile(model, part)

            if (target.exists()) target.delete()
            check(part.renameTo(target)) { "Cannot rename ${part.name} to ${target.name}" }
            Timber.tag(TAG).d("Model installed id=%s path=%s size=%d", model.id, target.absolutePath, target.length())
            updateStatus(model.id, ModelStatus.Installed(target.absolutePath, target.length()))
        }.onFailure {
            Timber.tag(TAG).w(it, "Model download failed id=%s partSize=%d", model.id, part.takeIf { file -> file.exists() }?.length() ?: 0L)
            if (cancelledDownloads.remove(model.id)) {
                part.delete()
                updateStatus(model.id, ModelStatus.NotInstalled)
            } else {
                updateStatus(model.id, ModelStatus.Failed(it.message ?: "Download failed"))
            }
        }
    }

    override suspend fun cancelDownload(id: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val model = descriptor(id)
            cancelledDownloads += id
            activeCalls.remove(id)?.cancel()
            File(modelsDir, "${model.targetFileName}.part").delete()
            updateStatus(id, ModelStatus.NotInstalled)
        }.onFailure {
            updateStatus(id, ModelStatus.Failed(it.message ?: "Cancel failed"))
        }
    }

    override suspend fun importFrom(
        id: String,
        fileBytes: ByteArray,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val model = descriptor(id)
            val target = File(modelsDir, model.targetFileName)
            target.outputStream().use { it.write(fileBytes) }
            updateStatus(model.id, ModelStatus.Installed(target.absolutePath, target.length()))
        }.onFailure {
            updateStatus(id, ModelStatus.Failed(it.message ?: "Import failed"))
        }
    }

    override suspend fun remove(id: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val model = descriptor(id)
            File(modelsDir, model.targetFileName).delete()
            File(modelsDir, "${model.targetFileName}.part").delete()
            updateStatus(id, ModelStatus.NotInstalled)
        }.onFailure {
            updateStatus(id, ModelStatus.Failed(it.message ?: "Remove failed"))
        }
    }

    override fun pathOf(id: String): String? {
        val status = models.value[id] ?: return null
        return (status as? ModelStatus.Installed)?.path
    }

    private fun refreshInstalledStatuses() {
        _models.value =
            descriptorsById.values.associate { model ->
                val file = File(modelsDir, model.targetFileName)
                if (isInstalled(model, file)) {
                    model.id to ModelStatus.Installed(file.absolutePath, file.length())
                } else {
                    model.id to ModelStatus.NotInstalled
                }
            }
    }

    private fun isInstalled(
        model: ModelDescriptor,
        file: File,
    ): Boolean {
        if (!file.exists()) return false
        if (isLiteRtModel(model) && model.sha256 == null) {
            val size = file.length()
            if (size < MIN_LITERT_MODEL_BYTES) {
                Timber.tag(TAG).w(
                    "LiteRT model file is too small, treating as not installed id=%s size=%d min=%d",
                    model.id,
                    size,
                    MIN_LITERT_MODEL_BYTES,
                )
                return false
            }
            if (model.expectedSizeBytes > 0L) {
                val tolerance = (model.expectedSizeBytes * 0.10).toLong()
                val sizeMismatch = abs(size - model.expectedSizeBytes) > tolerance
                if (sizeMismatch) {
                    Timber.tag(TAG).w(
                        "LiteRT model size differs from catalog, but accepted id=%s expected=%d actual=%d",
                        model.id,
                        model.expectedSizeBytes,
                        size,
                    )
                }
            }
            return true
        }
        if (model.expectedSizeBytes <= 0L) return true
        val tolerance = (model.expectedSizeBytes * 0.01).toLong()
        val expectedSize = abs(file.length() - model.expectedSizeBytes) <= tolerance
        return expectedSize && runCatching { validateModelFile(model, file) }.isSuccess
    }

    private fun validateModelFile(
        model: ModelDescriptor,
        file: File,
    ) {
        // We no longer enforce ZipFile validation for Gemma 4 since it's a .litertlm file.
        // FunctionGemma is also not a zip.
        // If we add models that are strictly .task zips, we can re-enable this per model.
    }

    private fun isLikelyComplete(
        model: ModelDescriptor,
        file: File,
    ): Boolean {
        if (isLiteRtModel(model) && model.sha256 == null) return false
        if (model.expectedSizeBytes <= 0L) return false
        val tolerance = (model.expectedSizeBytes * 0.01).toLong()
        return file.length() > model.expectedSizeBytes + tolerance ||
            abs(file.length() - model.expectedSizeBytes) <= tolerance
    }

    private fun isLiteRtModel(model: ModelDescriptor): Boolean =
        model.targetFileName.endsWith(".litertlm", ignoreCase = true)

    private fun updateStatus(
        id: String,
        status: ModelStatus,
    ) {
        _models.update { current -> current + (id to status) }
    }

    private fun totalFrom(
        response: Response,
        existingBytes: Long,
    ): Long {
        val contentRange = response.header("Content-Range")
        if (contentRange != null) {
            val total = contentRange.substringAfter('/').toLongOrNull()
            if (total != null) return total
        }
        val bodyLength = response.body?.contentLength()?.takeIf { it >= 0 } ?: 0L
        return existingBytes + bodyLength
    }

    private fun writeResponseBody(
        partFile: File,
        body: ResponseBody,
        append: Boolean,
    ) {
        partFile.parentFile?.mkdirs()
        if (append) {
            java.io.RandomAccessFile(partFile, "rw").use { raf ->
                raf.seek(partFile.length())
                body.byteStream().use { input ->
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        raf.write(buffer, 0, read)
                    }
                }
            }
        } else {
            partFile.outputStream().use { output ->
                body.byteStream().use { input ->
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                    }
                }
            }
        }
    }

    private fun progressOf(
        bytes: Long,
        total: Long,
    ): Float {
        if (total <= 0L) return 0f
        return (bytes.toDouble() / total.toDouble()).toFloat().coerceIn(0f, 1f)
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            while (true) {
                val read = input.read(buffer)
                if (read == -1) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private companion object {
        const val TAG = "ModelDownload"
        const val MIN_LITERT_MODEL_BYTES: Long = 64L * 1024L * 1024L
    }
}

private class ProgressInterceptor(
    private val onProgress: (bytesRead: Long, totalBytes: Long) -> Unit,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val response = chain.proceed(chain.request())
        val body = response.body ?: return response
        val wrapped = ProgressResponseBody(body, onProgress)
        return response.newBuilder().body(wrapped).build()
    }
}

private class ProgressResponseBody(
    private val delegate: ResponseBody,
    private val onProgress: (bytesRead: Long, totalBytes: Long) -> Unit,
) : ResponseBody() {
    private val bufferedSource: okio.BufferedSource by lazy {
        delegate
            .byteStream()
            .source()
            .let { raw ->
                object : okio.ForwardingSource(raw) {
                    var totalRead: Long = 0L

                    override fun read(
                        sink: okio.Buffer,
                        byteCount: Long,
                    ): Long {
                        val read = super.read(sink, byteCount)
                        if (read > 0) {
                            totalRead += read
                            onProgress(totalRead, contentLength())
                        }
                        if (read == -1L) {
                            onProgress(totalRead, totalRead.coerceAtLeast(contentLength()))
                        }
                        return read
                    }
                }
            }.buffer()
    }

    override fun contentType() = delegate.contentType()

    override fun contentLength() = delegate.contentLength()

    override fun source(): okio.BufferedSource = bufferedSource
}
