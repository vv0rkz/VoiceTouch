package com.voiceagent.data.accessibility

import com.voiceagent.domain.model.ErrorCode
import com.voiceagent.domain.model.ExecutionResult
import com.voiceagent.domain.model.ModeManager
import com.voiceagent.domain.model.ScreenSnapshot
import com.voiceagent.domain.model.ToolCall
import com.voiceagent.domain.port.ActionExecutor
import com.voiceagent.domain.port.ExecutionProgress
import com.voiceagent.domain.port.ToolRegistry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject

public class AccessibilityActionExecutor
@Inject
constructor(
    private val toolRegistry: ToolRegistry,
    private val snapshotStore: SnapshotRuntimeStore,
    private val modeManager: ModeManager,
    private val cursorOverlay: CursorOverlay,
) : ActionExecutor {
    private val progressFlow: MutableSharedFlow<ExecutionProgress> =
        MutableSharedFlow(replay = 0, extraBufferCapacity = 8)

    override fun observeProgress(): Flow<ExecutionProgress> = progressFlow

    override suspend fun execute(plan: com.voiceagent.domain.model.ActionPlan, snapshot: ScreenSnapshot): ExecutionResult {
        if (plan.snapshotId != snapshot.screenId) {
            return ExecutionResult.Error(ErrorCode.INTERNAL, "snapshot mismatch")
        }
        Timber.tag(TAG).d("Executing plan calls=%d", plan.calls.size)
        val totalSteps = plan.calls.size
        for ((index, call) in plan.calls.withIndex()) {
            Timber.tag(TAG).d("Executing tool step=%d/%d name=%s", index + 1, totalSteps, call::class.simpleName)
            progressFlow.tryEmit(
                ExecutionProgress(
                    stepIndex = index,
                    totalSteps = totalSteps,
                    currentCall = call,
                ),
            )

            val result = executeCall(call, snapshot)
            if (result != ExecutionResult.Success) return result
        }
        return ExecutionResult.Success
    }

    private suspend fun executeCall(call: ToolCall, snapshot: ScreenSnapshot): ExecutionResult {
        val mode = modeManager.current()
        if (!isAllowedInMode(call, mode)) {
            val message = if (mode == ModeManager.Mode.CURSOR) {
                "tool ${call::class.simpleName} not allowed in cursor mode; emit disable_cursor first"
            } else {
                "tool ${call::class.simpleName} not allowed in normal mode; emit enable_cursor first"
            }
            return ExecutionResult.Error(ErrorCode.UNSUPPORTED, message)
        }
        val isElementTool = call is ToolCall.TapElement ||
            call is ToolCall.InputText ||
            call is ToolCall.ScrollElement ||
            call is ToolCall.SelectInElement
        if (isElementTool) {
            val currentGeneration = VoiceAgentAccessibilityService.instance?.currentWindowGeneration() ?: 0L
            if (snapshot.windowGeneration != currentGeneration) {
                return ExecutionResult.Error(ErrorCode.SNAPSHOT_STALE, "snapshot became stale")
            }
        }
        return when (call) {
            ToolCall.EnableCursor -> {
                withContext(Dispatchers.Main.immediate) { cursorOverlay.show() }
                modeManager.setCursor(true)
                ExecutionResult.Success
            }
            ToolCall.DisableCursor -> {
                withContext(Dispatchers.Main.immediate) {
                    cursorOverlay.hide()
                    cursorOverlay.setSpeed(com.voiceagent.domain.model.CursorSpeed.normal)
                }
                modeManager.setCursor(false)
                ExecutionResult.Success
            }
            is ToolCall.TapElement -> {
                val node = snapshotStore.getNode(snapshot.screenId, call.id)
                    ?: return ExecutionResult.Error(ErrorCode.INVALID_ID, "unknown element id ${call.id}")
                val ok = when {
                    call.long -> node.performAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_LONG_CLICK)
                    else -> node.performAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_CLICK)
                }
                if (ok) ExecutionResult.Success else ExecutionResult.Error(ErrorCode.GESTURE_FAILED, "tap failed")
            }
            is ToolCall.InputText -> {
                val node = snapshotStore.getNode(snapshot.screenId, call.id)
                    ?: return ExecutionResult.Error(ErrorCode.INVALID_ID, "unknown element id ${call.id}")
                val baseText = if (call.replace) "" else node.text?.toString().orEmpty()
                val finalText = baseText + call.text
                val args = android.os.Bundle().apply {
                    putCharSequence(android.view.accessibility.AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, finalText)
                }
                val ok = node.performAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_SET_TEXT, args)
                if (ok) ExecutionResult.Success else ExecutionResult.Error(ErrorCode.GESTURE_FAILED, "input failed")
            }
            is ToolCall.ScrollElement -> {
                if (call.direction !in setOf(
                        com.voiceagent.domain.model.Direction.up,
                        com.voiceagent.domain.model.Direction.down,
                        com.voiceagent.domain.model.Direction.left,
                        com.voiceagent.domain.model.Direction.right,
                    )
                ) {
                    return ExecutionResult.Error(ErrorCode.UNSUPPORTED, "diagonal scroll_element unsupported")
                }
                val node = snapshotStore.getNode(snapshot.screenId, call.id)
                    ?: return ExecutionResult.Error(ErrorCode.INVALID_ID, "unknown element id ${call.id}")
                val action = when (call.direction) {
                    com.voiceagent.domain.model.Direction.up, com.voiceagent.domain.model.Direction.left ->
                        android.view.accessibility.AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD
                    com.voiceagent.domain.model.Direction.down, com.voiceagent.domain.model.Direction.right ->
                        android.view.accessibility.AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
                    else -> android.view.accessibility.AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
                }
                val ok = node.performAction(action)
                if (ok) ExecutionResult.Success else ExecutionResult.Error(ErrorCode.GESTURE_FAILED, "scroll failed")
            }
            is ToolCall.SelectInElement -> ExecutionResult.Error(ErrorCode.UNSUPPORTED, "select_in_element not implemented yet")
            is ToolCall.CursorMove -> {
                val px = if (call.distance == com.voiceagent.domain.model.Distance.to_edge) {
                    0
                } else {
                    CursorGestureGeometry.resolveDistancePx(
                        context = cursorOverlayContext(),
                        distance = call.distance,
                        speed = cursorOverlaySpeed(),
                    )
                }
                val current = cursorOverlay.position()
                val (dx, dy) = resolveDirectionVector(call.direction, px)
                if (call.distance == com.voiceagent.domain.model.Distance.to_edge) {
                    val size = VoiceAgentAccessibilityService.instance?.displaySizePx() ?: android.graphics.Point(0, 0)
                    val target = toEdgeTarget(current, size, call.direction)
                    withContext(Dispatchers.Main.immediate) { cursorOverlay.moveTo(target.x, target.y) }
                } else {
                    withContext(Dispatchers.Main.immediate) { cursorOverlay.moveBy(dx, dy) }
                }
                ExecutionResult.Success
            }
            is ToolCall.CursorMoveToRegion -> {
                val size = VoiceAgentAccessibilityService.instance?.displaySizePx() ?: android.graphics.Point(0, 0)
                val x = when (call.region) {
                    com.voiceagent.domain.model.Region.top_left,
                    com.voiceagent.domain.model.Region.left,
                    com.voiceagent.domain.model.Region.bottom_left -> size.x / 6
                    com.voiceagent.domain.model.Region.top,
                    com.voiceagent.domain.model.Region.center,
                    com.voiceagent.domain.model.Region.bottom -> size.x / 2
                    com.voiceagent.domain.model.Region.top_right,
                    com.voiceagent.domain.model.Region.right,
                    com.voiceagent.domain.model.Region.bottom_right -> size.x * 5 / 6
                }
                val y = when (call.region) {
                    com.voiceagent.domain.model.Region.top_left,
                    com.voiceagent.domain.model.Region.top,
                    com.voiceagent.domain.model.Region.top_right -> size.y / 6
                    com.voiceagent.domain.model.Region.left,
                    com.voiceagent.domain.model.Region.center,
                    com.voiceagent.domain.model.Region.right -> size.y / 2
                    com.voiceagent.domain.model.Region.bottom_left,
                    com.voiceagent.domain.model.Region.bottom,
                    com.voiceagent.domain.model.Region.bottom_right -> size.y * 5 / 6
                }
                withContext(Dispatchers.Main.immediate) { cursorOverlay.moveTo(x, y) }
                ExecutionResult.Success
            }
            ToolCall.CursorTap -> gestureAtCursor(longPressMs = 50)
            ToolCall.CursorDoubleTap -> {
                val first = gestureAtCursor(longPressMs = 50)
                if (first != ExecutionResult.Success) return first
                delay(100)
                gestureAtCursor(longPressMs = 50)
            }
            is ToolCall.CursorLongPress -> gestureAtCursor(longPressMs = call.durationMs.toLong())
            is ToolCall.CursorDrag -> {
                val start = cursorOverlay.position()
                val end = if (call.distance == com.voiceagent.domain.model.Distance.to_edge) {
                    val size = VoiceAgentAccessibilityService.instance?.displaySizePx() ?: android.graphics.Point(0, 0)
                    toEdgeTarget(start, size, call.direction)
                } else {
                    val px = CursorGestureGeometry.resolveDistancePx(cursorOverlayContext(), call.distance, cursorOverlaySpeed())
                    val (dx, dy) = resolveDirectionVector(call.direction, px)
                    android.graphics.Point(start.x + dx, start.y + dy)
                }
                val ok = VoiceAgentAccessibilityService.instance?.dispatchDrag(start.x, start.y, end.x, end.y, 400L) ?: false
                if (ok) {
                    withContext(Dispatchers.Main.immediate) { cursorOverlay.moveTo(end.x, end.y) }
                    ExecutionResult.Success
                } else {
                    ExecutionResult.Error(ErrorCode.GESTURE_FAILED, "cursor drag failed")
                }
            }
            is ToolCall.CursorScroll -> {
                val size = VoiceAgentAccessibilityService.instance?.displaySizePx() ?: android.graphics.Point(0, 0)
                val pos = cursorOverlay.position()
                val axis = if (call.direction == com.voiceagent.domain.model.Direction.left || call.direction == com.voiceagent.domain.model.Direction.right) size.x else size.y
                val amountPx = CursorGestureGeometry.resolveScrollAmountPx(axis, call.amount)
                val (sx, sy, ex, ey) = when (call.direction) {
                    com.voiceagent.domain.model.Direction.down -> arrayOf(pos.x, pos.y + amountPx / 2, pos.x, pos.y - amountPx / 2)
                    com.voiceagent.domain.model.Direction.up -> arrayOf(pos.x, pos.y - amountPx / 2, pos.x, pos.y + amountPx / 2)
                    com.voiceagent.domain.model.Direction.left -> arrayOf(pos.x - amountPx / 2, pos.y, pos.x + amountPx / 2, pos.y)
                    com.voiceagent.domain.model.Direction.right -> arrayOf(pos.x + amountPx / 2, pos.y, pos.x - amountPx / 2, pos.y)
                    else -> return ExecutionResult.Error(ErrorCode.UNSUPPORTED, "diagonal cursor scroll unsupported")
                }
                val iterations = if (call.amount == com.voiceagent.domain.model.ScrollAmount.to_end) 20 else 1
                repeat(iterations) {
                    val ok = VoiceAgentAccessibilityService.instance?.dispatchDrag(sx, sy, ex, ey, 250L) ?: false
                    if (!ok) return ExecutionResult.Error(ErrorCode.GESTURE_FAILED, "cursor scroll failed")
                }
                ExecutionResult.Success
            }
            is ToolCall.CursorZoom -> {
                val pos = cursorOverlay.position()
                val radius = CursorGestureGeometry.resolveZoomRadiusPx(cursorOverlayContext(), call.intensity)
                val ok = VoiceAgentAccessibilityService.instance?.dispatchZoom(
                    centerX = pos.x,
                    centerY = pos.y,
                    radius = radius,
                    zoomIn = call.factor == com.voiceagent.domain.model.ZoomFactor.`in`,
                ) ?: false
                if (ok) ExecutionResult.Success else ExecutionResult.Error(ErrorCode.GESTURE_FAILED, "cursor zoom failed")
            }
            is ToolCall.CursorSpeedSet -> {
                withContext(Dispatchers.Main.immediate) { cursorOverlay.setSpeed(call.speed) }
                ExecutionResult.Success
            }
            else -> {
                val toolResult = toolRegistry.invoke(call)
                Timber.tag(TAG).d("Tool registry result call=%s result=%s", call::class.simpleName, toolResult)
                mapToolResult(toolResult)
            }
        }
    }

    private fun isAllowedInMode(call: ToolCall, mode: ModeManager.Mode): Boolean {
        val output = call is ToolCall.Clarify || call is ToolCall.NotFound || call is ToolCall.Wait || call is ToolCall.Stop
        val modeLifecycle = call is ToolCall.EnableCursor || call is ToolCall.DisableCursor
        val cursorOnly = call is ToolCall.CursorMove ||
            call is ToolCall.CursorMoveToRegion ||
            call is ToolCall.CursorTap ||
            call is ToolCall.CursorDoubleTap ||
            call is ToolCall.CursorLongPress ||
            call is ToolCall.CursorDrag ||
            call is ToolCall.CursorScroll ||
            call is ToolCall.CursorZoom ||
            call is ToolCall.CursorSpeedSet
        return when (mode) {
            ModeManager.Mode.CURSOR -> output || modeLifecycle || cursorOnly
            ModeManager.Mode.NORMAL -> output || modeLifecycle || !cursorOnly
        }
    }

    private fun cursorOverlaySpeed(): com.voiceagent.domain.model.CursorSpeed = when (cursorOverlay.speedMultiplier()) {
        0.5f -> com.voiceagent.domain.model.CursorSpeed.slow
        2.0f -> com.voiceagent.domain.model.CursorSpeed.fast
        else -> com.voiceagent.domain.model.CursorSpeed.normal
    }

    private fun cursorOverlayContext(): android.content.Context = VoiceAgentAccessibilityService.instance ?: throw IllegalStateException("accessibility unavailable")

    private fun resolveDirectionVector(direction: com.voiceagent.domain.model.Direction, distancePx: Int): Pair<Int, Int> = when (direction) {
        com.voiceagent.domain.model.Direction.up -> 0 to -distancePx
        com.voiceagent.domain.model.Direction.down -> 0 to distancePx
        com.voiceagent.domain.model.Direction.left -> -distancePx to 0
        com.voiceagent.domain.model.Direction.right -> distancePx to 0
        com.voiceagent.domain.model.Direction.up_left -> -distancePx to -distancePx
        com.voiceagent.domain.model.Direction.up_right -> distancePx to -distancePx
        com.voiceagent.domain.model.Direction.down_left -> -distancePx to distancePx
        com.voiceagent.domain.model.Direction.down_right -> distancePx to distancePx
    }

    private suspend fun gestureAtCursor(longPressMs: Long): ExecutionResult {
        val pos = cursorOverlay.position()
        val ok = VoiceAgentAccessibilityService.instance?.dispatchTap(pos.x, pos.y, longPressMs) ?: false
        return if (ok) ExecutionResult.Success else ExecutionResult.Error(ErrorCode.GESTURE_FAILED, "cursor tap failed")
    }

    private fun toEdgeTarget(
        current: android.graphics.Point,
        displaySize: android.graphics.Point,
        direction: com.voiceagent.domain.model.Direction,
    ): android.graphics.Point = when (direction) {
        com.voiceagent.domain.model.Direction.left -> android.graphics.Point(0, current.y)
        com.voiceagent.domain.model.Direction.right -> android.graphics.Point(displaySize.x, current.y)
        com.voiceagent.domain.model.Direction.up -> android.graphics.Point(current.x, 0)
        com.voiceagent.domain.model.Direction.down -> android.graphics.Point(current.x, displaySize.y)
        com.voiceagent.domain.model.Direction.up_left -> android.graphics.Point(0, 0)
        com.voiceagent.domain.model.Direction.up_right -> android.graphics.Point(displaySize.x, 0)
        com.voiceagent.domain.model.Direction.down_left -> android.graphics.Point(0, displaySize.y)
        com.voiceagent.domain.model.Direction.down_right -> android.graphics.Point(displaySize.x, displaySize.y)
    }

    private companion object {
        const val TAG = "ActionExecutor"
    }

    private fun mapToolResult(toolResult: com.voiceagent.domain.model.ToolResult): ExecutionResult = when (toolResult) {
        is com.voiceagent.domain.model.ToolResult.Ok -> ExecutionResult.Success
        is com.voiceagent.domain.model.ToolResult.NeedsClarification -> ExecutionResult.Clarification(toolResult.question)
        is com.voiceagent.domain.model.ToolResult.Failed -> {
            if (toolResult.reason.contains("unsupported", ignoreCase = true)) {
                ExecutionResult.Error(ErrorCode.UNSUPPORTED, toolResult.reason)
            } else {
                ExecutionResult.NotFound(toolResult.reason)
            }
        }
    }
}
