package com.voiceagent.data.accessibility

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK
import android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_HOME
import android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_NOTIFICATIONS
import android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_QUICK_SETTINGS
import android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_RECENTS
import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.Path
import android.graphics.Point
import android.os.Build
import android.os.Bundle
import android.view.Display
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.accessibilityservice.GestureDescription
import com.voiceagent.domain.model.Rect
import com.voiceagent.domain.model.ScreenSnapshot
import com.voiceagent.domain.model.ScreenState
import com.voiceagent.domain.model.TextNode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.ByteArrayOutputStream
import java.util.concurrent.Executor
import java.util.concurrent.atomic.AtomicLong
import kotlin.coroutines.resume
import android.graphics.Rect as AndroidRect

public enum class ScrollDirection {
    Up,
    Down,
    Left,
    Right,
}

public enum class GlobalAction {
    Home,
    Back,
    Recents,
    Notifications,
    QuickSettings,
}

public class VoiceAgentAccessibilityService : AccessibilityService() {

    public companion object {
        @Volatile
        public var instance: VoiceAgentAccessibilityService? = null
        public val connectedFlow: MutableStateFlow<Boolean> = MutableStateFlow(false)
    }

    private val coroutineScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val _screenState: MutableStateFlow<ScreenState> =
        MutableStateFlow(ScreenState("", null, emptyList(), null))
    private var lastStateUpdateAt: Long = 0L
    private val windowGeneration: AtomicLong = AtomicLong(0L)

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        connectedFlow.value = true
    }

    override fun onDestroy() {
        instance = null
        connectedFlow.value = false
        coroutineScope.cancel()
        super.onDestroy()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        when (event?.eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED,
            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED,
            -> windowGeneration.incrementAndGet()
        }
        val now = System.currentTimeMillis()
        if (now - lastStateUpdateAt < 150) return
        lastStateUpdateAt = now
        coroutineScope.launch {
            _screenState.value = buildScreenState()
        }
    }

    override fun onInterrupt() = Unit

    public fun latestScreenState(): ScreenState = _screenState.value

    public fun currentWindowGeneration(): Long = windowGeneration.get()

    public fun currentRootNode(): AccessibilityNodeInfo? = rootInActiveWindow

    public fun displaySizePx(): Point = Point().also { mainDisplay ->
        @Suppress("DEPRECATION")
        (getSystemService(WINDOW_SERVICE) as WindowManager).defaultDisplay.getRealSize(mainDisplay)
    }

    public suspend fun clickByText(text: String, exact: Boolean): Boolean {
        val root = rootInActiveWindow ?: return false
        return root.findAccessibilityNodeInfosByText(text)
            .firstOrNull { node ->
                val nodeText = node.text?.toString().orEmpty()
                val nodeDesc = node.contentDescription?.toString().orEmpty()
                matchesText(nodeText, text, exact) || matchesText(nodeDesc, text, exact)
            }
            ?.let { resolveClickableNode(it) }
            ?.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            ?: false
    }

    public suspend fun clickByContentDescription(desc: String): Boolean = traverseNodes(rootInActiveWindow)
        .firstOrNull { node ->
            matchesText(node.contentDescription?.toString().orEmpty(), desc, exact = false)
        }
        ?.let { resolveClickableNode(it) }
        ?.performAction(AccessibilityNodeInfo.ACTION_CLICK)
        ?: false

    public suspend fun clickByResourceId(id: String): Boolean {
        val root = rootInActiveWindow ?: return false
        return root.findAccessibilityNodeInfosByViewId(id)
            .firstOrNull()
            ?.let { resolveClickableNode(it) }
            ?.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            ?: false
    }

    public suspend fun typeText(text: String, clearFirst: Boolean): Boolean {
        val target = focusedOrFirstEditableNode() ?: return false
        if (clearFirst) {
            val clearBundle = Bundle().apply {
                putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, "")
            }
            target.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, clearBundle)
        }
        val bundle = Bundle().apply {
            putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text)
        }
        return target.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, bundle)
    }

    public suspend fun scroll(direction: ScrollDirection): Boolean {
        val action = when (direction) {
            ScrollDirection.Up, ScrollDirection.Left -> AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD
            ScrollDirection.Down, ScrollDirection.Right -> AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
        }
        val target = traverseNodes(rootInActiveWindow).firstOrNull { it.isScrollable }
        val nodeScrolled = target?.performAction(action) ?: false
        if (nodeScrolled) return true
        return dispatchScrollGesture(direction)
    }

    public suspend fun performGlobal(action: GlobalAction): Boolean {
        val globalAction = when (action) {
            GlobalAction.Home -> GLOBAL_ACTION_HOME
            GlobalAction.Back -> GLOBAL_ACTION_BACK
            GlobalAction.Recents -> GLOBAL_ACTION_RECENTS
            GlobalAction.Notifications -> GLOBAL_ACTION_NOTIFICATIONS
            GlobalAction.QuickSettings -> GLOBAL_ACTION_QUICK_SETTINGS
        }
        return performGlobalAction(globalAction)
    }

    public suspend fun dispatchTap(x: Int, y: Int, holdMs: Long): Boolean = dispatchPathGesture(
        path = Path().apply { moveTo(x.toFloat(), y.toFloat()) },
        durationMs = holdMs.coerceAtLeast(1L),
    )

    public suspend fun dispatchDrag(startX: Int, startY: Int, endX: Int, endY: Int, durationMs: Long): Boolean = dispatchPathGesture(
        path = Path().apply {
            moveTo(startX.toFloat(), startY.toFloat())
            lineTo(endX.toFloat(), endY.toFloat())
        },
        durationMs = durationMs.coerceAtLeast(1L),
    )

    public suspend fun dispatchZoom(centerX: Int, centerY: Int, radius: Int, zoomIn: Boolean): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return false
        val r = radius.coerceAtLeast(8)
        val (startA, endA, startB, endB) = if (zoomIn) {
            arrayOf(
                Point(centerX - r / 4, centerY),
                Point(centerX - r, centerY),
                Point(centerX + r / 4, centerY),
                Point(centerX + r, centerY),
            )
        } else {
            arrayOf(
                Point(centerX - r, centerY),
                Point(centerX - r / 4, centerY),
                Point(centerX + r, centerY),
                Point(centerX + r / 4, centerY),
            )
        }
        val strokeA = GestureDescription.StrokeDescription(
            Path().apply {
                moveTo(startA.x.toFloat(), startA.y.toFloat())
                lineTo(endA.x.toFloat(), endA.y.toFloat())
            },
            0L,
            250L,
        )
        val strokeB = GestureDescription.StrokeDescription(
            Path().apply {
                moveTo(startB.x.toFloat(), startB.y.toFloat())
                lineTo(endB.x.toFloat(), endB.y.toFloat())
            },
            0L,
            250L,
        )
        return suspendCancellableCoroutine { cont ->
            val gesture = GestureDescription.Builder()
                .addStroke(strokeA)
                .addStroke(strokeB)
                .build()
            dispatchGesture(gesture, object : GestureResultCallback() {
                override fun onCompleted(gestureDescription: GestureDescription?) {
                    cont.resume(true)
                }

                override fun onCancelled(gestureDescription: GestureDescription?) {
                    cont.resume(false)
                }
            }, null)
        }
    }

    private suspend fun dispatchPathGesture(path: Path, durationMs: Long): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return false
        return suspendCancellableCoroutine { cont ->
            val stroke = GestureDescription.StrokeDescription(path, 0L, durationMs)
            val gesture = GestureDescription.Builder().addStroke(stroke).build()
            dispatchGesture(gesture, object : GestureResultCallback() {
                override fun onCompleted(gestureDescription: GestureDescription?) {
                    cont.resume(true)
                }

                override fun onCancelled(gestureDescription: GestureDescription?) {
                    cont.resume(false)
                }
            }, null)
        }
    }

    private suspend fun dispatchScrollGesture(direction: ScrollDirection): Boolean {
        val size = displaySizePx()
        if (size.x <= 0 || size.y <= 0) return false
        val centerX = size.x / 2f
        val centerY = size.y / 2f
        val horizontalDelta = size.x * 0.28f
        val verticalDelta = size.y * 0.28f
        val path = Path().apply {
            when (direction) {
                ScrollDirection.Down -> {
                    moveTo(centerX, centerY + verticalDelta)
                    lineTo(centerX, centerY - verticalDelta)
                }
                ScrollDirection.Up -> {
                    moveTo(centerX, centerY - verticalDelta)
                    lineTo(centerX, centerY + verticalDelta)
                }
                ScrollDirection.Right -> {
                    moveTo(centerX + horizontalDelta, centerY)
                    lineTo(centerX - horizontalDelta, centerY)
                }
                ScrollDirection.Left -> {
                    moveTo(centerX - horizontalDelta, centerY)
                    lineTo(centerX + horizontalDelta, centerY)
                }
            }
        }
        return dispatchPathGesture(path, durationMs = 250L)
    }

    @SuppressLint("NewApi")
    public suspend fun takeScreenshotPng(): ByteArray? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null
        return suspendCancellableCoroutine { continuation ->
            takeScreenshot(
                Display.DEFAULT_DISPLAY,
                mainExecutor as Executor,
                object : TakeScreenshotCallback {
                    override fun onSuccess(screenshotResult: ScreenshotResult) {
                        val buffer = screenshotResult.hardwareBuffer
                        val colorSpace = screenshotResult.colorSpace
                        val bitmap = Bitmap.wrapHardwareBuffer(buffer, colorSpace)
                            ?.copy(Bitmap.Config.ARGB_8888, false)
                        buffer.close()
                        val png = bitmap?.toPngByteArray()
                        bitmap?.recycle()
                        continuation.resume(png)
                    }

                    override fun onFailure(errorCode: Int) {
                        continuation.resume(null)
                    }
                },
            )
        }
    }

    private fun buildScreenState(): ScreenState {
        val root = rootInActiveWindow ?: return ScreenState("", null, emptyList(), null)
        val packageName = root.packageName?.toString().orEmpty()
        val activityName = root.className?.toString()
        val textNodes = mutableListOf<TextNode>()

        val queue = ArrayDeque<Pair<AccessibilityNodeInfo, Int>>()
        queue.add(root to 0)
        var processed = 0

        while (queue.isNotEmpty() && processed < 500) {
            val (node, depth) = queue.removeFirst()
            processed++
            if (depth > 40) continue

            val text = node.text?.toString()?.takeIf { it.isNotBlank() }
            val contentDescription = node.contentDescription?.toString()?.takeIf { it.isNotBlank() }

            if (text != null || contentDescription != null) {
                val bounds = AndroidRect()
                node.getBoundsInScreen(bounds)
                textNodes += TextNode(
                    text = text,
                    contentDescription = contentDescription,
                    bounds = Rect(bounds.left, bounds.top, bounds.width(), bounds.height()),
                    clickable = resolveClickableNode(node) != null,
                    editable = node.isEditable,
                )
            }

            if (depth < 40) {
                repeat(node.childCount) { index ->
                    node.getChild(index)?.let { queue.add(it to (depth + 1)) }
                }
            }
        }

        return ScreenState(
            packageName = packageName,
            activityName = activityName,
            textNodes = textNodes,
            screenshotPng = null,
        )
    }

    private fun focusedOrFirstEditableNode(): AccessibilityNodeInfo? {
        val focused = findFocus(AccessibilityNodeInfo.FOCUS_INPUT)
        if (focused?.isEditable == true) return focused
        return traverseNodes(rootInActiveWindow).firstOrNull { it.isEditable }
    }

    private fun traverseNodes(root: AccessibilityNodeInfo?): List<AccessibilityNodeInfo> {
        if (root == null) return emptyList()
        val result = mutableListOf<AccessibilityNodeInfo>()
        val queue = ArrayDeque<Pair<AccessibilityNodeInfo, Int>>()
        queue.add(root to 0)
        var processed = 0

        while (queue.isNotEmpty() && processed < 500) {
            val (node, depth) = queue.removeFirst()
            processed++
            if (depth > 40) continue
            result += node
            if (depth < 40) {
                repeat(node.childCount) { index ->
                    node.getChild(index)?.let { queue.add(it to (depth + 1)) }
                }
            }
        }
        return result
    }

    private fun resolveClickableNode(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
        var current = node
        while (current != null) {
            if (current.isClickable) return current
            current = current.parent
        }
        return null
    }

    private fun Bitmap.toPngByteArray(): ByteArray {
        val stream = ByteArrayOutputStream()
        compress(Bitmap.CompressFormat.PNG, 100, stream)
        return stream.toByteArray()
    }
}
