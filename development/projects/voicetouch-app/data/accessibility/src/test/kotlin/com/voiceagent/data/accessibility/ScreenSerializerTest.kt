package com.voiceagent.data.accessibility

import android.graphics.Rect as AndroidRect
import android.view.accessibility.AccessibilityNodeInfo
import com.google.common.truth.Truth.assertThat
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test

@Disabled("Requires Robolectric shadows for android.graphics.Rect operations")
class ScreenSerializerTest {
    @Test
    fun `empty actionable tree yields empty snapshot`() {
        val root = fakeNode(
            className = "android.view.View",
            clickable = false,
            visible = true,
            bounds = AndroidRect(0, 0, 200, 200),
            children = emptyList(),
        )
        val serializer = ScreenSerializer(maxElements = 40)
        val result = serializer.snapshot(root, "pkg", "Act", 1L).snapshot
        assertThat(result.elements).isEmpty()
        assertThat(result.totalVisible).isEqualTo(0)
    }

    @Test
    fun `login screen maps top-to-bottom ids`() {
        val user = fakeNode("android.widget.EditText", text = "Username", editable = true, bounds = AndroidRect(0, 10, 100, 40))
        val pass = fakeNode("android.widget.EditText", text = "Password", editable = true, bounds = AndroidRect(0, 60, 100, 90))
        val save = fakeNode("android.widget.Button", text = "Login", clickable = true, bounds = AndroidRect(0, 110, 100, 140))
        val deco = fakeNode("android.widget.ImageView", clickable = false, bounds = AndroidRect(0, 160, 100, 200))
        val root = fakeNode("android.view.View", bounds = AndroidRect(0, 0, 200, 400), children = listOf(user, pass, save, deco))

        val result = ScreenSerializer(maxElements = 40).snapshot(root, "pkg", "Act", 2L).snapshot
        assertThat(result.elements).hasSize(3)
        assertThat(result.elements.map { it.id }).containsExactly(1, 2, 3).inOrder()
        assertThat(result.elements.map { it.label }).containsExactly("Username", "Password", "Login").inOrder()
    }

    @Test
    fun `compact text contains truncation hint`() {
        val children = (1..5).map { idx ->
            fakeNode("android.widget.Button", text = "B$idx", clickable = true, bounds = AndroidRect(0, idx * 10, 50, idx * 10 + 5))
        }
        val root = fakeNode("android.view.View", bounds = AndroidRect(0, 0, 100, 100), children = children)
        val snapshot = ScreenSerializer(maxElements = 3).snapshot(root, "pkg", null, 3L).snapshot
        assertThat(snapshot.truncated).isTrue()
        assertThat(snapshot.toCompactText()).contains("... 2 more elements not shown")
    }
}

private fun fakeNode(
    className: String,
    text: String? = null,
    contentDescription: String? = null,
    clickable: Boolean = false,
    longClickable: Boolean = false,
    editable: Boolean = false,
    scrollable: Boolean = false,
    visible: Boolean = true,
    enabled: Boolean = true,
    focused: Boolean = false,
    checkable: Boolean = false,
    checked: Boolean = false,
    viewId: String? = null,
    bounds: AndroidRect,
    children: List<AccessibilityNodeInfo> = emptyList(),
): AccessibilityNodeInfo {
    val node = mockk<AccessibilityNodeInfo>(relaxed = true)
    every { node.className } returns className
    every { node.text } returns text
    every { node.contentDescription } returns contentDescription
    every { node.isClickable } returns clickable
    every { node.isLongClickable } returns longClickable
    every { node.isEditable } returns editable
    every { node.isScrollable } returns scrollable
    every { node.isVisibleToUser } returns visible
    every { node.isEnabled } returns enabled
    every { node.isFocused } returns focused
    every { node.isCheckable } returns checkable
    every { node.isChecked } returns checked
    every { node.viewIdResourceName } returns viewId
    every { node.childCount } returns children.size
    children.forEachIndexed { index, child ->
        every { node.getChild(index) } returns child
    }
    every { node.getBoundsInScreen(any()) } answers {
        val out = firstArg<AndroidRect>()
        out.set(bounds)
    }
    return node
}
