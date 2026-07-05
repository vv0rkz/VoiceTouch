package com.voiceagent.data.llm.format

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test

class ToolCallParsingMatrixTest {
    @Test
    fun `gemma4 parser parses all normal cursor and deprecated tools`() {
        canonicalMatrix().forEach { sample ->
            val raw = "<start_function_call>${sample.callText}</end_function_call>"
            val parsed = Gemma4Parser.parse(raw).getOrThrow()
            assertThat(parsed.calls).isNotEmpty()
        }
    }

    @Test
    fun `function gemma parser parses all normal cursor and deprecated tools`() {
        canonicalMatrix().forEach { sample ->
            val raw = "<start_function_call>${sample.callText}</end_function_call>"
            val parsed = FunctionGemmaParser.parse(raw).getOrThrow()
            assertThat(parsed.calls).isNotEmpty()
        }
    }

    private fun canonicalMatrix(): List<CallSample> = listOf(
        // normal tools
        CallSample("enable_cursor"),
        CallSample("disable_cursor"),
        CallSample("tap_element{id:1,double:false,long:false}"),
        CallSample("input_text{id:1,text:hello,replace:true}"),
        CallSample("scroll_element{id:1,direction:down,amount:page}"),
        // Parenthesized form with numeric amount exercises tolerant parsing + amount normalization.
        CallSample("scroll_screen(direction:down,amount:1)"),
        CallSample("select_in_element{id:1,value:English}"),
        CallSample("tap_by_text{text:OK,partial:false}"),
        CallSample("type_focused{text:test,replace:true}"),
        CallSample("open_app{name:YouTube}"),
        CallSample("go{target:back}"),
        CallSample("key{keycode:home}"),
        CallSample("take_screenshot{area:full}"),
        CallSample("toggle_setting{feature:wifi,state:toggle}"),
        CallSample("media_control{action:play}"),
        CallSample("set_volume{action:set,level:50}"),
        CallSample("set_brightness{action:set,level:50}"),
        CallSample("clarify{question:need_more_info}"),
        CallSample("not_found{reason:not_visible}"),
        CallSample("wait{reason:loading,max_seconds:2}"),
        CallSample("stop"),
        // cursor tools
        CallSample("cursor_move{direction:down,distance:small}"),
        CallSample("cursor_move_to_region{region:center}"),
        CallSample("cursor_tap"),
        CallSample("cursor_double_tap"),
        CallSample("cursor_long_press{duration_ms:600}"),
        CallSample("cursor_drag{direction:right,distance:medium}"),
        CallSample("cursor_scroll{direction:down,amount:page}"),
        CallSample("cursor_zoom{factor:in,intensity:medium}"),
        CallSample("cursor_speed{speed:normal}"),
        // deprecated aliases
        CallSample("press_home"),
        CallSample("press_back"),
        CallSample("press_recents"),
        CallSample("open_notifications"),
        CallSample("click{text:OK}"),
        CallSample("click_description{description:Settings}"),
        CallSample("type{text:hello}"),
        CallSample("scroll{direction:down}"),
    )
}

private data class CallSample(
    val callText: String,
)
