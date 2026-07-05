package com.voiceagent.data.llm.format

import com.google.common.truth.Truth.assertThat
import com.voiceagent.domain.model.AppLanguage
import com.voiceagent.domain.model.ElementAction
import com.voiceagent.domain.model.ElementState
import com.voiceagent.domain.model.ElementType
import com.voiceagent.domain.model.ModeManager
import com.voiceagent.domain.model.ParamDescriptor
import com.voiceagent.domain.model.ParamType
import com.voiceagent.domain.model.Rect
import com.voiceagent.domain.model.ScreenElement
import com.voiceagent.domain.model.ScreenSnapshot
import com.voiceagent.domain.model.ToolDescriptor
import com.voiceagent.domain.model.ToolSchema
import com.voiceagent.domain.model.VoiceCommand
import org.junit.jupiter.api.Test

class FunctionGemmaFormatterTest {
    @Test
    fun `buildPrompt basic`() {
        val prompt =
            FunctionGemmaFormatter.buildPrompt(
                VoiceCommand("open settings", AppLanguage.En, 1L),
                ToolSchema(emptyList()),
                "You are test system.",
                ModeManager.Mode.NORMAL,
                null,
            )
        assertThat(prompt).contains("<start_of_turn>developer")
        assertThat(prompt).contains("You are a model that can do function calling with the following functions")
    }

    @Test
    fun `buildPrompt with one tool`() {
        val schema = ToolSchema(listOf(ToolDescriptor("click", "Click text", emptyList())))
        val prompt = FunctionGemmaFormatter.buildPrompt(
            VoiceCommand("click ok", AppLanguage.En, 1L),
            schema,
            "You are test system.",
            ModeManager.Mode.NORMAL,
            null,
        )
        assertThat(prompt).contains("<start_function_declaration>declaration:click")
    }

    @Test
    fun `buildPrompt with multiple tools`() {
        val schema =
            ToolSchema(
                listOf(
                    ToolDescriptor("click", "Click text", listOf(ParamDescriptor("text", ParamType.String, true, "t"))),
                    ToolDescriptor("scroll", "Scroll", listOf(ParamDescriptor("direction", ParamType.Enum, true, "d"))),
                ),
            )
        val snapshot = ScreenSnapshot(
            screenId = "s1",
            timestamp = 1L,
            windowGeneration = 1L,
            appPackage = "pkg",
            activityName = "Main",
            elements = listOf(
                ScreenElement(
                    id = 1,
                    type = ElementType.BUTTON,
                    label = "Continue",
                    actions = setOf(ElementAction.TAP),
                    state = ElementState(),
                    bounds = Rect(0, 0, 100, 40),
                ),
            ),
            truncated = false,
            totalVisible = 1,
        )
        val prompt = FunctionGemmaFormatter.buildPrompt(
            VoiceCommand("do two", AppLanguage.En, 1L),
            schema,
            "You are test system.",
            ModeManager.Mode.NORMAL,
            snapshot,
        )
        assertThat(prompt).contains("declaration:click")
        assertThat(prompt).contains("declaration:scroll")
        assertThat(prompt).contains("<screen_context>")
        assertThat(prompt).contains("[1] Button \"Continue\"")
    }

    @Test
    fun `cursor mode prompt contains cursor context and no screen context`() {
        val prompt = FunctionGemmaFormatter.buildPrompt(
            command = VoiceCommand("tap", AppLanguage.En, 1L),
            schema = ToolSchema(emptyList()),
            systemPrompt = "cursor",
            mode = ModeManager.Mode.CURSOR,
            snapshot = null,
        )
        assertThat(prompt).contains("<cursor_context>")
        assertThat(prompt).doesNotContain("<screen_context>")
    }
}
