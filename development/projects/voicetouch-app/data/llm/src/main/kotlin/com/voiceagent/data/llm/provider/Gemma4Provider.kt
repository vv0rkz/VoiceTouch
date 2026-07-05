package com.voiceagent.data.llm.provider

import android.content.Context
import com.voiceagent.data.llm.format.Gemma4Formatter
import com.voiceagent.data.llm.format.Gemma4Parser
import com.voiceagent.domain.model.ActionPlan
import com.voiceagent.domain.model.ModeManager
import com.voiceagent.domain.model.PlanContext
import com.voiceagent.domain.model.ProviderRole
import com.voiceagent.domain.port.LlmProvider
import com.voiceagent.domain.port.ModelRepository
import com.voiceagent.domain.port.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import timber.log.Timber
import java.util.concurrent.TimeoutException
import javax.inject.Inject

public open class Gemma4Provider
@Inject
constructor(
    @ApplicationContext private val ctx: Context,
    private val modelRepository: ModelRepository,
    private val settings: SettingsRepository,
) : LlmProvider {
    override val id: String = "gemma-4-e2b-local"
    override val displayName: String = "Gemma 4 E2B (on-device)"
    override val role: ProviderRole = ProviderRole.AgenticReasoning
    override val isLocal: Boolean = true
    private val _isReady: MutableStateFlow<Boolean> = MutableStateFlow(false)
    override val isReady: StateFlow<Boolean> = _isReady

    private var holder: LiteRtLlmHolder? = null
    private val prepareMutex: Mutex = Mutex()

    override suspend fun prepare(): Result<Unit> = withContext(Dispatchers.Default) {
        prepareMutex.withLock {
            holder?.let { return@withContext Result.success(Unit) }
            val path = modelRepository.pathOf("gemma-4-e2b")
            if (path == null) {
                Timber.tag(TAG).w("Gemma4 model is not installed")
                return@withContext Result.failure(IllegalStateException("gemma-4-e2b model not installed"))
            }
            val useGpu = settings.useGpuBackend.first()
            Timber.tag(TAG).d("Preparing Gemma4 path=%s useGpu=%s", path, useGpu)
            val created = LiteRtLlmHolder.create(path, useGpu = useGpu)
            created.onSuccess {
                holder = it
                _isReady.value = true
                Timber.tag(TAG).d("Gemma4 prepared")
            }.onFailure {
                _isReady.value = false
                Timber.tag(TAG).w(it, "Gemma4 prepare failed")
            }
            created.map { Unit }
        }
    }

    override suspend fun plan(context: PlanContext): Result<ActionPlan> {
        val snapshot = context.snapshot ?: return Result.failure(IllegalStateException("Gemma4 requires snapshot"))
        val startedAt = System.nanoTime()
        Timber.tag(TAG).d(
            "Gemma4 planning text=%s tools=%d screen=%s",
            context.command.rawText,
            context.schema.tools.size,
            snapshot.appPackage,
        )
        Timber.tag(TAG).d(
            "Gemma4 screen metadata mode=%s screenId=%s package=%s activity=%s elements=%d truncated=%s totalVisible=%d windowGen=%d",
            context.mode,
            snapshot.screenId,
            snapshot.appPackage,
            snapshot.activityName ?: "unknown",
            snapshot.elements.size,
            snapshot.truncated.toString(),
            snapshot.totalVisible,
            snapshot.windowGeneration,
        )
        val promptPayload = withContext(Dispatchers.Default) {
            Gemma4Formatter.buildPrompt(
                command = context.command,
                schema = context.schema,
                screen = snapshot,
                systemPrompt = loadSystemPrompt(context.mode),
            )
        }
        Timber.tag(TAG).d("Gemma4 prompt begin\n%s\nGemma4 prompt end", promptPayload.prompt)
        val llm = holder ?: run {
            prepare().getOrElse { return Result.failure(it) }
            holder ?: return Result.failure(IllegalStateException("Provider not prepared"))
        }
        Timber.tag(TAG).d(
            "Gemma4 prompt stats chars=%d tokens=%d screenTokens=%d toolsTokens=%d screenNodes=%d",
            promptPayload.stats.promptChars,
            promptPayload.stats.promptTokensApprox,
            promptPayload.stats.screenContextTokensApprox,
            promptPayload.stats.toolsSchemaTokensApprox,
            promptPayload.stats.screenNodeCount,
        )
        val generation = withTimeoutOrNull(15_000) { llm.generate(promptPayload.prompt, promptPayload.stats) }
        val raw = generation?.first
        if (raw == null) {
            Timber.tag(TAG).w("Gemma4 timeout")
            return Result.failure(TimeoutException("Gemma4 timeout"))
        }
        requireNotNull(generation).second.let { stats ->
            Timber.tag(TAG).d(
                "Gemma4 generation backend=%s prefillMs=%d decodeMs=%d decodeTokens=%d decodeTps=%.2f engineInitMs=%d",
                stats.backend,
                stats.prefillMs,
                stats.decodeMs,
                stats.decodeTokensApprox,
                stats.decodeTpsApprox,
                stats.engineInitMs,
            )
        }
        val cleanRaw = raw.trim()
        Timber.tag(TAG).d("Gemma4 raw response length=%d", raw.length)
        Timber.tag(TAG).d("Gemma4 raw begin\n%s\nGemma4 raw end", cleanRaw)
        return Gemma4Parser.parse(raw).map { it.copy(snapshotId = snapshot.screenId) }.also { result ->
            result.onSuccess {
                val elapsedMs = (System.nanoTime() - startedAt) / 1_000_000
                Timber.tag(TAG).d("Gemma4 parsed calls=%d latencyMs=%d", it.calls.size, elapsedMs)
                Timber.tag(TAG).d("Gemma4 mapped calls=%s", it.calls.joinToString(separator = ",") { call -> call::class.simpleName ?: "unknown" })
            }.onFailure {
                val elapsedMs = (System.nanoTime() - startedAt) / 1_000_000
                Timber.tag(TAG).w(it, "Gemma4 parse failed latencyMs=%d", elapsedMs)
            }
        }
    }

    private companion object {
        const val TAG = "Gemma4"
    }

    private fun loadSystemPrompt(mode: ModeManager.Mode): String = runCatching {
        val file = if (mode == ModeManager.Mode.CURSOR) "prompts/cursor_mode_system.txt" else "prompts/normal_mode_system.txt"
        ctx.assets.open(file).bufferedReader().use { it.readText() }.trim()
    }.getOrDefault("System: You are an agent assistant with tool calling.")
}
