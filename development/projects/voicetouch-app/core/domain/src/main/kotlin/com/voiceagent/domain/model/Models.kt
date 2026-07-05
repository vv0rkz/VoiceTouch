package com.voiceagent.domain.model

public enum class AppLanguage {
    En,
    Ru,
}

public fun AppLanguage.tag(): String = when (this) {
    AppLanguage.En -> "en-US"
    AppLanguage.Ru -> "ru-RU"
}

public fun AppLanguage.whisperCode(): String = when (this) {
    AppLanguage.En -> "en"
    AppLanguage.Ru -> "ru"
}

public data class VoiceCommand(
    val rawText: String,
    val language: AppLanguage,
    val capturedAtEpochMs: Long,
)

public data class PlanContext(
    val command: VoiceCommand,
    val schema: ToolSchema,
    val snapshot: ScreenSnapshot?,
    val mode: ModeManager.Mode,
)

public sealed interface JsonPrimitiveValue {
    public data class StringVal(
        val value: String,
    ) : JsonPrimitiveValue

    public data class IntVal(
        val value: Int,
    ) : JsonPrimitiveValue

    public data class BoolVal(
        val value: Boolean,
    ) : JsonPrimitiveValue

    public data class DoubleVal(
        val value: Double,
    ) : JsonPrimitiveValue
}

public enum class Direction { up, down, left, right, up_left, up_right, down_left, down_right }
public enum class ScrollAmount { small, page, to_end }
public enum class Distance { tiny, small, medium, large, to_edge }
public enum class Region { top_left, top, top_right, left, center, right, bottom_left, bottom, bottom_right }
public enum class ZoomFactor { `in`, out }
public enum class Intensity { small, medium, large }
public enum class CursorSpeed { slow, normal, fast }
public enum class NavTarget { home, back, recents, notifications, quick_settings, split_screen }
public enum class ToggleFeature { flashlight, wifi, bluetooth, dnd, airplane, rotation, hotspot }
public enum class ToggleState { on, off, toggle }
public enum class MediaAction { play, pause, next, prev, seek_forward, seek_back }
public enum class VolumeAction { up, down, mute, unmute, set }
public enum class BrightnessAction { up, down, set }
public enum class ScreenshotArea { full, region }

/**
 * Model tool call contract for planning/execution.
 */
public sealed interface ToolCall {
    /** Examples: "Нажми кнопку сохранить", "tap Save", "double tap the card". */
    public data class TapElement(val id: Int, val double: Boolean = false, val long: Boolean = false) : ToolCall {
        init { require(id > 0) { "id must be positive" } }
    }

    /** Examples: "Введи пароль", "type hello in field", "replace text in input". */
    public data class InputText(val id: Int, val text: String, val replace: Boolean = true) : ToolCall {
        init {
            require(id > 0) { "id must be positive" }
            require(text.isNotEmpty()) { "text must not be empty" }
        }
    }

    /** Examples: "Прокрути список вниз", "scroll this panel down", "scroll to end". */
    public data class ScrollElement(val id: Int, val direction: Direction, val amount: ScrollAmount) : ToolCall {
        init { require(id > 0) { "id must be positive" } }
    }

    /** Examples: "Выбери язык русский", "select item English", "pick value from dropdown". */
    public data class SelectInElement(val id: Int, val value: String) : ToolCall {
        init {
            require(id > 0) { "id must be positive" }
            require(value.isNotBlank()) { "value must not be blank" }
        }
    }

    /** Use only when id-based targeting is impossible. Examples: "Нажми OK", "tap by text Continue". */
    public data class TapByText(val text: String, val partial: Boolean = false) : ToolCall {
        init { require(text.isNotBlank()) { "text must not be blank" } }
    }

    /** Use only when id-based targeting is impossible. Examples: "Введи в активное поле", "type into focused field". */
    public data class TypeFocused(val text: String, val replace: Boolean = true) : ToolCall {
        init { require(text.isNotEmpty()) { "text must not be empty" } }
    }

    /** Examples: "Открой YouTube", "open Telegram", "launch settings app". */
    public data class OpenApp(val name: String) : ToolCall {
        init { require(name.isNotBlank()) { "name must not be blank" } }
    }

    /** Examples: "Назад", "go home", "open notifications". */
    public data class Go(val target: NavTarget) : ToolCall

