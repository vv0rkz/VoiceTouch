package com.voiceagent.domain.model

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test

class ScreenSnapshotFormatTest {
    @Test
    fun `toCompactText formats state and truncation`() {
        val snapshot = ScreenSnapshot(
            screenId = "s1",
            timestamp = 1L,
            windowGeneration = 2L,
            appPackage = "com.app",
            activityName = "Main",
            elements = listOf(
                ScreenElement(
                    id = 1,
                    type = ElementType.BUTTON,
                    label = "Save",
                    actions = setOf(ElementAction.TAP),
                    state = ElementState(),
                    bounds = Rect(0, 0, 10, 10),
                ),
                ScreenElement(
                    id = 2,
                    type = ElementType.EDIT_TEXT,
                    label = "Password",
                    actions = setOf(ElementAction.INPUT),
                    state = ElementState(focused = true, empty = true),
                    bounds = Rect(0, 20, 10, 10),
                ),
            ),
            truncated = true,
            totalVisible = 5,
        )

        val compact = snapshot.toCompactText()
        assertThat(compact).contains("[1] Button \"Save\"")
        assertThat(compact).contains("[2] Edit Text \"Password\" (focused, empty)")
        assertThat(compact).contains("... 3 more elements not shown")
    }

    @Test
    fun `toAgentJson emits stable key set`() {
        val snapshot = ScreenSnapshot(
            screenId = "sid",
            timestamp = 10L,
            windowGeneration = 3L,
            appPackage = "com.app",
            activityName = null,
            elements = listOf(
                ScreenElement(
                    id = 1,
                    type = ElementType.IMAGE,
                    label = "Preview",
                    actions = setOf(ElementAction.TAP),
                    state = ElementState(enabled = false),
                    bounds = Rect(0, 0, 10, 10),
                ),
            ),
            truncated = false,
            totalVisible = 1,
        )
        val json = snapshot.toAgentJson()
        assertThat(json).contains("\"screen_id\":\"sid\"")
        assertThat(json).contains("\"window_generation\":3")
        assertThat(json).contains("\"actions\":[\"tap\"]")
        assertThat(json).contains("\"enabled\":false")
        assertThat(json).contains("\"truncated\":false")
    }
}
