package com.voiceagent.data.llm.provider

import android.content.Context
import com.google.ai.edge.litertlm.OpenApiTool
import com.voiceagent.data.llm.format.FunctionGemmaFormatter
import com.voiceagent.data.llm.format.FunctionGemmaParser
import com.voiceagent.data.llm.format.Gemma4Formatter
import com.voiceagent.domain.model.ActionPlan
import com.voiceagent.domain.model.FeatureFlags
import com.voiceagent.domain.model.ModeManager
import com.voiceagent.domain.model.ParamType
import com.voiceagent.domain.model.PlanContext
import com.voiceagent.domain.model.ProviderRole
import com.voiceagent.domain.model.ToolSchema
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

public open class FunctionGemmaProvider @Inject constructor(
    @ApplicationContext private val ctx: Context,
    private val modelRepository: ModelRepository,
    private val settings: SettingsRepository,
) : LlmProvider {
    override val id: String = "functiongemma-270m-local"
    override val displayName: String = "FunctionGemma (on-device)"
    override val role: ProviderRole = ProviderRole.QuickCommand
    override val isLocal: Boolean = true
    private val _isReady: MutableStateFlow<Boolean> = MutableStateFlow(false)
    override val isReady: StateFlow<Boolean> = _isReady

    private var holder: LiteRtLlmHolder? = null
    private val prepareMutex: Mutex = Mutex()

    override suspend fun prepare(): Result<Unit> = withContext(Dispatchers.Default) {
        prepareMutex.withLock {
            holder?.let { return@withContext Result.success(Unit) }
            val path = modelRepository.pathOf("functiongemma")
            if (path == null) {
                Timber.tag(TAG).w("FunctionGemma model is not installed")
                return@withContext Result.failure(IllegalStateException("functiongemma model not installed"))
            }
            val useGpu = settings.useGpuBackend.first()
            Timber.tag(TAG).d("FunctionGemma runtime_stage=prepare_engine path=%s useGpu=%s", path, useGpu)
            val created = LiteRtLlmHolder.create(path, useGpu = useGpu)
            created.onSuccess {
                holder = it
                _isReady.value = true
                Timber.tag(TAG).d("FunctionGemma runtime_stage=prepare_engine status=ok")
            }.onFailure {
                _isReady.value = false
                Timber.tag(TAG).w(it, "FunctionGemma runtime_stage=prepare_engine status=failed")
            }
            created.map { Unit }
        }
    }

    override suspend fun plan(context: PlanContext): Result<ActionPlan> {
        val startedAt = System.nanoTime()
        Timber.tag(TAG).d("FunctionGemma planning text=%s tools=%d", context.command.rawText, context.schema.tools.size)
        val systemPrompt = loadSystemPrompt(context.mode)
        val optimizedSchema = optimizeSchemaForContext(context)
        val runtimePromptPayload = buildPromptPayload(
            command = context.command,
            schema = ToolSchema(emptyList()),
            systemPrompt = systemPrompt,
            mode = context.mode,
            snapshot = context.snapshot,
        )
        if (optimizedSchema.tools.size != context.schema.tools.size) {
            Timber.tag(TAG).d(
                "FunctionGemma schema optimized toolsBefore=%d toolsAfter=%d",
                context.schema.tools.size,
                optimizedSchema.tools.size,
            )
        }
        Timber.tag(TAG).d(
            "FunctionGemma prompt stats chars=%d tokens=%d screenTokens=%d tools=%d",
            runtimePromptPayload.stats.promptChars,
            runtimePromptPayload.stats.promptTokensApprox,
            runtimePromptPayload.stats.screenContextTokensApprox,
            optimizedSchema.tools.size,
        )
        Timber.tag(TAG).d("FunctionGemma prompt begin\n%s\nFunctionGemma prompt end", runtimePromptPayload.prompt)
        val llm = holder ?: run {
            prepare().getOrElse { return Result.failure(it) }
            holder ?: return Result.failure(IllegalStateException("Provider not prepared"))
        }
        Timber.tag(TAG).d("FunctionGemma runtime_stage=generate timeoutMs=5000")
        val runtimeResult = runRuntimeWithBudgets(
            llm = llm,
            context = context,
            systemPrompt = systemPrompt,
            schema = optimizedSchema,
            primaryPrompt = runtimePromptPayload,
        )
        if (runtimeResult == null) {
            Timber.tag(TAG).w("FunctionGemma timeout")
            return Result.failure(TimeoutException("FunctionGemma timeout"))
        }
        runtimeResult.stats.let { stats ->
            Timber.tag(TAG).d(
                "FunctionGemma runtime_stage=generate backend=%s prefillMs=%d decodeMs=%d decodeTokens=%d decodeTps=%.2f engineInitMs=%d",
                stats.backend,
                stats.prefillMs,
                stats.decodeMs,
                stats.decodeTokensApprox,
                stats.decodeTpsApprox,
                stats.engineInitMs,
            )
        }
        Timber.tag(TAG).d("FunctionGemma runtime_tool_calls_count=%d", runtimeResult.toolCalls.size)
        if (runtimeResult.toolCalls.isNotEmpty()) {
            val rawFromCalls = renderRuntimeToolCalls(runtimeResult.toolCalls)
            val runtimePlan = FunctionGemmaParser.parse(rawFromCalls)
            runtimePlan.onSuccess {
                Timber.tag(TAG).d("FunctionGemma final_plan_calls_count=%d source=runtime_tool_calls", it.calls.size)
            }
            return runtimePlan
                .map { it.copy(snapshotId = context.snapshot?.screenId ?: "cursor") }
                .recoverCatching {
                    ActionPlan(snapshotId = context.snapshot?.screenId ?: "cursor", calls = emptyList())
                }
        }

        val raw = runtimeResult.text
        val cleanRaw = raw.trim()
        Timber.tag(TAG).d("FunctionGemma raw response length=%d", raw.length)
        Timber.tag(TAG).d("FunctionGemma raw begin\n%s\nFunctionGemma raw end", cleanRaw)
        val partialCallDetected = cleanRaw.contains("<start_function_call>") && !cleanRaw.contains("call:")
        if (partialCallDetected) {
            Timber.tag(TAG).w("FunctionGemma partial_call_detected=true, retrying strict sampler")
            val strictRetryTools = buildOpenApiTools(ToolSchema(optimizedSchema.tools.take(STRICT_RETRY_TOOLS)))
            val strictRetry = llm.generateWithTools(
                runtimePromptPayload.prompt,
                runtimePromptPayload.stats,
                strictRetryTools,
                strict = true,
            )
            Timber.tag(TAG).d("FunctionGemma strict_retry_tool_calls_count=%d", strictRetry.toolCalls.size)
            if (strictRetry.toolCalls.isNotEmpty()) {
                val strictRaw = renderRuntimeToolCalls(strictRetry.toolCalls)
                val strictPlan = FunctionGemmaParser.parse(strictRaw)
                    .map { it.copy(snapshotId = context.snapshot?.screenId ?: "cursor") }
                strictPlan.onSuccess {
                    Timber.tag(TAG).d("FunctionGemma final_plan_calls_count=%d source=runtime_tool_calls_strict_retry", it.calls.size)
                }
                return strictPlan
            }
        }
        Timber.tag(TAG).d("FunctionGemma runtime_stage=parse")
        Timber.tag(TAG).d("FunctionGemma fallback_prompt_used=true")
        val fallbackSchema = ToolSchema(optimizedSchema.tools.take(FALLBACK_TEXT_TOOLS))
        val fallbackPromptPayload = buildPromptPayload(
            command = context.command,
            schema = fallbackSchema,
            systemPrompt = systemPrompt,
            mode = context.mode,
            snapshot = context.snapshot,
        )
        val fallbackGeneration = withTimeoutOrNull(5_000) { llm.generate(fallbackPromptPayload.prompt, fallbackPromptPayload.stats) }
        val fallbackRaw = fallbackGeneration?.first?.takeIf { it.isNotBlank() } ?: raw
        return FunctionGemmaParser.parse(fallbackRaw).map { it.copy(snapshotId = context.snapshot?.screenId ?: "cursor") }.also { result ->
            result.onSuccess {
                val elapsedMs = (System.nanoTime() - startedAt) / 1_000_000
                Timber.tag(TAG).d("FunctionGemma final_plan_calls_count=%d source=fallback_parser", it.calls.size)
                Timber.tag(TAG).d("FunctionGemma parsed calls=%d latencyMs=%d", it.calls.size, elapsedMs)
            }.onFailure {
                val elapsedMs = (System.nanoTime() - startedAt) / 1_000_000
                Timber.tag(TAG).w(it, "FunctionGemma parse failed latencyMs=%d", elapsedMs)
            }
        }
    }

    private companion object {
        const val TAG = "FunctionGemma"
        const val NORMAL_SYSTEM_PROMPT: String =
            "You are VoiceTouch. Return only function calls in format <start_function_call>call:name{arg:value}<end_function_call>."
        const val CURSOR_SYSTEM_PROMPT: String =
            "You are VoiceTouch in cursor mode. Return only function calls in format <start_function_call>call:name{arg:value}<end_function_call>."
        val RUNTIME_TOOL_BUDGETS: List<Int> = listOf(8, 6, 4, 2, 1)
        const val STRICT_RETRY_TOOLS: Int = 4
        const val FALLBACK_TEXT_TOOLS: Int = 8
        val ESSENTIAL_TOOL_PRIORITY: List<String> = listOf(
            "go",
            "open_app",
            "tap_element",
            "input_text",
            "scroll_element",
            "scroll_screen",
            "tap_by_text",
            "type_focused",
            "enable_cursor",
            "disable_cursor",
            "clarify",
            "not_found",
            "wait",
            "stop",
        )
    }

    private fun loadSystemPrompt(mode: ModeManager.Mode): String =
        if (mode == ModeManager.Mode.CURSOR) CURSOR_SYSTEM_PROMPT else NORMAL_SYSTEM_PROMPT

    private fun buildOpenApiTools(schema: ToolSchema): List<OpenApiTool> = schema.tools.map { tool ->
        val parameters = buildString {
            append("{\"type\":\"object\",\"properties\":{")
            tool.params.forEachIndexed { index, param ->
                if (index > 0) append(",")
                append("\"${param.name}\":{")
                append("\"type\":\"${openApiType(param.type)}\"")
                param.enumValues?.takeIf { it.isNotEmpty() }?.let { enumValues ->
                    append(",\"enum\":[")
                    append(enumValues.joinToString(",") { "\"${escapeJson(it)}\"" })
                    append("]")
                }
                append("}")
            }
            append("},\"required\":[")
            append(tool.params.filter { it.required }.joinToString(",") { "\"${it.name}\"" })
            append("]}")
        }
        RuntimeOpenApiTool(
            descriptionJson = """
            {
              "name":"${tool.name}",
              "description":"${escapeJson(tool.description)}",
              "parameters":$parameters
            }
            """.trimIndent(),
        )
    }

    private fun renderRuntimeToolCalls(calls: List<com.google.ai.edge.litertlm.ToolCall>): String = buildString {
        calls.forEach { call ->
            append("<start_function_call>call:")
            append(call.name)
            append("{")
            val args = call.arguments.entries.joinToString(",") { (key, value) -> "$key:${renderArg(value)}" }
            append(args)
            append("}<end_function_call>")
            append("\n")
        }
    }

    private fun renderArg(value: Any?): String = when (value) {
        null -> "null"
        is String -> value
        is Number, is Boolean -> value.toString()
        else -> value.toString()
    }

    private fun openApiType(type: ParamType): String = when (type) {
        ParamType.String, ParamType.Enum -> "string"
        ParamType.Int -> "integer"
        ParamType.Bool -> "boolean"
        ParamType.Double -> "number"
    }

    private fun escapeJson(value: String): String = value
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")

    private fun optimizeSchemaForContext(context: PlanContext): ToolSchema {
        if (context.schema.tools.size <= 8) return context.schema
        val text = context.command.rawText.lowercase()
        val boost = mutableSetOf<String>()
        if (text.contains("назад") || text.contains("back")) boost += "go"
        if (text.contains("открой") || text.contains("запусти") || text.contains("open") || text.contains("launch")) boost += "open_app"
        if (text.contains("введ") || text.contains("напиши") || text.contains("type")) {
            boost += "input_text"
            boost += "type_focused"
        }
        if (text.contains("scroll") || text.contains("прокрут")) {
            boost += "scroll_element"
            boost += "scroll_screen"
        }
        val ranked = (ESSENTIAL_TOOL_PRIORITY + boost.toList()).distinct()
        val selected = ranked.mapNotNull { name -> context.schema.tools.firstOrNull { it.name == name } }
        return if (selected.isNotEmpty()) ToolSchema(selected.take(8)) else ToolSchema(context.schema.tools.take(8))
    }

    private suspend fun runRuntimeWithBudgets(
        llm: LiteRtLlmHolder,
        context: PlanContext,
        systemPrompt: String,
        schema: ToolSchema,
        primaryPrompt: PromptPayload,
    ): LiteRtLlmHolder.ToolGenerateResult? {
        var attemptPrompt = primaryPrompt
        var strict = false
        var overflowDetected = false
        for (budget in RUNTIME_TOOL_BUDGETS) {
            val budgetedSchema = ToolSchema(schema.tools.take(budget))
            val tools = buildOpenApiTools(budgetedSchema)
            Timber.tag(TAG).d(
                "FunctionGemma runtime_attempt budget=%d strict=%s snapshot=%s",
                budget,
                strict,
                (attemptPrompt.stats.screenNodeCount > 0).toString(),
            )
            val result = withTimeoutOrNull(5_000) {
                llm.generateWithTools(
                    attemptPrompt.prompt,
                    attemptPrompt.stats,
                    tools,
                    strict = strict,
                )
            } ?: return null
            if (result.errorMessage?.contains("Input token ids are too long", ignoreCase = true) == true) {
                overflowDetected = true
                strict = true
                Timber.tag(TAG).w(
                    "FunctionGemma runtime token overflow budget=%d error=%s",
                    budget,
                    result.errorMessage,
                )
                if (attemptPrompt.stats.screenNodeCount > 0) {
                    attemptPrompt = buildPromptPayload(
                        command = context.command,
                        schema = ToolSchema(emptyList()),
                        systemPrompt = systemPrompt,
                        mode = context.mode,
                        snapshot = null,
                    )
                }
                continue
            }
            if (overflowDetected) {
                Timber.tag(TAG).d("FunctionGemma runtime_overflow_recovered=true budget=%d", budget)
            }
            return result
        }
        return LiteRtLlmHolder.ToolGenerateResult(
            text = "",
            toolCalls = emptyList(),
            stats = LiteRtLlmHolder.GenerateStats(
                prefillMs = 0,
                decodeMs = 0,
                decodeTokensApprox = 0,
                decodeTpsApprox = 0.0,
                backend = "unknown",
                engineInitMs = 0,
            ),
            errorMessage = "Input token ids are too long after all runtime budgets",
        )
    }

    private fun buildPromptPayload(
        command: com.voiceagent.domain.model.VoiceCommand,
        schema: ToolSchema,
        systemPrompt: String,
        mode: ModeManager.Mode,
        snapshot: com.voiceagent.domain.model.ScreenSnapshot?,
    ): PromptPayload {
        val prompt = if (FeatureFlags.useCanonicalFunctionGemmaPrompt) {
            FunctionGemmaFormatter.buildPrompt(
                command = command,
                schema = schema,
                systemPrompt = systemPrompt,
                mode = mode,
                snapshot = snapshot,
            )
        } else {
            FunctionGemmaFormatter.buildLegacyPrompt(
                command = command,
                schema = schema,
                systemPrompt = systemPrompt,
            )
        }
        val stats = Gemma4Formatter.PromptStats(
            promptChars = prompt.length,
            promptTokensApprox = prompt.length.approxTokens(),
            screenContextChars = snapshot?.toCompactText()?.length ?: 0,
            screenContextTokensApprox = (snapshot?.toCompactText()?.length ?: 0).approxTokens(),
            toolsSchemaChars = schema.tools.joinToString(separator = "\n") { it.name }.length,
            toolsSchemaTokensApprox = schema.tools.joinToString(separator = "\n") { it.name }.length.approxTokens(),
            screenNodeCount = snapshot?.elements?.size ?: 0,
        )
        return PromptPayload(prompt, stats)
    }
}

private fun Int.approxTokens(): Int = (this / 4.0).toInt().coerceAtLeast(1)

private data class PromptPayload(
    val prompt: String,
    val stats: Gemma4Formatter.PromptStats,
)

private class RuntimeOpenApiTool(
    private val descriptionJson: String,
) : OpenApiTool {
    override fun getToolDescriptionJsonString(): String = descriptionJson
    override fun execute(paramsJsonString: String): String = """{"ok":true}"""
}
