package com.voiceagent.data.accessibility

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test

class TextMatchingTest {
    @Test
    fun `exact mode requires equal normalized strings`() {
        assertThat(matchesText(candidate = " Open Settings ", query = "open settings", exact = true)).isTrue()
        assertThat(matchesText(candidate = "open", query = "open settings", exact = true)).isFalse()
    }

    @Test
    fun `fuzzy mode matches contains before distance`() {
        assertThat(matchesText(candidate = "Tap on continue button", query = "continue", exact = false)).isTrue()
    }

    @Test
    fun `fuzzy mode allows small typo distance`() {
        assertThat(matchesText(candidate = "settngs", query = "settings", exact = false)).isTrue()
    }

    @Test
    fun `fuzzy mode rejects distant words`() {
        assertThat(matchesText(candidate = "camera", query = "calculator", exact = false)).isFalse()
    }
}
