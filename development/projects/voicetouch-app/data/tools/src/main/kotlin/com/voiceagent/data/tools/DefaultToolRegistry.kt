package com.voiceagent.data.tools

import android.content.Context
import com.voiceagent.data.accessibility.AccessibilityServiceHolder
import com.voiceagent.data.accessibility.GlobalAction
import com.voiceagent.data.accessibility.ScrollDirection
import com.voiceagent.domain.model.AppLanguage
import com.voiceagent.domain.model.BrightnessAction
import com.voiceagent.domain.model.CursorSpeed
import com.voiceagent.domain.model.Distance
import com.voiceagent.domain.model.Direction
import com.voiceagent.domain.model.FeatureFlags
import com.voiceagent.domain.model.Intensity
import com.voiceagent.domain.model.MediaAction
import com.voiceagent.domain.model.ModeManager
import com.voiceagent.domain.model.NavTarget
import com.voiceagent.domain.model.ParamDescriptor
import com.voiceagent.domain.model.ParamType
import com.voiceagent.domain.model.ScrollAmount
import com.voiceagent.domain.model.ScreenshotArea
import com.voiceagent.domain.model.ToggleFeature
import com.voiceagent.domain.model.ToggleState
import com.voiceagent.domain.model.ZoomFactor
import com.voiceagent.domain.model.ToolCall
import com.voiceagent.domain.model.ToolDescriptor
import com.voiceagent.domain.model.ToolResult
import com.voiceagent.domain.model.ToolSchema
import com.voiceagent.domain.model.VolumeAction
import com.voiceagent.domain.port.ToolRegistry
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import javax.inject.Inject