    /** Examples: "Нажми Enter", "send DEL key". */
    public data class Key(val keycode: String) : ToolCall {
        init { require(keycode.isNotBlank()) { "keycode must not be blank" } }
    }

    /** Examples: "Сделай скриншот", "take screenshot". */
    public data class TakeScreenshot(val area: ScreenshotArea = ScreenshotArea.full) : ToolCall

    /** Examples: "Прокрути экран вниз", "scroll page up". */
    public data class ScrollScreen(val direction: Direction, val amount: ScrollAmount) : ToolCall

    /** Examples: "Включи Wi-Fi", "toggle bluetooth", "turn off rotation". */
    public data class ToggleSetting(val feature: ToggleFeature, val state: ToggleState = ToggleState.toggle) : ToolCall

    /** Examples: "Пауза", "next track", "seek forward". */
    public data class MediaControl(val action: MediaAction) : ToolCall

    /** Examples: "Громкость 30%", "volume up", "mute music". */
    public data class SetVolume(val action: VolumeAction, val level: Int? = null) : ToolCall {
        init {
            if (action == VolumeAction.set) require(level != null) { "level is required for action=set" }
            level?.let { require(it in 0..100) { "level must be in 0..100" } }
        }
    }

    /** Examples: "Яркость 80%", "brightness down". */
    public data class SetBrightness(val action: BrightnessAction, val level: Int? = null) : ToolCall {
        init {
            if (action == BrightnessAction.set) require(level != null) { "level is required for action=set" }
            level?.let { require(it in 0..100) { "level must be in 0..100" } }
        }
    }

    /** Examples: "Уточни какое приложение", "ask user a clarifying question". */
    public data class Clarify(val question: String) : ToolCall {
        init { require(question.isNotBlank()) { "question must not be blank" } }
    }

    /** Examples: "Не найдено", "report not found". */
    public data class NotFound(val reason: String) : ToolCall {
        init { require(reason.isNotBlank()) { "reason must not be blank" } }
    }

    /** Examples: "Подожди 3 секунды", "wait while loading". */
    public data class Wait(val reason: String, val maxSeconds: Int = 5) : ToolCall {
        init {
            require(reason.isNotBlank()) { "reason must not be blank" }
            require(maxSeconds in 0..60) { "maxSeconds must be in 0..60" }
        }
    }

    /** Examples: "Стоп", "stop now". */
    public data object Stop : ToolCall

    /** Enable cursor mode. Examples: "включи курсор", "enable cursor". */
    public data object EnableCursor : ToolCall

    /** Disable cursor mode. Examples: "выключи курсор", "disable cursor". */
    public data object DisableCursor : ToolCall

    /**
     * Move the cursor relative to current position.
     * Examples: "влево", "a bit down-right", "чуть выше".
     */
    public data class CursorMove(val direction: Direction, val distance: Distance) : ToolCall

    /**
     * Move cursor to a predefined screen region.
     * Examples: "в центр", "to top right", "в нижний левый угол".
     */
    public data class CursorMoveToRegion(val region: Region) : ToolCall

    /** Tap at cursor position. Examples: "тап", "tap here". */
    public data object CursorTap : ToolCall

    /** Double tap at cursor position. Examples: "двойной тап", "double tap". */
    public data object CursorDoubleTap : ToolCall

    /**
     * Long press at cursor position.
     * Examples: "зажми", "long press here", "удерживай".
     */
    public data class CursorLongPress(val durationMs: Int = 500) : ToolCall {
        init { require(durationMs in 100..5000) { "durationMs must be in 100..5000" } }
    }

    /**
     * Drag from cursor position.
     * Examples: "протащи вправо", "drag down", "сдвинь влево вниз".
     */
    public data class CursorDrag(val direction: Direction, val distance: Distance) : ToolCall

    /**
     * Scroll from cursor position.
     * Examples: "пролистай вниз", "scroll up", "прокрути страницу".
     */
    public data class CursorScroll(val direction: Direction, val amount: ScrollAmount) : ToolCall

    /**
     * Pinch or spread centered on cursor.
     * Examples: "увеличь", "zoom out", "сделай зум внутрь".
     */
    public data class CursorZoom(val factor: ZoomFactor, val intensity: Intensity) : ToolCall

    /**
     * Change cursor move speed.
     * Examples: "курсор быстрее", "set cursor slow", "обычная скорость".
     */
    public data class CursorSpeedSet(val speed: CursorSpeed) : ToolCall
}

