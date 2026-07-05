package com.voiceagent.data.llm.format

import com.voiceagent.domain.model.BrightnessAction
import com.voiceagent.domain.model.CursorSpeed
import com.voiceagent.domain.model.Distance
import com.voiceagent.domain.model.Direction
import com.voiceagent.domain.model.Intensity
import com.voiceagent.domain.model.MediaAction
import com.voiceagent.domain.model.NavTarget
import com.voiceagent.domain.model.Region
import com.voiceagent.domain.model.ScrollAmount
import com.voiceagent.domain.model.ScreenshotArea
import com.voiceagent.domain.model.ToggleFeature
import com.voiceagent.domain.model.ToggleState
import com.voiceagent.domain.model.ToolCall
import com.voiceagent.domain.model.VolumeAction
import com.voiceagent.domain.model.ZoomFactor
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import timber.log.Timber

internal object ToolCallMapper {
    fun fromJson(name: String, argsObj: JsonObject): ToolCall? {
        val normalized = name.trim().lowercase()
        val mapped = when (normalized) {
            "tap_element" -> ToolCall.TapElement(
                id = argsObj.int("id") ?: return null,
                double = argsObj.bool("double") ?: false,
                long = argsObj.bool("long") ?: false,
            )
            "input_text" -> ToolCall.InputText(
                id = argsObj.int("id") ?: return null,
                text = argsObj.string("text") ?: return null,
                replace = argsObj.bool("replace") ?: true,
            )
            "scroll_element" -> ToolCall.ScrollElement(
                id = argsObj.int("id") ?: return null,
                direction = argsObj.direction("direction") ?: return null,
                amount = argsObj.scrollAmount("amount") ?: ScrollAmount.page,
            )
            "select_in_element" -> ToolCall.SelectInElement(
                id = argsObj.int("id") ?: return null,
                value = argsObj.string("value") ?: return null,
            )
            "tap_by_text", "click", "click_description" -> ToolCall.TapByText(
                text = argsObj.string("text")
                    ?: argsObj.string("description")
                    ?: return null,
                partial = argsObj.bool("partial") ?: false,
            )
            "type_focused", "type" -> ToolCall.TypeFocused(
                text = argsObj.string("text") ?: return null,
                replace = argsObj.bool("replace") ?: argsObj.bool("clear_first") ?: true,
            )
            "open_app" -> ToolCall.OpenApp(
                name = argsObj.string("name")
                    ?: argsObj.string("app_name")
                    ?: argsObj.string("package_name")
                    ?: return null,
            )
            "go" -> ToolCall.Go(argsObj.navTarget("target") ?: return null)
            "press_home" -> ToolCall.Go(NavTarget.home)
            "press_back" -> ToolCall.Go(NavTarget.back)
            "press_recents" -> ToolCall.Go(NavTarget.recents)
            "open_notifications" -> ToolCall.Go(NavTarget.notifications)
            "key" -> ToolCall.Key(argsObj.string("keycode") ?: return null)
            "take_screenshot" -> ToolCall.TakeScreenshot(argsObj.screenshotArea("area") ?: ScreenshotArea.full)
            "scroll_screen", "scroll" -> ToolCall.ScrollScreen(
                direction = argsObj.direction("direction") ?: return null,
                amount = argsObj.scrollAmount("amount") ?: ScrollAmount.page,
            )
            "toggle_setting" -> ToolCall.ToggleSetting(
                feature = argsObj.toggleFeature("feature") ?: return null,
                state = argsObj.toggleState("state") ?: ToggleState.toggle,
            )
            "media_control" -> ToolCall.MediaControl(argsObj.mediaAction("action") ?: return null)
            "set_volume" -> ToolCall.SetVolume(
                action = argsObj.volumeAction("action") ?: return null,
                level = argsObj.int("level"),
            )
            "set_brightness" -> ToolCall.SetBrightness(
                action = argsObj.brightnessAction("action") ?: return null,
                level = argsObj.int("level"),
            )
            "clarify" -> ToolCall.Clarify(argsObj.string("question") ?: return null)
            "not_found" -> ToolCall.NotFound(argsObj.string("reason") ?: return null)
            "wait" -> ToolCall.Wait(
                reason = argsObj.string("reason") ?: "wait",
                maxSeconds = argsObj.int("max_seconds") ?: 5,
            )
            "stop" -> ToolCall.Stop
            "enable_cursor" -> ToolCall.EnableCursor
            "disable_cursor" -> ToolCall.DisableCursor
            "cursor_move" -> ToolCall.CursorMove(
                direction = argsObj.direction("direction") ?: return null,
                distance = argsObj.distance("distance") ?: return null,
            )
            "cursor_move_to_region" -> ToolCall.CursorMoveToRegion(
                region = argsObj.region("region") ?: return null,
            )
            "cursor_tap" -> ToolCall.CursorTap
            "cursor_double_tap" -> ToolCall.CursorDoubleTap
            "cursor_long_press" -> ToolCall.CursorLongPress(
                durationMs = argsObj.int("duration_ms") ?: 500,
            )
            "cursor_drag" -> ToolCall.CursorDrag(
                direction = argsObj.direction("direction") ?: return null,
                distance = argsObj.distance("distance") ?: return null,
            )
            "cursor_scroll" -> ToolCall.CursorScroll(
                direction = argsObj.direction("direction") ?: return null,
                amount = argsObj.scrollAmount("amount") ?: ScrollAmount.page,
            )
            "cursor_zoom" -> ToolCall.CursorZoom(
                factor = argsObj.zoomFactor("factor") ?: return null,
                intensity = argsObj.intensity("intensity") ?: Intensity.medium,
            )
            "cursor_speed" -> ToolCall.CursorSpeedSet(
                speed = argsObj.cursorSpeed("speed") ?: return null,
            )
            else -> null
        }
        if (mapped == null) {
            Timber.tag("ToolCallMapper").w("map_failed name=%s normalized=%s args=%s", name, normalized, argsObj)
        } else {
            Timber.tag("ToolCallMapper").d("mapped name=%s normalized=%s call=%s", name, normalized, mapped::class.simpleName)
        }
        return mapped
    }
}