public class DefaultToolRegistry @Inject constructor(
    @ApplicationContext private val ctx: Context,
    private val serviceHolder: AccessibilityServiceHolder,
) : ToolRegistry {
    private val appResolver: AppResolver = AppResolver(ctx)

    override fun schemaForLlm(mode: ModeManager.Mode, includeDeprecated: Boolean): ToolSchema {
        val language = AppLanguage.En
        if (mode == ModeManager.Mode.CURSOR) {
            val cursorTools = mutableListOf<ToolDescriptor>()
            cursorTools += ToolDescriptor("enable_cursor", "Enable cursor mode.", emptyList())
            cursorTools += ToolDescriptor("disable_cursor", "Disable cursor mode.", emptyList())
            cursorTools += ToolDescriptor("cursor_move", "Move cursor by direction and distance.", listOf(
                enumParam("direction", language, listOf("up", "down", "left", "right", "up_left", "up_right", "down_left", "down_right"), "Direction", "Direction"),
                enumParam("distance", language, listOf("tiny", "small", "medium", "large", "to_edge"), "Distance", "Distance"),
            ))
            cursorTools += ToolDescriptor("cursor_move_to_region", "Move cursor to region.", listOf(
                enumParam("region", language, listOf("top_left", "top", "top_right", "left", "center", "right", "bottom_left", "bottom", "bottom_right"), "Region", "Region"),
            ))
            cursorTools += ToolDescriptor("cursor_tap", "Tap at cursor position.", emptyList())
            cursorTools += ToolDescriptor("cursor_double_tap", "Double tap at cursor position.", emptyList())
            cursorTools += ToolDescriptor("cursor_long_press", "Long press at cursor position.", listOf(param("duration_ms", ParamType.Int, false, language, "Duration ms", "Duration ms")))
            cursorTools += ToolDescriptor("cursor_drag", "Drag from cursor in direction.", listOf(
                enumParam("direction", language, listOf("up", "down", "left", "right", "up_left", "up_right", "down_left", "down_right"), "Direction", "Direction"),
                enumParam("distance", language, listOf("tiny", "small", "medium", "large", "to_edge"), "Distance", "Distance"),
            ))
            cursorTools += ToolDescriptor("cursor_scroll", "Scroll from cursor position.", listOf(
                enumParam("direction", language, listOf("up", "down", "left", "right", "up_left", "up_right", "down_left", "down_right"), "Direction", "Direction"),
                enumParam("amount", language, listOf("small", "page", "to_end"), "Amount", "Amount"),
            ))
            cursorTools += ToolDescriptor("cursor_zoom", "Zoom centered at cursor.", listOf(
                enumParam("factor", language, listOf("in", "out"), "Factor", "Factor"),
                enumParam("intensity", language, listOf("small", "medium", "large"), "Intensity", "Intensity"),
            ))
            cursorTools += ToolDescriptor("cursor_speed", "Set cursor speed.", listOf(
                enumParam("speed", language, listOf("slow", "normal", "fast"), "Speed", "Speed"),
            ))
            cursorTools += ToolDescriptor("clarify", "Ask a clarifying question for user.", listOf(param("question", ParamType.String, true, language, "Question", "Question")))
            cursorTools += ToolDescriptor("not_found", "Report target not found.", listOf(param("reason", ParamType.String, true, language, "Reason", "Reason")))
            cursorTools += ToolDescriptor("wait", "Wait before next action.", listOf(
                param("reason", ParamType.String, true, language, "Reason", "Reason"),
                param("max_seconds", ParamType.Int, false, language, "Seconds", "Seconds"),
            ))
            cursorTools += ToolDescriptor("stop", "Stop current execution.", emptyList())
            return ToolSchema(tools = cursorTools)
        }
        val includeOld = includeDeprecated || !FeatureFlags.useNewToolSchema
        val tools = mutableListOf<ToolDescriptor>()
        tools += ToolDescriptor("enable_cursor", "Enable cursor mode.", emptyList())
        tools += ToolDescriptor("disable_cursor", "Disable cursor mode.", emptyList())
        tools += ToolDescriptor("tap_element", "Tap an element from the current screen by id.", listOf(
            param("id", ParamType.Int, true, language, "Element id", "ID элемента"),
            param("double", ParamType.Bool, false, language, "Double tap", "Двойной тап"),
            param("long", ParamType.Bool, false, language, "Long press", "Долгое нажатие"),
        ))
        tools += ToolDescriptor("input_text", "Input text into an element from the current screen by id.", listOf(
            param("id", ParamType.Int, true, language, "Element id", "ID элемента"),
            param("text", ParamType.String, true, language, "Text", "Текст"),
            param("replace", ParamType.Bool, false, language, "Replace existing text", "Заменить текущий текст"),
        ))
        tools += ToolDescriptor("scroll_element", "Scroll an element from the current screen by id.", listOf(
            param("id", ParamType.Int, true, language, "Element id", "ID элемента"),
            enumParam("direction", language, listOf("up", "down", "left", "right"), "Direction", "Направление"),
            enumParam("amount", language, listOf("small", "page", "to_end"), "Amount", "Объем прокрутки", required = false),
        ))
        tools += ToolDescriptor("scroll_screen", "Scroll the current screen container.", listOf(
            enumParam("direction", language, listOf("up", "down", "left", "right"), "Direction", "Направление"),
            enumParam("amount", language, listOf("small", "page", "to_end"), "Amount", "Объем прокрутки", required = false),
        ))
        tools += ToolDescriptor("select_in_element", "Select a value in dropdown by element id from current screen.", listOf(
            param("id", ParamType.Int, true, language, "Element id", "ID элемента"),
            param("value", ParamType.String, true, language, "Value", "Значение"),
        ))
        tools += ToolDescriptor(
            "tap_by_text",
            "Use only when id-based targeting fails. Tap element by text.",
            listOf(
                param("text", ParamType.String, true, language, "Text", "Текст"),
                param("partial", ParamType.Bool, false, language, "Allow partial match", "Разрешить частичное совпадение"),
            ),
        )
        tools += ToolDescriptor(
            "type_focused",
            "Use only when id-based targeting fails. Input text into focused field.",
            listOf(
                param("text", ParamType.String, true, language, "Text", "Текст"),
                param("replace", ParamType.Bool, false, language, "Replace existing text", "Заменить текущий текст"),
            ),
        )
        tools += ToolDescriptor("open_app", "Open an app by name.", listOf(param("name", ParamType.String, true, language, "App name", "Название приложения")))
        tools += ToolDescriptor("go", "Navigate using system target.", listOf(
            enumParam("target", language, listOf("home", "back", "recents", "notifications", "quick_settings", "split_screen"), "Navigation target", "Цель навигации"),
        ))
        tools += ToolDescriptor("key", "Dispatch allowed key action.", listOf(param("keycode", ParamType.String, true, language, "Keycode", "Код клавиши")))
        tools += ToolDescriptor("take_screenshot", "Take screenshot.", listOf(
            enumParam("area", language, listOf("full", "region"), "Area", "Область", required = false),
        ))
        tools += ToolDescriptor("toggle_setting", "Toggle or set a system feature.", listOf(
            enumParam("feature", language, listOf("flashlight", "wifi", "bluetooth", "dnd", "airplane", "rotation", "hotspot"), "Feature", "Функция"),
            enumParam("state", language, listOf("on", "off", "toggle"), "State", "Состояние", required = false),
        ))
        tools += ToolDescriptor("media_control", "Control media playback.", listOf(
            enumParam("action", language, listOf("play", "pause", "next", "prev", "seek_forward", "seek_back"), "Action", "Действие"),
        ))
        tools += ToolDescriptor("set_volume", "Control media volume.", listOf(
            enumParam("action", language, listOf("up", "down", "mute", "unmute", "set"), "Action", "Действие"),
            param("level", ParamType.Int, false, language, "Level 0..100", "Уровень 0..100"),
        ))
        tools += ToolDescriptor("set_brightness", "Control screen brightness.", listOf(
            enumParam("action", language, listOf("up", "down", "set"), "Action", "Действие"),
            param("level", ParamType.Int, false, language, "Level 0..100", "Уровень 0..100"),
        ))
        tools += ToolDescriptor("clarify", "Ask a clarifying question for user.", listOf(param("question", ParamType.String, true, language, "Question", "Вопрос")))
        tools += ToolDescriptor("not_found", "Report target not found.", listOf(param("reason", ParamType.String, true, language, "Reason", "Причина")))
        tools += ToolDescriptor("wait", "Wait before next action.", listOf(
            param("reason", ParamType.String, true, language, "Reason", "Причина"),
            param("max_seconds", ParamType.Int, false, language, "Seconds", "Секунды"),
        ))
        tools += ToolDescriptor("stop", "Stop current execution.", emptyList())
        if (includeOld) {
            tools += ToolDescriptor("press_home", "Deprecated alias for go(home).", emptyList())
            tools += ToolDescriptor("press_back", "Deprecated alias for go(back).", emptyList())
            tools += ToolDescriptor("press_recents", "Deprecated alias for go(recents).", emptyList())
            tools += ToolDescriptor("open_notifications", "Deprecated alias for go(notifications).", emptyList())
            tools += ToolDescriptor("click", "Deprecated alias for tap_by_text.", listOf(param("text", ParamType.String, true, language, "Text", "Текст")))
            tools += ToolDescriptor("click_description", "Deprecated alias for tap_by_text.", listOf(param("description", ParamType.String, true, language, "Description", "Описание")))
            tools += ToolDescriptor("type", "Deprecated alias for type_focused.", listOf(param("text", ParamType.String, true, language, "Text", "Текст")))
            tools += ToolDescriptor("scroll", "Deprecated alias for scroll_screen.", listOf(enumParam("direction", language, listOf("up", "down", "left", "right"), "Direction", "Направление")))
        }
        return ToolSchema(tools = tools)
    }

    override suspend fun invoke(call: ToolCall): ToolResult = when (call) {
        is ToolCall.OpenApp -> handleOpenApp(call)
        is ToolCall.Go -> go(call.target)
        is ToolCall.ScrollScreen -> runServiceAction { scroll(call.direction.toServiceDirection()) }
        is ToolCall.TapByText -> runServiceAction { clickByText(call.text, exact = !call.partial) }
        is ToolCall.TypeFocused -> runServiceAction { typeText(call.text, call.replace) }
        is ToolCall.Clarify -> ToolResult.NeedsClarification(call.question)
        is ToolCall.NotFound -> ToolResult.Failed(call.reason)
        is ToolCall.Wait -> {
            delay((call.maxSeconds.coerceIn(0, 60) * 1000L))
            ToolResult.Ok("waited")
        }
        ToolCall.Stop -> {
            val service = serviceHolder.current() ?: return ToolResult.Failed("accessibility service unavailable")
            service.disableSelf()
            ToolResult.Ok("stopped")
        }
        ToolCall.EnableCursor -> ToolResult.Ok("cursor enabled")
        ToolCall.DisableCursor -> ToolResult.Ok("cursor disabled")
        is ToolCall.CursorMove,
        is ToolCall.CursorMoveToRegion,
        ToolCall.CursorTap,
        ToolCall.CursorDoubleTap,
        is ToolCall.CursorLongPress,
        is ToolCall.CursorDrag,
        is ToolCall.CursorScroll,
        is ToolCall.CursorZoom,
        is ToolCall.CursorSpeedSet,
        -> ToolResult.Failed("cursor tools are handled by executor")
        is ToolCall.ToggleSetting -> ToolResult.Failed("unsupported in phase1: toggle_setting")
        is ToolCall.MediaControl -> ToolResult.Failed("unsupported in phase1: media_control")
        is ToolCall.SetVolume -> ToolResult.Failed("unsupported in phase1: set_volume")
        is ToolCall.SetBrightness -> ToolResult.Failed("unsupported in phase1: set_brightness")
        is ToolCall.Key -> ToolResult.Failed("unsupported in phase1: key")
        is ToolCall.TakeScreenshot -> ToolResult.Failed("unsupported in phase1: take_screenshot")
        is ToolCall.TapElement,
        is ToolCall.InputText,
        is ToolCall.ScrollElement,
        is ToolCall.SelectInElement,
        -> ToolResult.Failed("element-targeting tools are handled by executor")
    }

    private suspend fun handleOpenApp(call: ToolCall.OpenApp): ToolResult {
        val lang = AppLanguage.Ru.takeIf { ctx.resources.configuration.locales[0].language == "ru" } ?: AppLanguage.En
        val resolved = appResolver.resolveByName(call.name, lang) ?: return ToolResult.Failed("cannot resolve app name")
        return if (appResolver.openPackage(resolved)) ToolResult.Ok("opened") else ToolResult.Failed("failed to open app")
    }

    private suspend fun go(target: NavTarget): ToolResult = when (target) {
        NavTarget.home -> runServiceAction { performGlobal(GlobalAction.Home) }
        NavTarget.back -> runServiceAction { performGlobal(GlobalAction.Back) }
        NavTarget.recents -> runServiceAction { performGlobal(GlobalAction.Recents) }
        NavTarget.notifications -> runServiceAction { performGlobal(GlobalAction.Notifications) }
        NavTarget.quick_settings -> runServiceAction { performGlobal(GlobalAction.QuickSettings) }
        NavTarget.split_screen -> ToolResult.Failed("unsupported in phase1: split_screen")
    }

    private suspend fun runServiceAction(action: suspend com.voiceagent.data.accessibility.VoiceAgentAccessibilityService.() -> Boolean): ToolResult {
        val service = serviceHolder.current() ?: return ToolResult.Failed("accessibility service unavailable")
        return if (service.action()) ToolResult.Ok() else ToolResult.Failed("action failed")
    }

}

private fun text(language: AppLanguage, en: String, ru: String): String = if (language == AppLanguage.Ru) ru else en

private fun param(
    name: String,
    type: ParamType,
    required: Boolean,
    language: AppLanguage,
    enDescription: String,
    ruDescription: String,
): ParamDescriptor = ParamDescriptor(
    name = name,
    type = type,
    required = required,
    description = text(language, enDescription, ruDescription),
)

private fun enumParam(
    name: String,
    language: AppLanguage,
    values: List<String>,
    enDescription: String,
    ruDescription: String,
    required: Boolean = true,
): ParamDescriptor = ParamDescriptor(
    name = name,
    type = ParamType.Enum,
    required = required,
    description = text(language, enDescription, ruDescription),
    enumValues = values,
)

private fun Direction.toServiceDirection(): ScrollDirection = when (this) {
    Direction.up -> ScrollDirection.Up
    Direction.down -> ScrollDirection.Down
    Direction.left -> ScrollDirection.Left
    Direction.right -> ScrollDirection.Right
    Direction.up_left, Direction.up_right -> ScrollDirection.Up
    Direction.down_left, Direction.down_right -> ScrollDirection.Down
}
