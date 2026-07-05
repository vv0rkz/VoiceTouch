package com.voiceagent.data.models

import com.google.common.truth.Truth.assertThat
import com.voiceagent.domain.model.ModelDescriptor
import com.voiceagent.domain.model.ModelStatus
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import okhttp3.mockwebserver.SocketPolicy
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.io.File
import java.nio.file.Files

class FileModelRepositoryTest {
    private lateinit var server: MockWebServer
    private lateinit var tempDir: File

    @BeforeEach
    fun setUp() {
        server = MockWebServer()
        server.start()
        tempDir = Files.createTempDirectory("models-test").toFile()
    }

    @AfterEach
    fun tearDown() {
        server.shutdown()
        tempDir.deleteRecursively()
    }

    @Test
    fun `download success sets installed`() {
        val content = "hello-model".encodeToByteArray()
        server.enqueue(MockResponse().setResponseCode(200).setBody(String(content)))
        val descriptor = descriptorFor("m1", content.size.toLong())
        val repo = repoFor(descriptor)

        val result = runBlocking { repo.download(descriptor.id) }

        assertThat(result.isSuccess).isTrue()
        val status = repo.models.value[descriptor.id]
        assertThat(status).isInstanceOf(ModelStatus.Installed::class.java)
        val installed = status as ModelStatus.Installed
        assertThat(File(installed.path).readBytes().toList()).isEqualTo(content.toList())
    }

    @Test
    fun `download interruption sets failed`() {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody("broken-content")
                .setSocketPolicy(SocketPolicy.DISCONNECT_DURING_RESPONSE_BODY),
        )
        val descriptor = descriptorFor("m2", expectedSize = 100)
        val repo = repoFor(descriptor)

        val result = runBlocking { repo.download(descriptor.id) }

        assertThat(result.isFailure).isTrue()
        assertThat(repo.models.value[descriptor.id]).isInstanceOf(ModelStatus.Failed::class.java)
    }

    @Test
    fun `download skips when already installed`() {
        val content = ByteArray(100) { 1 }
        val descriptor = descriptorFor("m3", content.size.toLong())
        val target = File(File(tempDir, "models"), descriptor.targetFileName)
        target.parentFile?.mkdirs()
        target.writeBytes(content)
        val repo = repoFor(descriptor)

        val result = runBlocking { repo.download(descriptor.id) }

        assertThat(result.isSuccess).isTrue()
        assertThat(server.requestCount).isEqualTo(0)
        assertThat(repo.models.value[descriptor.id]).isInstanceOf(ModelStatus.Installed::class.java)
    }

    @Test
    fun `download resumes from part file`() {
        val full = "abcdefghij".encodeToByteArray()
        val prefix = full.copyOfRange(0, 4)
        val suffix = full.copyOfRange(4, full.size)
        val descriptor = descriptorFor("m4", full.size.toLong())
        val partFile = File(File(tempDir, "models"), "${descriptor.targetFileName}.part")
        partFile.parentFile?.mkdirs()
        partFile.writeBytes(prefix)

        server.dispatcher =
            object : Dispatcher() {
                override fun dispatch(request: RecordedRequest): MockResponse {
                    val range = request.getHeader("Range")
                    return if (range == "bytes=4-") {
                        MockResponse()
                            .setResponseCode(206)
                            .addHeader("Content-Range", "bytes 4-9/10")
                            .setBody(String(suffix))
                    } else {
                        MockResponse().setResponseCode(400)
                    }
                }
            }
        val repo = repoFor(descriptor)

        val result = runBlocking { repo.download(descriptor.id) }

        assertThat(result.isSuccess).isTrue()
        val status = repo.models.value[descriptor.id] as ModelStatus.Installed
        assertThat(File(status.path).readBytes().toList()).isEqualTo(full.toList())
    }

    @Test
    fun `cancel download deletes part file and resets status`() {
        val descriptor = descriptorFor("m5", expectedSize = 100)
        val partFile = File(File(tempDir, "models"), "${descriptor.targetFileName}.part")
        partFile.parentFile?.mkdirs()
        partFile.writeBytes(ByteArray(12) { 1 })
        val repo = repoFor(descriptor)

        val result = runBlocking { repo.cancelDownload(descriptor.id) }

        assertThat(result.isSuccess).isTrue()
        assertThat(partFile.exists()).isFalse()
        assertThat(repo.models.value[descriptor.id]).isEqualTo(ModelStatus.NotInstalled)
    }

    private fun repoFor(descriptor: ModelDescriptor): FileModelRepository = FileModelRepository(File(tempDir, "models"), OkHttpClient(), listOf(descriptor), true)

    private fun descriptorFor(
        id: String,
        expectedSize: Long,
    ): ModelDescriptor = ModelDescriptor(
        id = id,
        displayName = id,
        sourceUrl = server.url("/$id.task").toString(),
        expectedSizeBytes = expectedSize,
        sha256 = null,
        targetFileName = "$id.bin",
    )
}
