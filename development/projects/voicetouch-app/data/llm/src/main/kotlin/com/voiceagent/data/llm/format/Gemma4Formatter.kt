package com.voiceagent.data.llm.format

import com.voiceagent.domain.model.ParamType
import com.voiceagent.domain.model.ScreenSnapshot
import com.voiceagent.domain.model.ToolSchema
import com.voiceagent.domain.model.VoiceCommand
import com.voiceagent.domain.model.ScreenElement

public object Gemma4Formatter {
    private const val MAX_SCREEN_NODES: Int = 30
    private const val MAX_NODE_TEXT_LEN: Int = 70
    private const val MAX_SCREEN_CONTEXT_CHARS: Int = 3600

    public data class PromptStats(
        val promptChars: Int,
        val promptTokensApprox: Int,
        val screenContextChars: Int,
        val screenContextTokensApprox: Int,
        val toolsSchemaChars: Int,
        val toolsSchemaTokensApprox: Int,
        val screenNodeCount: Int,
    )

    public data class PromptPayload(
        val prompt: String,
        val stats: PromptStats,
    )

    public fun buildPrompt(
        command: VoiceCommand,
        schema: ToolSchema,
        screen: ScreenSnapshot?,
        systemPrompt: String,
    ): PromptPayload {
        val toolsSchema = compactToolsSchema(schema)
        val screenDump = screen?.let { dumpScreen(it) } ?: ScreenDump("screen_state: unavailable", 0)

        val prompt = buildString {
            appendLine(systemPrompt)
            appendLine("Tools:")
            appendLine(toolsSchema)
            appendLine("Context:")
            appendLine(screenDump.text)
            appendLine("User:")
            appendLine(command.rawText)
        }
        return PromptPayload(
            prompt = prompt,
            stats = PromptStats(
                promptChars = prompt.length,
                promptTokensApprox = prompt.length.approxTokens(),
                screenContextChars = screenDump.text.length,
                screenContextTokensApprox = screenDump.text.length.approxTokens(),
                toolsSchemaChars = toolsSchema.length,
                toolsSchemaTokensApprox = toolsSchema.length.approxTokens(),
                screenNodeCount = screenDump.nodeCount,
            ),
        )
    }

    private fun compactToolsSchema(schema: ToolSchema): String = buildString {
        schema.tools.forEach { tool ->
            append(tool.name)
            append("(")
            append(
                tool.params.joinToString(",") { param ->
                    val type = when (param.type) {
                        ParamType.String -> "str"
                        ParamType.Int -> "int"
                        ParamType.Bool -> "bool"
                        ParamType.Double -> "double"
                        ParamType.Enum -> "enum"
                    }
                    "${param.name}:$type${if (param.required) "!" else ""}"
                },
            )
            append(")")
            append(" - ")
            append(tool.description.take(48))
            appendLine()
        }
    }

    private data class ScreenDump(
        val text: String,
        val nodeCount: Int,
    )

    private fun dumpScreen(screen: ScreenSnapshot): ScreenDump {
        val nodes = screen.elements
            .asSequence()
            .map { it.toPromptLine() }
            .filter(String::isNotBlank)
            .take(MAX_SCREEN_NODES)
            .toList()

        val nodesString = buildString {
            nodes.forEachIndexed { index, node ->
                val candidate = if (index == 0) node else "\n$node"
                if (length + candidate.length > MAX_SCREEN_CONTEXT_CHARS) return@forEachIndexed
                append(candidate)
            }
        }

        val text = buildString {
            appendLine("package=${screen.appPackage}")
            appendLine("activity=${screen.activityName ?: "unknown"}")
            appendLine("nodes:")
            if (nodesString.isBlank()) {
                appendLine("- (no visible actionable elements)")
            } else {
                appendLine(nodesString)
            }
        }
        return ScreenDump(text = text, nodeCount = nodes.size)
    }
}

private fun Int.approxTokens(): Int = (this / 4.0).toInt().coerceAtLeast(1)

private fun ScreenElement.toPromptLine(): String {
    val compactLabel = label.replace(Regex("\\s+"), " ").trim().take(70)
    val actionsValue = actions.joinToString(separator = "|") { it.name.lowercase() }.ifBlank { "none" }
    val checkedValue = state.checked?.toString() ?: "na"
    val focusedValue = state.focused.toString()
    val enabledValue = state.enabled.toString()
    return "- id=$id type=${type.name.lowercase()} actions=$actionsValue enabled=$enabledValue focused=$focusedValue checked=$checkedValue label=\"$compactLabel\""
}
