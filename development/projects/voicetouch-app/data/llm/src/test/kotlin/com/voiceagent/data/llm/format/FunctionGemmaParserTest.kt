package com.voiceagent.data.llm.format

import com.google.common.truth.Truth.assertThat
import com.voiceagent.domain.model.NavTarget
import com.voiceagent.domain.model.ToolCall
import org.junit.jupiter.api.Test

class FunctionGemmaParserTest {
    @Test
    fun `parses single call`() {
        val raw = "<start_function_call>{\"name\":\"click\",\"arguments\":{\"text\":\"OK\"}}<end_function_call>"
        val parsed = FunctionGemmaParser.parse(raw).getOrThrow()
        assertThat(parsed.calls).hasSize(1)
    }

    @Test
    fun `parses two calls`() {
        val raw =
            """
            <start_function_call>{"name":"click","arguments":{"text":"OK"}}</start_function_call>
            <start_function_call>{"name":"scroll","arguments":{"direction":"down"}}</start_function_call>
            """.trimIndent().replace("</start_function_call>", "<end_function_call>")
        val parsed = FunctionGemmaParser.parse(raw).getOrThrow()
        assertThat(parsed.calls).hasSize(2)
    }

    @Test
    fun `empty output gives reasoning fallback`() {
        val parsed = FunctionGemmaParser.parse("").getOrThrow()
        assertThat(parsed.calls).isEmpty()
    }

    @Test
    fun `invalid json gives fallback reasoning`() {
        val raw = "<start_function_call>{oops}<end_function_call>"
        val parsed = FunctionGemmaParser.parse(raw).getOrThrow()
        assertThat(parsed.calls).isEmpty()
    }

    @Test
    fun `text mixed with call still parses`() {
        val raw = "Thinking... <start_function_call>{\"name\":\"go\",\"arguments\":{\"target\":\"back\"}}<end_function_call>"
        val parsed = FunctionGemmaParser.parse(raw).getOrThrow()
        assertThat(parsed.calls.first()).isEqualTo(ToolCall.Go(NavTarget.back))
    }

    @Test
    fun `parses canonical call syntax`() {
        val raw = "<start_function_call>call:go{target:back}<end_function_call>"
        val parsed = FunctionGemmaParser.parse(raw).getOrThrow()
        assertThat(parsed.calls).containsExactly(ToolCall.Go(NavTarget.back))
    }

    @Test
    fun `parses canonical call without tags as fallback`() {
        val raw = "call:open_app{name:Telegram}"
        val parsed = FunctionGemmaParser.parse(raw).getOrThrow()
        assertThat(parsed.calls).containsExactly(ToolCall.OpenApp("Telegram"))
    }

    @Test
    fun `parses canonical call with missing end brace`() {
        val raw = "<start_function_call>call:go{target:back"
        val parsed = FunctionGemmaParser.parse(raw).getOrThrow()
        assertThat(parsed.calls).containsExactly(ToolCall.Go(NavTarget.back))
    }

    @Test
    fun `parses canonical parenthesized call`() {
        val raw = "<start_function_call>scroll_screen(direction:down,amount:1)</end_function_call>"
        val parsed = FunctionGemmaParser.parse(raw).getOrThrow()
        assertThat(parsed.calls).hasSize(1)
    }

    @Test
    fun `parses canonical no args call`() {
        val raw = "<start_function_call>enable_cursor</end_function_call>"
        val parsed = FunctionGemmaParser.parse(raw).getOrThrow()
        assertThat(parsed.calls).containsExactly(ToolCall.EnableCursor)
    }
}
