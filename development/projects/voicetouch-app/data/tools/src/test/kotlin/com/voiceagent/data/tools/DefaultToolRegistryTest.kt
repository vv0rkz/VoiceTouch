package com.voiceagent.data.tools

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.google.common.truth.Truth.assertThat
import com.voiceagent.data.accessibility.AccessibilityServiceHolder
import com.voiceagent.domain.model.Direction
import com.voiceagent.domain.model.FeatureFlags
import com.voiceagent.domain.model.ModeManager
import com.voiceagent.domain.model.NavTarget
import com.voiceagent.domain.model.ScrollAmount
import com.voiceagent.domain.model.ToolCall
import com.voiceagent.domain.model.ToolResult
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class DefaultToolRegistryTest {
    private val context: Context = mockk(relaxed = true)
    private val packageManager: PackageManager = mockk(relaxed = true)
    private val holder: AccessibilityServiceHolder = mockk(relaxed = true)
    private lateinit var registry: DefaultToolRegistry

    @BeforeEach
    fun setUp() {
        every { context.packageManager } returns packageManager
        every { holder.current() } returns null
        FeatureFlags.useNewToolSchema = true
        registry = DefaultToolRegistry(context, holder)
    }

    @Test
    fun `open_app resolves and launches`() = runTest {
        val launchIntent = Intent("android.intent.action.MAIN")
        every { packageManager.getLaunchIntentForPackage("com.android.deskclock") } returns launchIntent
        every { context.startActivity(any()) } just runs

        val valid = registry.invoke(ToolCall.OpenApp("clock"))

        assertThat(valid).isEqualTo(ToolResult.Ok("opened"))
    }

    @Test
    fun `go home without service returns unavailable`() = runTest {
        val result = registry.invoke(ToolCall.Go(NavTarget.home))
        assertThat(result).isEqualTo(ToolResult.Failed("accessibility service unavailable"))
    }

    @Test
    fun `tap by text without service returns unavailable`() = runTest {
        val result = registry.invoke(ToolCall.TapByText("OK"))
        assertThat(result).isEqualTo(ToolResult.Failed("accessibility service unavailable"))
    }

    @Test
    fun `scroll screen without service returns unavailable`() = runTest {
        val result = registry.invoke(ToolCall.ScrollScreen(Direction.down, ScrollAmount.page))
        assertThat(result).isEqualTo(ToolResult.Failed("accessibility service unavailable"))
    }

    @Test
    fun `clarify maps to clarification result`() = runTest {
        val result = registry.invoke(ToolCall.Clarify("Which app?"))
        assertThat(result).isEqualTo(ToolResult.NeedsClarification("Which app?"))
    }

    @Test
    fun `unsupported tools return explicit stable reason`() = runTest {
        val media = registry.invoke(ToolCall.MediaControl(com.voiceagent.domain.model.MediaAction.play))
        val select = registry.invoke(ToolCall.SelectInElement(id = 1, value = "EN"))
        val split = registry.invoke(ToolCall.Go(NavTarget.split_screen))

        assertThat(media).isEqualTo(ToolResult.Failed("unsupported in phase1: media_control"))
        assertThat(select).isEqualTo(ToolResult.Failed("element-targeting tools are handled by executor"))
        assertThat(split).isEqualTo(ToolResult.Failed("unsupported in phase1: split_screen"))
    }

    @Test
    fun `schema for llm matches golden and excludes deprecated by default`() {
        val schema = registry.schemaForLlm(ModeManager.Mode.NORMAL, includeDeprecated = false)
        val actual = schema.tools.joinToString(separator = "\n") { tool ->
            val params = tool.params.joinToString(separator = ",") { param ->
                val enumSuffix = param.enumValues?.joinToString(prefix = "[", postfix = "]", separator = ",") ?: "-"
                "${param.name}:${param.type}:${param.required}:$enumSuffix"
            }
            "${tool.name}|$params"
        }
        val expected = requireNotNull(javaClass.classLoader)
            .getResourceAsStream("schema_new_tools.golden.txt")
            ?.bufferedReader()
            ?.readText()
            ?.trim()
            ?: error("Missing golden file")
        assertThat(actual.trim().replace("\r\n", "\n")).isEqualTo(expected.replace("\r\n", "\n"))
        assertThat(schema.tools.any { it.name == "press_home" }).isFalse()
    }

    @Test
    fun `cursor schema matches golden and excludes non cursor tools`() {
        val schema = registry.schemaForLlm(ModeManager.Mode.CURSOR, includeDeprecated = false)
        val actual = schema.tools.joinToString(separator = "\n") { tool ->
            val params = tool.params.joinToString(separator = ",") { param ->
                val enumSuffix = param.enumValues?.joinToString(prefix = "[", postfix = "]", separator = ",") ?: "-"
                "${param.name}:${param.type}:${param.required}:$enumSuffix"
            }
            "${tool.name}|$params"
        }
        val expected = requireNotNull(javaClass.classLoader)
            .getResourceAsStream("schema_cursor_tools.golden.txt")
            ?.bufferedReader()
            ?.readText()
            ?.trim()
            ?: error("Missing cursor golden file")
        assertThat(actual.trim().replace("\r\n", "\n")).isEqualTo(expected.replace("\r\n", "\n"))
        assertThat(schema.tools.any { it.name == "tap_element" }).isFalse()
        assertThat(schema.tools.any { it.name == "open_app" }).isFalse()
        assertThat(schema.tools.any { it.name == "cursor_move" }).isTrue()
        assertThat(schema.tools.any { it.name == "enable_cursor" }).isTrue()
        assertThat(schema.tools.any { it.name == "disable_cursor" }).isTrue()
    }
}