/**
 * Phase 1 restriction: all element-targeting calls must use ids from one snapshot.
 */
public data class ActionPlan(
    val snapshotId: String,
    val calls: List<ToolCall>,
) {
    public companion object {
        public val Empty: ActionPlan = ActionPlan(snapshotId = "", calls = emptyList())
    }
}

public sealed interface ToolResult {
    public data class Ok(
        val message: String? = null,
    ) : ToolResult

    public data class Failed(
        val reason: String,
    ) : ToolResult

    public data class NeedsClarification(
        val question: String,
    ) : ToolResult
}

public enum class ErrorCode {
    INVALID_ID,
    SNAPSHOT_STALE,
    PERMISSION_DENIED,
    UNSUPPORTED,
    APP_NOT_FOUND,
    AMBIGUOUS_APP,
    NO_FOCUSED_FIELD,
    GESTURE_FAILED,
    INTERNAL,
}

public sealed interface ExecutionResult {
    public data object Success : ExecutionResult
    public data class Clarification(val question: String) : ExecutionResult
    public data class NotFound(val reason: String) : ExecutionResult
    public data class Error(val code: ErrorCode, val message: String) : ExecutionResult
}

public sealed interface ServiceState {
    public data object Idle : ServiceState

    public data object Listening : ServiceState

    public data class Processing(
        val utterance: String,
    ) : ServiceState

    public data class Executing(
        val plan: ActionPlan,
        val currentStepIndex: Int = 0,
    ) : ServiceState

    public data class Error(
        val message: String,
    ) : ServiceState
}

public sealed interface RecognitionEvent {
    public data object Started : RecognitionEvent

    public data class Partial(
        val text: String,
    ) : RecognitionEvent

    public data class Final(
        val text: String,
        val confidence: Float? = null,
    ) : RecognitionEvent

    public data object Ended : RecognitionEvent

    public data class Failed(
        val reason: RecognitionFailure,
    ) : RecognitionEvent
}

public sealed interface RecognitionFailure {
    public data object NoMatch : RecognitionFailure

    public data object AudioError : RecognitionFailure

    public data object Timeout : RecognitionFailure

    public data object PermissionDenied : RecognitionFailure

    public data object ModelNotReady : RecognitionFailure

    public data class Unknown(
        val cause: String,
    ) : RecognitionFailure
}

public data class ParamDescriptor(
    val name: String,
    val type: ParamType,
    val required: Boolean,
    val description: String,
    val enumValues: List<String>? = null,
)

public enum class ParamType {
    String,
    Int,
    Bool,
    Double,
    Enum,
}

public data class ToolDescriptor(
    val name: String,
    val description: String,
    val params: List<ParamDescriptor>,
)

public data class ToolSchema(
    val tools: List<ToolDescriptor>,
)

public data class TextNode(
    val text: String?,
    val contentDescription: String?,
    val bounds: Rect,
    val clickable: Boolean,
    val editable: Boolean,
)

public data class Rect(
    val x: Int,
    val y: Int,
    val width: Int,
    val height: Int,
)

public enum class ElementType {
    BUTTON,
    EDIT_TEXT,
    IMAGE,
    CHECK_BOX,
    SWITCH,
    RADIO_BUTTON,
    DROPDOWN,
    SCROLLABLE,
    TEXT,
    VIEW,
}

public enum class ElementAction { TAP, LONG_PRESS, INPUT, SCROLL, SELECT }

public data class ElementState(
    val focused: Boolean = false,
    val checked: Boolean? = null,
    val empty: Boolean? = null,
    val enabled: Boolean = true,
)

public data class ScreenElement(
    val id: Int,
    val type: ElementType,
    val label: String,
    val actions: Set<ElementAction>,
    val state: ElementState,
    val bounds: Rect,
)