private fun JsonObject.string(key: String): String? = (this[key] as? JsonPrimitive)?.contentOrNull
private fun JsonObject.int(key: String): Int? {
    val primitive = this[key] as? JsonPrimitive ?: return null
    return primitive.intOrNull
        ?: primitive.contentOrNull?.trim()?.toIntOrNull()
        ?: primitive.contentOrNull?.trim()?.toDoubleOrNull()?.toInt()
}
private fun JsonObject.bool(key: String): Boolean? {
    val primitive = this[key] as? JsonPrimitive ?: return null
    return primitive.booleanOrNull ?: when (primitive.contentOrNull?.trim()?.lowercase()) {
        "1", "yes", "y", "on", "true" -> true
        "0", "no", "n", "off", "false" -> false
        else -> null
    }
}
private fun JsonObject.enumText(key: String): String? = string(key)?.let(::normalizeEnumToken)
private fun JsonObject.direction(key: String): Direction? = when (enumText(key)) {
    "up" -> Direction.up
    "down" -> Direction.down
    "top" -> Direction.up
    "bottom" -> Direction.down
    "upward" -> Direction.up
    "downward" -> Direction.down
    "left" -> Direction.left
    "right" -> Direction.right
    "up_left" -> Direction.up_left
    "up_right" -> Direction.up_right
    "down_left" -> Direction.down_left
    "down_right" -> Direction.down_right
    else -> null
}
private fun JsonObject.distance(key: String): Distance? = when (enumText(key)) {
    "tiny" -> Distance.tiny
    "small" -> Distance.small
    "medium" -> Distance.medium
    "large" -> Distance.large
    "to_edge" -> Distance.to_edge
    else -> null
}
private fun JsonObject.region(key: String): Region? = when (enumText(key)) {
    "top_left" -> Region.top_left
    "top" -> Region.top
    "top_right" -> Region.top_right
    "left" -> Region.left
    "center" -> Region.center
    "right" -> Region.right
    "bottom_left" -> Region.bottom_left
    "bottom" -> Region.bottom
    "bottom_right" -> Region.bottom_right
    else -> null
}
private fun JsonObject.scrollAmount(key: String): ScrollAmount? = when (enumText(key)) {
    "0", "tiny", "small_step" -> ScrollAmount.small
    "small" -> ScrollAmount.small
    "1", "medium", "normal", "default" -> ScrollAmount.page
    "page" -> ScrollAmount.page
    "2", "end", "max", "full" -> ScrollAmount.to_end
    "to_end" -> ScrollAmount.to_end
    else -> null
}
private fun JsonObject.navTarget(key: String): NavTarget? = when (enumText(key)) {
    "home" -> NavTarget.home
    "back" -> NavTarget.back
    "recents" -> NavTarget.recents
    "notifications" -> NavTarget.notifications
    "quick_settings" -> NavTarget.quick_settings
    "split_screen" -> NavTarget.split_screen
    else -> null
}
private fun JsonObject.screenshotArea(key: String): ScreenshotArea? = when (enumText(key)) {
    "full" -> ScreenshotArea.full
    "region" -> ScreenshotArea.region
    else -> null
}
private fun JsonObject.toggleFeature(key: String): ToggleFeature? = when (enumText(key)) {
    "flashlight" -> ToggleFeature.flashlight
    "wifi" -> ToggleFeature.wifi
    "bluetooth" -> ToggleFeature.bluetooth
    "dnd" -> ToggleFeature.dnd
    "airplane" -> ToggleFeature.airplane
    "rotation" -> ToggleFeature.rotation
    "hotspot" -> ToggleFeature.hotspot
    else -> null
}
private fun JsonObject.toggleState(key: String): ToggleState? = when (enumText(key)) {
    "on" -> ToggleState.on
    "off" -> ToggleState.off
    "toggle" -> ToggleState.toggle
    else -> null
}
private fun JsonObject.mediaAction(key: String): MediaAction? = when (enumText(key)) {
    "play" -> MediaAction.play
    "pause" -> MediaAction.pause
    "next" -> MediaAction.next
    "prev" -> MediaAction.prev
    "seek_forward" -> MediaAction.seek_forward
    "seek_back" -> MediaAction.seek_back
    else -> null
}
private fun JsonObject.volumeAction(key: String): VolumeAction? = when (enumText(key)) {
    "up" -> VolumeAction.up
    "down" -> VolumeAction.down
    "mute" -> VolumeAction.mute
    "unmute" -> VolumeAction.unmute
    "set" -> VolumeAction.set
    else -> null
}
private fun JsonObject.brightnessAction(key: String): BrightnessAction? = when (enumText(key)) {
    "up" -> BrightnessAction.up
    "down" -> BrightnessAction.down
    "set" -> BrightnessAction.set
    else -> null
}
private fun JsonObject.zoomFactor(key: String): ZoomFactor? = when (enumText(key)) {
    "in" -> ZoomFactor.`in`
    "out" -> ZoomFactor.out
    else -> null
}
private fun JsonObject.intensity(key: String): Intensity? = when (enumText(key)) {
    "small" -> Intensity.small
    "medium" -> Intensity.medium
    "large" -> Intensity.large
    else -> null
}
private fun JsonObject.cursorSpeed(key: String): CursorSpeed? = when (enumText(key)) {
    "slow" -> CursorSpeed.slow
    "normal" -> CursorSpeed.normal
    "medium" -> CursorSpeed.normal
    "fast" -> CursorSpeed.fast
    else -> null
}

private fun normalizeEnumToken(value: String): String = value
    .trim()
    .lowercase()
    .replace("-", "_")
    .replace(" ", "_")
