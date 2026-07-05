package com.voiceagent.data.llm.format

import com.voiceagent.domain.model.ModeManager
import com.voiceagent.domain.model.ParamType
import com.voiceagent.domain.model.ScreenSnapshot
import com.voiceagent.domain.model.ToolSchema
import com.voiceagent.domain.model.VoiceCommand
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray

public object FunctionGemmaFormatter {
    private val json: Json = Json { prettyPrint = false }

    public fun buildPrompt(
        command: VoiceCommand,
        schema: ToolSchema,
        systemPrompt: String,
        mode: ModeManager.Mode,
        snapshot: ScreenSnapshot?,
    ): String {
        return buildString {
            append("<bos><start_of_turn>developer\n")
            appendLine(systemPrompt)
            appendLine("You are a model that can do function calling with the following functions")
            schema.tools.forEach { tool ->
                appendLine(buildFunctionDeclaration(tool))
            }
            append("<end_of_turn>\n")
            append("<start_of_turn>user\n")
            if (mode == ModeManager.Mode.NORMAL && snapshot != null) {
                appendLine("<screen_context>")
                appendLine("package=${snapshot.appPackage}")
                appendLine("activity=${snapshot.activityName ?: "unknown"}")
                val compact = snapshot.toCompactText()
                if (!compact.startsWith("No actionable elements found")) {
                    appendLine(compact.lineSequence().take(MAX_SCREEN_CONTEXT_LINES).joinToString("\n"))
                }
                appendLine("</screen_context>")
            } else if (mode == ModeManager.Mode.CURSOR) {
                appendLine("<cursor_context>")
                appendLine("mode=cursor")
                appendLine("</cursor_context>")
            }
            appendLine(command.rawText)
            append("<end_of_turn>\n")
            append("<start_of_turn>model\n")
        }
    }

    public fun buildLegacyPrompt(
        command: VoiceCommand,
        schema: ToolSchema,
        systemPrompt: String,
    ): String {
        val functionsJson =
            buildJsonArray {
                schema.tools.forEach { tool ->
                    add(
                        buildJsonObject {
                            put("name", tool.name)
                            put("description", tool.description)
                            putJsonArray("parameters") {
                                tool.params.forEach { param ->
                                    add(
                                        buildJsonObject {
                                            put("name", param.name)
                                            put("type", param.type.name)
                                            put("required", param.required)
                                            put("description", param.description)
                                        },
                                    )
                                }
                            }
                        },
                    )
                }
            }
        return buildString {
            appendLine(systemPrompt)
            appendLine("When appropriate, respond with <start_function_call>{...}<end_function_call> blocks.")
            appendLine("<tools>")
            appendLine(json.encodeToString(functionsJson))
            appendLine("</tools>")
            appendLine("<user>")
            appendLine(command.rawText)
            appendLine("</user>")
        }
    }

    private fun paramTypeText(type: ParamType): String = when (type) {
        ParamType.String -> "STRING"
        ParamType.Int -> "INTEGER"
        ParamType.Bool -> "BOOLEAN"
        ParamType.Double -> "NUMBER"
        ParamType.Enum -> "STRING"
    }

    private fun buildFunctionDeclaration(tool: com.voiceagent.domain.model.ToolDescriptor): String = buildString {
        append("<start_function_declaration>")
        append("declaration:${tool.name}{")
        append("parameters:{properties:{")
        tool.params.forEachIndexed { index, param ->
            if (index > 0) append(",")
            append("${param.name}:{type:${paramTypeText(param.type)}")
            append("}")
        }
        append("},required:[")
        val required = tool.params.filter { it.required }.map { it.name }
        append(required.joinToString(","))
        append("],type:OBJECT}}")
        append("<end_function_declaration>")
    }

    private const val MAX_SCREEN_CONTEXT_LINES: Int = 30
}
