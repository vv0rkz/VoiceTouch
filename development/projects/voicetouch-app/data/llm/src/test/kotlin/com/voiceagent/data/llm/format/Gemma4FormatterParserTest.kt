package com.voiceagent.data.llm.format

import com.google.common.truth.Truth.assertThat
import com.voiceagent.domain.model.AppLanguage
import com.voiceagent.domain.model.Direction
import com.voiceagent.domain.model.ParamDescriptor
import com.voiceagent.domain.model.ParamType
import com.voiceagent.domain.model.Rect
import com.voiceagent.domain.model.ScreenElement
import com.voiceagent.domain.model.ScreenSnapshot
import com.voiceagent.domain.model.ElementType
import com.voiceagent.domain.model.ElementAction
import com.voiceagent.domain.model.ElementState
import com.voiceagent.domain.model.ToolDescriptor
import com.voiceagent.domain.model.ToolSchema
import com.voiceagent.domain.model.ToolCall
import com.voiceagent.domain.model.VoiceCommand
import org.junit.jupiter.api.Test

class Gemma4FormatterParserTest {
    @Test
    fun `formatter includes screen dump and tools`() {
        val schema = ToolSchema(listOf(ToolDescriptor("click", "Click", listOf(ParamDescriptor("text", ParamType.String, true, "t")))))
        val screen = ScreenSnapshot(
            screenId = "s1",
            timestamp = 1L,
            windowGeneration = 1L,
            appPackage = "pkg",
            activityName = "Act",
            elements = listOf(
                ScreenElement(
                    id = 1,
                    type = ElementType.BUTTON,
                    label = "hello",
                    actions = setOf(ElementAction.TAP),
                    state = ElementState(),
                    bounds = Rect(0, 0, 1, 1),
                ),
            ),
            truncated = false,
            totalVisible = 1,
        )
        val payload = Gemma4Formatter.buildPrompt(VoiceCommand("do", AppLanguage.En, 1L), schema, screen, "System test prompt")
        val prompt = payload.prompt
        assertThat(prompt).contains("package=pkg")
        assertThat(prompt).contains("click(text:str!)")
        assertThat(payload.stats.promptChars).isGreaterThan(0)
    }

    @Test
    fun `parser parses tool_calls from root`() {
        val raw = """{"tool_calls":[{"function":{"name":"click","arguments":"{\"text\":\"OK\"}"}}]}"""
        val parsed = Gemma4Parser.parse(raw).getOrThrow()
        assertThat(parsed.calls).hasSize(1)
    }

    @Test
    fun `parser parses tool_calls from choices message`() {
        val raw = """{"choices":[{"message":{"content":"c","tool_calls":[{"function":{"name":"scroll","arguments":"{\"direction\":\"down\"}"}}]}}]}"""
        val parsed = Gemma4Parser.parse(raw).getOrThrow()
        assertThat(parsed.calls.first()).isEqualTo(ToolCall.ScrollScreen(direction = Direction.down, amount = com.voiceagent.domain.model.ScrollAmount.page))
    }

    @Test
    fun `parser parses array style tool calls with tool_name and parameters`() {
        val raw = """[{"tool_name":"open_app","parameters":{"name":"YouTube"}}]"""
        val parsed = Gemma4Parser.parse(raw).getOrThrow()
        assertThat(parsed.calls).hasSize(1)
        assertThat(parsed.calls.first()).isEqualTo(ToolCall.OpenApp("YouTube"))
    }

    @Test
    fun `parser parses fenced json with array tool calls`() {
        val raw = """
            ```json
            [
              {
                "tool_name": "open_app",
                "parameters": {
                  "name": "YouTube"
                }
              }
            ]
            ```
        """.trimIndent()
        val parsed = Gemma4Parser.parse(raw).getOrThrow()
        assertThat(parsed.calls).hasSize(1)
        assertThat(parsed.calls.first()).isEqualTo(ToolCall.OpenApp("YouTube"))
    }

    @Test
    fun `parser text fallback`() {
        val raw = """{"choices":[{"message":{"content":"just text"}}]}"""
        val parsed = Gemma4Parser.parse(raw).getOrThrow()
        assertThat(parsed.calls).isEmpty()
    }

    @Test
    fun `parser invalid json fallback`() {
        val raw = "{oops"
        val parsed = Gemma4Parser.parse(raw).getOrThrow()
        assertThat(parsed.calls).isEmpty()
    }

    @Test
    fun `parser parses canonical tagged call without call prefix`() {
        val raw = "<start_function_call>open_app{name:YouTube}</end_function_call>"
        val parsed = Gemma4Parser.parse(raw).getOrThrow()
        assertThat(parsed.calls).containsExactly(ToolCall.OpenApp("YouTube"))
    }

    @Test
    fun `parser parses canonical tagged call without args`() {
        val raw = "<start_function_call>enable_cursor</end_function_call>"
        val parsed = Gemma4Parser.parse(raw).getOrThrow()
        assertThat(parsed.calls).containsExactly(ToolCall.EnableCursor)
    }

    @Test
    fun `parser parses canonical parenthesized call`() {
        val raw = "<start_function_call>scroll_screen(direction:down,amount:1)</end_function_call>"
        val parsed = Gemma4Parser.parse(raw).getOrThrow()
        assertThat(parsed.calls).hasSize(1)
        assertThat(parsed.calls.first()).isEqualTo(
            ToolCall.ScrollScreen(
                direction = Direction.down,
                amount = com.voiceagent.domain.model.ScrollAmount.page,
            ),
        )
    }
}