public data class ScreenSnapshot(
    val screenId: String,
    val timestamp: Long,
    val windowGeneration: Long,
    val appPackage: String,
    val activityName: String?,
    val elements: List<ScreenElement>,
    val truncated: Boolean,
    val totalVisible: Int,
) {
    public fun toCompactText(): String {
        if (elements.isEmpty()) return "No actionable elements found"
        val lines = elements.map { el ->
            val typeText = el.type.name.lowercase().replace('_', ' ').split(' ').joinToString(" ") { part ->
                part.replaceFirstChar { c -> c.uppercase() }
            }
            val suffix = buildList {
                if (el.state.focused) add("focused")
                if (el.state.empty == true) add("empty")
                if (el.state.checked != null) add(if (el.state.checked) "checked" else "unchecked")
                if (!el.state.enabled) add("disabled")
                if (el.type == ElementType.IMAGE && ElementAction.TAP in el.actions) add("clickable")
            }.takeIf { it.isNotEmpty() }?.joinToString(prefix = " (", separator = ", ", postfix = ")").orEmpty()
            "[${el.id}] $typeText \"${el.label}\"$suffix"
        }.toMutableList()
        if (truncated && totalVisible > elements.size) {
            lines += "... ${totalVisible - elements.size} more elements not shown"
        }
        return lines.joinToString(separator = "\n")
    }

    public fun toAgentJson(): String = buildString {
        append("{")
        append("\"screen_id\":\"").append(screenId).append("\",")
        append("\"timestamp\":").append(timestamp).append(",")
        append("\"window_generation\":").append(windowGeneration).append(",")
        append("\"app\":\"").append(appPackage).append("\",")
        append("\"activity\":")
        if (activityName == null) append("null") else append("\"").append(activityName).append("\"")
        append(",\"elements\":[")
        elements.forEachIndexed { index, el ->
            if (index > 0) append(",")
            append("{")
            append("\"id\":").append(el.id).append(",")
            append("\"type\":\"").append(el.type.name.lowercase()).append("\",")
            append("\"label\":\"").append(el.label.replace("\"", "\\\"")).append("\",")
            append("\"actions\":[")
            el.actions.map { it.name.lowercase() }.sorted().forEachIndexed { ai, action ->
                if (ai > 0) append(",")
                append("\"").append(action).append("\"")
            }
            append("],")
            append("\"state\":{")
            var stateWritten = false
            if (el.state.focused) {
                append("\"focused\":true")
                stateWritten = true
            }
            if (el.state.checked != null) {
                if (stateWritten) append(",")
                append("\"checked\":").append(el.state.checked)
                stateWritten = true
            }
            if (el.state.empty != null) {
                if (stateWritten) append(",")
                append("\"empty\":").append(el.state.empty)
                stateWritten = true
            }
            if (!el.state.enabled) {
                if (stateWritten) append(",")
                append("\"enabled\":false")
            }
            append("}")
            append("}")
        }
        append("],")
        append("\"total_visible\":").append(totalVisible).append(",")
        append("\"truncated\":").append(truncated)
        append("}")
    }
}

public class ScreenState(
    public val packageName: String,
    public val activityName: String?,
    public val textNodes: List<TextNode>,
    public val screenshotPng: ByteArray?,
) {
    public override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ScreenState) return false
        return packageName == other.packageName &&
            activityName == other.activityName &&
            textNodes == other.textNodes &&
            (screenshotPng?.contentEquals(other.screenshotPng) ?: (other.screenshotPng == null))
    }

    public override fun hashCode(): Int {
        var result = packageName.hashCode()
        result = 31 * result + (activityName?.hashCode() ?: 0)
        result = 31 * result + textNodes.hashCode()
        result = 31 * result + (screenshotPng?.contentHashCode() ?: 0)
        return result
    }
}

public enum class ProviderRole {
    QuickCommand,
    AgenticReasoning,
}

public sealed interface RoutingMode {
    public data object Simple : RoutingMode

    public data object Agentic : RoutingMode

    public data class Forced(
        val role: ProviderRole,
    ) : RoutingMode
}

public data class ProviderSummary(
    val id: String,
    val displayName: String,
    val role: ProviderRole,
    val isLocal: Boolean,
    val isReady: Boolean,
)

public data class ModelDescriptor(
    val id: String,
    val displayName: String,
    val sourceUrl: String,
    val expectedSizeBytes: Long,
    val sha256: String?,
    val targetFileName: String,
)

public sealed interface ModelStatus {
    public data object NotInstalled : ModelStatus

    public data class Downloading(
        val progress: Float,
        val bytesDownloaded: Long,
        val totalBytes: Long,
    ) : ModelStatus

    public data class Installed(
        val path: String,
        val sizeBytes: Long,
    ) : ModelStatus

    public data class Failed(
        val reason: String,
    ) : ModelStatus
}
