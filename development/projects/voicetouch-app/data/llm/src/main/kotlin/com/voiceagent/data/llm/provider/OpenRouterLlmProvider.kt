package com.voiceagent.data.llm.provider

import com.voiceagent.domain.model.ActionPlan
import com.voiceagent.domain.model.PlanContext
import com.voiceagent.domain.model.ProviderRole
import com.voiceagent.domain.model.ToolCall
import com.voiceagent.domain.port.LlmProvider
import com.voiceagent.domain.port.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import timber.log.Timber
import javax.inject.Inject

public class OpenRouterLlmProvider @Inject constructor(
    private val settings: SettingsRepository,
    private val client: OkHttpClient = OkHttpClient(),
    private val baseUrl: String = "https://openrouter.ai/api/v1",
) : LlmProvider {
    // TODO(phase2): Move OpenRouter API key to dedicated secure setting and storage.
    override val id: String = "openrouter-agentic"
    override val displayName: String = "OpenRouter (skeleton)"
    override val role: ProviderRole = ProviderRole.AgenticReasoning
    override val isLocal: Boolean = false
    private val _isReady: MutableStateFlow<Boolean> = MutableStateFlow(false)
    override val isReady: StateFlow<Boolean> = _isReady

    private val json: Json = Json { ignoreUnknownKeys = true }

    // TODO(phase2): Add health check, retries, and provider capability probing during prepare.
    override suspend fun prepare(): Result<Unit> {
        val apiKey = settings.activeSpeechRecognizerId.first().takeIf { it.startsWith("sk-") }
        return if (apiKey.isNullOrBlank()) {
            Result.failure(IllegalStateException("OpenRouter apiKey is empty in settings"))
        } else {
            _isReady.value = true
            Result.success(Unit)
        }
    }

    override suspend fun plan(context: PlanContext): Result<ActionPlan> {
        // TODO(phase2): Parse tool call arguments and support multi-turn/tool result continuation.
        val apiKey = settings.activeSpeechRecognizerId.first().takeIf { it.startsWith("sk-") }
            ?: return Result.failure(IllegalStateException("OpenRouter apiKey is empty in settings"))
        val body = ChatRequest(
            model = "openrouter/auto",
            messages = listOf(Message(role = "user", content = context.command.rawText)),
            tools = context.schema.tools.map { tool ->
                Tool(
                    type = "function",
                    function = FunctionDef(
                        name = tool.name,
                        description = tool.description,
                    ),
                )
            },
        )
        val request = Request.Builder()
            .url("$baseUrl/chat/completions")
            .addHeader("Authorization", "Bearer $apiKey")
            .addHeader("Content-Type", "application/json")
            .post(json.encodeToString(ChatRequest.serializer(), body).toRequestBody("application/json".toMediaType()))
            .build()
        Timber.tag(TAG).d("OpenRouter prompt(user) begin\n%s\nOpenRouter prompt(user) end", context.command.rawText)
        return runCatching {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) error("HTTP ${response.code}")
                val raw = response.body?.string().orEmpty()
                Timber.tag(TAG).d("OpenRouter raw begin\n%s\nOpenRouter raw end", raw.trim())
                val parsed = json.decodeFromString(ChatResponse.serializer(), raw)
                val calls = parsed.choices.firstOrNull()?.message?.toolCalls.orEmpty().map {
                    ToolCall.NotFound("openrouter tool ${it.function.name} not mapped")
                }
                ActionPlan(snapshotId = context.snapshot?.screenId ?: "cursor", calls = calls)
            }
        }
    }

    private companion object {
        const val TAG = "OpenRouter"
    }
}

@Serializable
private data class ChatRequest(
    val model: String,
    val messages: List<Message>,
    val tools: List<Tool>,
)

@Serializable
private data class Message(val role: String, val content: String)

@Serializable
private data class Tool(val type: String, val function: FunctionDef)

@Serializable
private data class FunctionDef(val name: String, val description: String)

@Serializable
private data class ChatResponse(val choices: List<Choice>)

@Serializable
private data class Choice(val message: MessageResponse)

@Serializable
private data class MessageResponse(
    val content: String? = null,
    @SerialName("tool_calls") val toolCalls: List<ToolCallResponse> = emptyList(),
)

@Serializable
private data class ToolCallResponse(val function: FunctionRef)

@Serializable
private data class FunctionRef(val name: String)
