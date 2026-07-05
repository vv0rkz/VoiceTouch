package com.voiceagent.data.accessibility

import android.view.accessibility.AccessibilityNodeInfo
import com.google.common.truth.Truth.assertThat
import com.voiceagent.domain.model.ActionPlan
import com.voiceagent.domain.model.ErrorCode
import com.voiceagent.domain.model.ExecutionResult
import com.voiceagent.domain.model.ModeManager
import com.voiceagent.domain.model.Rect
import com.voiceagent.domain.model.ScreenSnapshot
import com.voiceagent.domain.model.ToolCall
import com.voiceagent.domain.model.ToolResult
import com.voiceagent.domain.port.ToolRegistry
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class AccessibilityActionExecutorTest {
    private val toolRegistry: ToolRegistry = mockk(relaxed = true)
    private val store = SnapshotRuntimeStore()
    private val modeManager = ModeManager()
    private val cursorOverlay: CursorOverlay = mockk(relaxed = true)
    private val executor = AccessibilityActionExecutor(toolRegistry, store, modeManager, cursorOverlay)
    private val mainDispatcher = StandardTestDispatcher()

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(mainDispatcher)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `snapshot mismatch returns internal error`() = runTest {
        val plan = ActionPlan(snapshotId = "plan", calls = listOf(ToolCall.Stop))
        val snapshot = snapshot("snap", 0L)
        val result = executor.execute(plan, snapshot)
        assertThat(result).isEqualTo(ExecutionResult.Error(ErrorCode.INTERNAL, "snapshot mismatch"))
    }

    @Test
    fun `tap invalid id returns invalid id error`() = runTest {
        val snapshot = snapshot("s1", 0L)
        val plan = ActionPlan(snapshotId = "s1", calls = listOf(ToolCall.TapElement(999)))
        val result = executor.execute(plan, snapshot)
        assertThat(result).isEqualTo(ExecutionResult.Error(ErrorCode.INVALID_ID, "unknown element id 999"))
    }

    @Test
    fun `stale snapshot returns snapshot stale`() = runTest {
        val node = mockk<AccessibilityNodeInfo>(relaxed = true)
        store.put("s2", windowGeneration = 5L, nodeMap = mapOf(1 to node))
        val snapshot = snapshot("s2", 5L)
        val plan = ActionPlan(snapshotId = "s2", calls = listOf(ToolCall.TapElement(1)))
        val result = executor.execute(plan, snapshot)
        assertThat(result).isEqualTo(ExecutionResult.Error(ErrorCode.SNAPSHOT_STALE, "snapshot became stale"))
    }

    @Test
    fun `tap element success performs click`() = runTest {
        val node = mockk<AccessibilityNodeInfo>(relaxed = true)
        every { node.performAction(AccessibilityNodeInfo.ACTION_CLICK) } returns true
        store.put("s3", windowGeneration = 0L, nodeMap = mapOf(1 to node))
        val snapshot = snapshot("s3", 0L)
        val plan = ActionPlan(snapshotId = "s3", calls = listOf(ToolCall.TapElement(1)))
        val result = executor.execute(plan, snapshot)
        assertThat(result).isEqualTo(ExecutionResult.Success)
    }

    @Test
    fun `cursor tap in normal mode returns unsupported with enable cursor hint`() = runTest {
        modeManager.setCursor(false)
        val snapshot = snapshot("s4", 0L)
        val plan = ActionPlan(snapshotId = "s4", calls = listOf(ToolCall.CursorTap))
        val result = executor.execute(plan, snapshot)
        assertThat(result).isEqualTo(
            ExecutionResult.Error(
                ErrorCode.UNSUPPORTED,
                "tool CursorTap not allowed in normal mode; emit enable_cursor first",
            ),
        )
    }

    @Test
    fun `enable cursor executes overlay show and succeeds`() = runTest {
        modeManager.setCursor(false)
        val snapshot = snapshot("s8", 0L)
        val plan = ActionPlan(snapshotId = "s8", calls = listOf(ToolCall.EnableCursor))

        val result = executor.execute(plan, snapshot)

        assertThat(result).isEqualTo(ExecutionResult.Success)
        verify(exactly = 1) { cursorOverlay.show() }
    }

    @Test
    fun `open app in cursor mode returns unsupported with disable cursor hint`() = runTest {
        modeManager.setCursor(true)
        val snapshot = snapshot("s5", 0L)
        val plan = ActionPlan(snapshotId = "s5", calls = listOf(ToolCall.OpenApp("Telegram")))
        val result = executor.execute(plan, snapshot)
        assertThat(result).isEqualTo(
            ExecutionResult.Error(
                ErrorCode.UNSUPPORTED,
                "tool OpenApp not allowed in cursor mode; emit disable_cursor first",
            ),
        )
    }

    @Test
    fun `registry unsupported failure maps to unsupported execution error`() = runTest {
        coEvery { toolRegistry.invoke(any()) } returns ToolResult.Failed("unsupported in phase1: media_control")
        val snapshot = snapshot("s6", 0L)
        val plan = ActionPlan(snapshotId = "s6", calls = listOf(ToolCall.MediaControl(com.voiceagent.domain.model.MediaAction.play)))

        val result = executor.execute(plan, snapshot)

        assertThat(result).isEqualTo(
            ExecutionResult.Error(ErrorCode.UNSUPPORTED, "unsupported in phase1: media_control"),
        )
    }

    @Test
    fun `registry generic failure maps to not found`() = runTest {
        coEvery { toolRegistry.invoke(any()) } returns ToolResult.Failed("action failed")
        val snapshot = snapshot("s7", 0L)
        val plan = ActionPlan(snapshotId = "s7", calls = listOf(ToolCall.OpenApp("UnknownApp")))

        val result = executor.execute(plan, snapshot)

        assertThat(result).isEqualTo(ExecutionResult.NotFound("action failed"))
    }
}

private fun snapshot(id: String, generation: Long): ScreenSnapshot = ScreenSnapshot(
    screenId = id,
    timestamp = 1L,
    windowGeneration = generation,
    appPackage = "pkg",
    activityName = null,
    elements = emptyList(),
    truncated = false,
    totalVisible = 0,
)
