package com.voiceagent.data.llm.provider

import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Conversation
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import com.google.ai.edge.litertlm.OpenApiTool
import com.google.ai.edge.litertlm.SamplerConfig
import com.google.ai.edge.litertlm.ToolCall
import com.google.ai.edge.litertlm.tool
import com.voiceagent.data.llm.format.Gemma4Formatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import timber.log.Timber

internal class LiteRtLlmHolder private constructor(
    private val engine: Engine,
    private val backendName: String,
    private val engineInitMs: Long,
) {
    private val generateMutex = Mutex()
    private var activeConversation: Conversation? = null

    data class GenerateStats(
        val prefillMs: Long,
        val decodeMs: Long,
        val decodeTokensApprox: Int,
        val decodeTpsApprox: Double,
        val backend: String,
        val engineInitMs: Long,
    )

    data class ToolGenerateResult(
        val text: String,
        val toolCalls: List<ToolCall>,
        val stats: GenerateStats,
        val errorMessage: String? = null,
    )

    companion object {
        fun create(path: String, useGpu: Boolean): Result<LiteRtLlmHolder> = runCatching {
            val backend = if (useGpu) Backend.GPU() else Backend.CPU()
            val config = EngineConfig(
                modelPath = path,
                backend = backend
            )
            val engine = Engine(config)
            val initStartedAt = System.nanoTime()
            engine.initialize()
            val initMs = (System.nanoTime() - initStartedAt) / 1_000_000
            val backendName = if (useGpu) "GPU" else "CPU"
            LiteRtLlmHolder(engine, backendName, initMs)
        }
    }

    suspend fun generate(prompt: String, promptStats: Gemma4Formatter.PromptStats): Pair<String, GenerateStats> = withContext(Dispatchers.Default) {
        runCatching {
            generateMutex.withLock {
                val conversation = createManagedConversation(buildConversationConfig(tools = emptyList(), strict = false))
                try {
                    var result = ""
                    val startedAt = System.nanoTime()
                    var firstChunkAt: Long? = null
                    val flow = conversation.sendMessageAsync(prompt)
                    // Collect the flow to get the full response
                    flow.collect { response ->
                        if (firstChunkAt == null) firstChunkAt = System.nanoTime()
                        result += response.toString()
                    }
                    val endedAt = System.nanoTime()
                    val prefillMs = ((firstChunkAt ?: endedAt) - startedAt) / 1_000_000
                    val decodeMs = (endedAt - (firstChunkAt ?: endedAt)) / 1_000_000
                    val decodeTokensApprox = result.length.approxTokens()
                    val decodeTpsApprox = if (decodeMs > 0) decodeTokensApprox * 1000.0 / decodeMs else 0.0
                    Timber.tag("Gemma4Perf").d(
                        "backend=%s engine_init_ms=%d prompt_chars=%d prompt_tokens=%d screen_context_tokens=%d tools_schema_tokens=%d prefill_ms=%d decode_tokens=%d decode_ms=%d decode_tps=%.2f",
                        backendName,
                        engineInitMs,
                        promptStats.promptChars,
                        promptStats.promptTokensApprox,
                        promptStats.screenContextTokensApprox,
                        promptStats.toolsSchemaTokensApprox,
                        prefillMs,
                        decodeTokensApprox,
                        decodeMs,
                        decodeTpsApprox,
                    )
                    result to GenerateStats(
                        prefillMs = prefillMs,
                        decodeMs = decodeMs,
                        decodeTokensApprox = decodeTokensApprox,
                        decodeTpsApprox = decodeTpsApprox,
                        backend = backendName,
                        engineInitMs = engineInitMs,
                    )
                } finally {
                    releaseManagedConversation(conversation)
                }
            }
        }.onFailure {
            Timber.e(it, "LiteRT-LM generate failed")
        }.getOrDefault(
            "" to GenerateStats(
                prefillMs = 0,
                decodeMs = 0,
                decodeTokensApprox = 0,
                decodeTpsApprox = 0.0,
                backend = backendName,
                engineInitMs = engineInitMs,
            ),
        )
    }

    suspend fun generateWithTools(
        prompt: String,
        promptStats: Gemma4Formatter.PromptStats,
        tools: List<OpenApiTool>,
        strict: Boolean = false,
    ): ToolGenerateResult = withContext(Dispatchers.Default) {
        runCatching {
            generateMutex.withLock {
                val providers = tools.map { tool(it) }
                val conversation = createManagedConversation(buildConversationConfig(providers, strict))
                try {
                    val startedAt = System.nanoTime()
                    val response = conversation.sendMessage(prompt)
                    val endedAt = System.nanoTime()
                    val elapsedMs = (endedAt - startedAt) / 1_000_000
                    val text = response.toString()
                    val decodeTokensApprox = text.length.approxTokens()
                    val stats = GenerateStats(
                        prefillMs = elapsedMs,
                        decodeMs = 0,
                        decodeTokensApprox = decodeTokensApprox,
                        decodeTpsApprox = 0.0,
                        backend = backendName,
                        engineInitMs = engineInitMs,
                    )
                    Timber.tag("Gemma4Perf").d(
                        "backend=%s engine_init_ms=%d prompt_chars=%d prompt_tokens=%d screen_context_tokens=%d tools_schema_tokens=%d prefill_ms=%d decode_tokens=%d decode_ms=%d decode_tps=%.2f",
                        backendName,
                        engineInitMs,
                        promptStats.promptChars,
                        promptStats.promptTokensApprox,
                        promptStats.screenContextTokensApprox,
                        promptStats.toolsSchemaTokensApprox,
                        stats.prefillMs,
                        stats.decodeTokensApprox,
                        stats.decodeMs,
                        stats.decodeTpsApprox,
                    )
                    ToolGenerateResult(
                        text = text,
                        toolCalls = response.toolCalls,
                        stats = stats,
                        errorMessage = null,
                    )
                } finally {
                    releaseManagedConversation(conversation)
                }
            }
        }.fold(
            onSuccess = { it },
            onFailure = { error ->
                Timber.e(error, "LiteRT-LM tool generate failed")
                ToolGenerateResult(
                    text = "",
                    toolCalls = emptyList(),
                    stats = GenerateStats(
                        prefillMs = 0,
                        decodeMs = 0,
                        decodeTokensApprox = 0,
                        decodeTpsApprox = 0.0,
                        backend = backendName,
                        engineInitMs = engineInitMs,
                    ),
                    errorMessage = error.message,
                )
            },
        )
    }

    private fun buildConversationConfig(tools: List<com.google.ai.edge.litertlm.ToolProvider>, strict: Boolean): ConversationConfig {
        val temperature = if (strict) 0.0 else 0.1
        return ConversationConfig(
            samplerConfig = SamplerConfig(
                topK = 1,
                topP = 1.0,
                temperature = temperature,
            ),
            automaticToolCalling = false,
            tools = tools,
        )
    }

    private fun createManagedConversation(config: ConversationConfig): Conversation {
        releaseActiveConversation()
        return engine.createConversation(config).also { activeConversation = it }
    }

    private fun releaseManagedConversation(conversation: Conversation) {
        val current = activeConversation
        if (current === conversation) {
            activeConversation = null
        }
        closeConversation(conversation)
    }

    private fun releaseActiveConversation() {
        val previous = activeConversation ?: return
        activeConversation = null
        closeConversation(previous)
    }

    private fun closeConversation(conversation: Conversation) {
        val released =
            invokeNoArg(conversation, "close") ||
                invokeNoArg(conversation, "delete") ||
                invokeNoArg(conversation, "destroy") ||
                invokeNoArg(conversation, "release") ||
                invokeEngineDeleteConversation(conversation)
        Timber.tag("LiteRtLlmHolder").d("Conversation release attempted released=%s", released)
    }

    private fun invokeNoArg(target: Any, methodName: String): Boolean = runCatching {
        val method = target.javaClass.methods.firstOrNull { it.name == methodName && it.parameterCount == 0 }
        if (method != null) {
            method.isAccessible = true
            method.invoke(target)
            true
        } else {
            false
        }
    }.getOrDefault(false)

    private fun invokeEngineDeleteConversation(conversation: Conversation): Boolean = runCatching {
        val method = engine.javaClass.methods.firstOrNull { candidate ->
            candidate.name == "deleteConversation" &&
                candidate.parameterCount == 1 &&
                candidate.parameterTypes[0].isAssignableFrom(conversation.javaClass)
        } ?: return@runCatching false
        method.isAccessible = true
        method.invoke(engine, conversation)
        true
    }.getOrDefault(false)
}

private fun Int.approxTokens(): Int = (this / 4.0).toInt().coerceAtLeast(1)
