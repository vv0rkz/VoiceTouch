package com.voiceagent.data.llm.format

import com.voiceagent.domain.model.ActionPlan
import com.voiceagent.domain.model.ToolCall
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

public object Gemma4Parser {
    private val json: Json = Json { ignoreUnknownKeys = true }

    public fun parse(raw: String): Result<ActionPlan> = runCatching {
        val canonicalCalls = extractCanonicalTaggedCalls(raw)
        if (canonicalCalls.isNotEmpty()) {
            return@runCatching ActionPlan(snapshotId = "", calls = canonicalCalls)
        }
        val canonicalFallback = extractCanonicalCalls(raw)
        if (canonicalFallback.isNotEmpty()) {
            return@runCatching ActionPlan(snapshotId = "", calls = canonicalFallback)
        }
        val normalizedRaw = raw.extractJsonPayload()
        val root = json.parseToJsonElement(normalizedRaw)
        val toolCalls = extractToolCalls(root)
        ActionPlan(snapshotId = "", calls = toolCalls)
    }.recoverCatching {
        ActionPlan.Empty
    }

    private fun extractToolCalls(root: JsonElement): List<ToolCall> = when (root) {
        is JsonArray -> root.toToolCalls()
        is JsonObject -> extractToolCallsFromObject(root)
        else -> emptyList()
    }

    private fun extractToolCallsFromObject(root: JsonObject): List<ToolCall> {
        val directCalls = (root["tool_calls"] as? JsonArray)?.toToolCalls()
        if (!directCalls.isNullOrEmpty()) return directCalls

        val directSingleCall = root.toToolCall()
        if (directSingleCall != null) return listOf(directSingleCall)

        val choices = root["choices"] as? JsonArray ?: return emptyList()
        val firstMessage = choices.firstOrNull()
            ?.jsonObject
            ?.get("message")
            ?.jsonObject
            ?: return emptyList()
        val nestedCalls = (firstMessage["tool_calls"] as? JsonArray)?.toToolCalls()
        if (!nestedCalls.isNullOrEmpty()) return nestedCalls

        // Some models return JSON string in `content`.
        val content = firstMessage["content"]?.jsonPrimitive?.contentOrNull ?: return emptyList()
        val inner = runCatching { json.parseToJsonElement(content.extractJsonPayload()) }.getOrNull() ?: return emptyList()
        return extractToolCalls(inner)
    }
}

private fun extractCanonicalTaggedCalls(raw: String): List<ToolCall> {
    val normalized = raw
        .replace("</end_function_call>", "<end_function_call>", ignoreCase = true)
        .replace("</start_function_call>", "<end_function_call>", ignoreCase = true)
    val blockPattern = Regex("<start_function_call>(.*?)<end_function_call>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    val blocks = blockPattern.findAll(normalized).map { it.groupValues[1].trim() }.toList()
    if (blocks.isEmpty()) return emptyList()
    return blocks.mapNotNull { block -> parseCanonicalTaggedCall(block) }
}

private fun parseCanonicalTaggedCall(content: String): ToolCall? {
    val normalized = content
        .removePrefix("call:")
        .trim()
    val match = Regex("^([a-zA-Z0-9_]+)(?:\\{([^}]*)\\}?|\\(([^)]*)\\)?)?$").find(normalized) ?: return null
    val name = match.groupValues[1]
    val argsText = match.groupValues.getOrNull(2).orEmpty().ifBlank { match.groupValues.getOrNull(3).orEmpty() }
    val args = parseCanonicalArgs(argsText)
    return ToolCallMapper.fromJson(name, args)
}

private fun extractCanonicalCalls(raw: String): List<ToolCall> {
    val normalized = raw
        .replace("</end_function_call>", "<end_function_call>", ignoreCase = true)
        .replace("</start_function_call>", "<end_function_call>", ignoreCase = true)
    val pattern = Regex("(?i)(?:call:)?([a-zA-Z0-9_]+)(?:\\{([^}]*)\\}?|\\(([^)]*)\\)?)")
    return pattern.findAll(normalized).mapNotNull { match ->
        val name = match.groupValues[1]
        val argsText = match.groupValues.getOrNull(2).orEmpty().ifBlank { match.groupValues.getOrNull(3).orEmpty() }
        ToolCallMapper.fromJson(name, parseCanonicalArgs(argsText))
    }.toList()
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
    val trimmed = value.trim().removePrefix("\"").removeSuffix("\"").removePrefix("'").removeSuffix("'")
    return when {
        trimmed.equals("true", ignoreCase = true) -> JsonPrimitive(true)
        trimmed.equals("false", ignoreCase = true) -> JsonPrimitive(false)
        trimmed.toIntOrNull() != null -> JsonPrimitive(trimmed.toInt())
        trimmed.toDoubleOrNull() != null -> JsonPrimitive(trimmed.toDouble())
        else -> JsonPrimitive(trimmed)
    }
}

private fun JsonArray.toToolCalls(): List<ToolCall> = mapNotNull { element ->
    val obj = element as? JsonObject ?: return@mapNotNull null
    obj.toToolCall()
}

private fun JsonObject.toToolCall(): ToolCall? {
    val functionObj = (this["function"] as? JsonObject) ?: this
    val name = functionObj.readName() ?: return null
    val argsObj = functionObj.readArguments()
    return ToolCallMapper.fromJson(name, argsObj)
}

private fun JsonObject.readName(): String? {
    val namePrimitive = this["name"]?.jsonPrimitive ?: this["tool_name"]?.jsonPrimitive ?: return null
    return if (namePrimitive.isString) namePrimitive.content else null
}

private fun JsonObject.readArguments(): JsonObject {
    val argsFromObject = (this["arguments"] as? JsonObject) ?: (this["parameters"] as? JsonObject)
    if (argsFromObject != null) return argsFromObject
    val argsRaw = this["arguments"]?.jsonPrimitive?.content ?: this["parameters"]?.jsonPrimitive?.content
    return argsRaw?.let {
        runCatching { Json.parseToJsonElement(it).jsonObject }.getOrNull()
    } ?: JsonObject(emptyMap())
}

private fun String.extractJsonPayload(): String {
    val trimmed = trim()
    if (!trimmed.startsWith("```")) return trimmed
    val lines = trimmed.lines()
    if (lines.size < 3) return trimmed
    return lines.drop(1).dropLast(1).joinToString("\n").trim()
}

