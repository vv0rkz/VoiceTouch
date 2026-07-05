package com.voiceagent.data.llm.format

import com.voiceagent.domain.model.ActionPlan
import com.voiceagent.domain.model.ToolCall
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.jsonPrimitive

public object FunctionGemmaParser {
    private val json: Json = Json { ignoreUnknownKeys = true }
    private val callRegex: Regex =
        Regex("<start_function_call>(.*?)<end_function_call>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))

    public fun parse(raw: String): Result<ActionPlan> = runCatching {
        val normalizedRaw = normalizeFunctionTags(raw)
        val taggedCalls = callRegex.findAll(normalizedRaw).mapNotNull { parseCallBlock(it.groupValues[1].trim()) }.toList()
        val canonicalCalls = if (taggedCalls.isEmpty()) extractCanonicalCalls(raw) else emptyList()
        val calls = if (taggedCalls.isNotEmpty()) taggedCalls else canonicalCalls.ifEmpty { extractUntypedCalls(raw) }
        ActionPlan(snapshotId = "", calls = calls)
    }.recoverCatching {
        ActionPlan.Empty
    }

    private fun parseCallBlock(content: String): ToolCall? {
        return parseJsonCall(content) ?: parseCanonicalCall(content)
    }

    private fun extractUntypedCalls(raw: String): List<ToolCall> {
        val payload = extractJsonPayload(raw) ?: return emptyList()
        val root = runCatching { json.parseToJsonElement(payload) }.getOrNull() ?: return emptyList()
        return when (root) {
            is JsonObject -> listOfNotNull(parseJsonObject(root))
            is JsonArray -> root.mapNotNull { parseJsonObject(it as? JsonObject ?: return@mapNotNull null) }
            else -> emptyList()
        }
    }

    private fun parseJsonObject(root: JsonObject): ToolCall? {
        val namePrimitive = (root["name"] ?: root["tool_name"])?.jsonPrimitive ?: return null
        val name = if (namePrimitive.isString) namePrimitive.content else return null
        val argsObj = (root["arguments"] as? JsonObject)
            ?: (root["parameters"] as? JsonObject)
            ?: JsonObject(emptyMap())
        return ToolCallMapper.fromJson(name, argsObj)
    }

    private fun extractJsonPayload(raw: String): String? {
        val fenced = Regex("```json\\s*(.*?)\\s*```", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
            .find(raw)
            ?.groupValues
            ?.getOrNull(1)
            ?.trim()
        if (!fenced.isNullOrBlank()) return fenced
        return raw.trim().takeIf { it.startsWith("{") || it.startsWith("[") }
    }

    private fun parseJsonCall(content: String): ToolCall? {
        val root = runCatching { json.parseToJsonElement(content) }.getOrNull() as? JsonObject ?: return null
        val namePrimitive = (root["name"] ?: root["tool_name"])?.jsonPrimitive ?: return null
        val name = if (namePrimitive.isString) namePrimitive.content else return null
        val argsObj = (root["arguments"] as? JsonObject)
            ?: (root["parameters"] as? JsonObject)
            ?: JsonObject(emptyMap())
        return ToolCallMapper.fromJson(name, argsObj)
    }

    private fun extractCanonicalCalls(raw: String): List<ToolCall> {
        val normalizedRaw = normalizeFunctionTags(raw)
        val pattern = Regex("(?i)(?:call:)?([a-zA-Z0-9_]+)(?:\\{([^}]*)\\}?|\\(([^)]*)\\)?|)")
        return pattern.findAll(normalizedRaw).mapNotNull { match ->
            val name = match.groupValues[1]
            val argsText = match.groupValues.getOrNull(2).orEmpty().ifBlank { match.groupValues.getOrNull(3).orEmpty() }
            val argsObj = parseCanonicalArgs(argsText)
            ToolCallMapper.fromJson(name, argsObj)
        }.toList()
    }

    private fun parseCanonicalCall(content: String): ToolCall? {
        val trimmed = content.trim()
        val normalized = trimmed.removeSuffix("<end_function_call>").trim()
        val canonical = normalized.removePrefix("call:")
        val match = Regex("^([a-zA-Z0-9_]+)(?:\\{([^}]*)\\}?|\\(([^)]*)\\)?|)$").find(canonical) ?: return null
        val name = match.groupValues[1]
        val argsObj = parseCanonicalArgs(match.groupValues.getOrNull(2).orEmpty().ifBlank { match.groupValues.getOrNull(3).orEmpty() })
        return ToolCallMapper.fromJson(name, argsObj)
    }

    private fun parseCanonicalArgs(text: String): JsonObject {
        if (text.isBlank()) return JsonObject(emptyMap())
        val entries = text.split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() && it.contains(":") }
        return buildJsonObject {
            entries.forEach { entry ->
                val key = entry.substringBefore(":").trim()
                val rawValue = entry.substringAfter(":").trim()
                put(key, parseCanonicalValue(rawValue))
            }
        }
    }

    private fun parseCanonicalValue(value: String): JsonElement {
        val unescaped = value.removePrefix("<escape>").removeSuffix("<escape>").trim()
        return when {
            unescaped.equals("true", ignoreCase = true) -> JsonPrimitive(true)
            unescaped.equals("false", ignoreCase = true) -> JsonPrimitive(false)
            unescaped.toIntOrNull() != null -> JsonPrimitive(unescaped.toInt())
            unescaped.toDoubleOrNull() != null -> JsonPrimitive(unescaped.toDouble())
            else -> JsonPrimitive(unescaped)
        }
    }

    private fun normalizeFunctionTags(raw: String): String = raw
        .replace("</end_function_call>", "<end_function_call>", ignoreCase = true)
        .replace("</start_function_call>", "<end_function_call>", ignoreCase = true)
}
