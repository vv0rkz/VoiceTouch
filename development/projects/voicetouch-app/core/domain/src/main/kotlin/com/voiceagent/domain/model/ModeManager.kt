package com.voiceagent.domain.model

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
public class ModeManager @Inject constructor() {
    public enum class Mode { NORMAL, CURSOR }

    private val _current: MutableStateFlow<Mode> = MutableStateFlow(Mode.NORMAL)
    public val current: StateFlow<Mode> = _current.asStateFlow()

    public fun current(): Mode = _current.value

    public fun setCursor(on: Boolean) {
        val target = if (on) Mode.CURSOR else Mode.NORMAL
        if (_current.value != target) _current.value = target
    }

    public fun activeSchemaName(): String = if (current() == Mode.CURSOR) "cursor" else "normal"
}
