package com.voiceagent.overlay

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

public enum class OverlayPhase {
    IDLE,
    AWAKENING,
    LISTENING,
    INTERPRETING,
    EXECUTING,
    CONFUSED,
    DONE,
}

public data class OverlayUiState(
    val isVisible: Boolean = false,
    val phase: OverlayPhase = OverlayPhase.IDLE,
    val bubbleText: String = "",
    val cueText: String = "",
    val cuePulseToken: Long = 0L,
    val isPressing: Boolean = false,
)

@Singleton
public class OverlayStateStore @Inject constructor() {
    private val _state: MutableStateFlow<OverlayUiState> = MutableStateFlow(OverlayUiState())
    public val state: StateFlow<OverlayUiState> = _state
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    public fun show() {
        _state.update { it.copy(isVisible = true) }
    }

    public fun hide() {
        _state.value = OverlayUiState(isVisible = false)
    }

    public fun setPhase(phase: OverlayPhase, bubbleText: String? = null) {
        _state.update { current ->
            current.copy(
                phase = phase,
                bubbleText = bubbleText ?: current.bubbleText,
            )
        }
    }

    public fun setBubbleText(text: String) {
        _state.update { it.copy(bubbleText = text) }
    }

    public fun setPressing(pressing: Boolean) {
        _state.update { it.copy(isPressing = pressing) }
    }

    public fun pulseCue(text: String) {
        _state.update { current ->
            current.copy(
                cueText = text,
                cuePulseToken = current.cuePulseToken + 1L,
            )
        }
    }

    public fun showConfused(
        message: String,
        ttlMs: Long = 2200L,
    ) {
        val token = state.value.cuePulseToken + 1L
        _state.update {
            it.copy(
                phase = OverlayPhase.CONFUSED,
                bubbleText = message,
                cuePulseToken = token,
            )
        }
        scope.launch {
            delay(ttlMs)
            val current = state.value
            if (current.cuePulseToken == token && current.phase == OverlayPhase.CONFUSED) {
                _state.update { it.copy(phase = OverlayPhase.IDLE, bubbleText = "") }
            }
        }
    }

    public fun showHint(
        message: String,
        ttlMs: Long = 1400L,
    ) {
        val token = state.value.cuePulseToken + 1L
        _state.update {
            it.copy(
                bubbleText = message,
                cuePulseToken = token,
            )
        }
        scope.launch {
            delay(ttlMs)
            val current = state.value
            if (current.cuePulseToken == token && current.phase == OverlayPhase.IDLE) {
                _state.update { it.copy(bubbleText = "") }
            }
        }
    }
}
