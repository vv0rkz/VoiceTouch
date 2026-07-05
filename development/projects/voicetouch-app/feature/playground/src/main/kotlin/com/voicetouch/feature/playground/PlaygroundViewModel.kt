package com.voicetouch.feature.playground

import android.content.Context
import androidx.lifecycle.viewModelScope
import com.voiceagent.domain.model.ActionPlan
import com.voiceagent.domain.model.ExecutionResult
import com.voiceagent.domain.model.RoutingMode
import com.voiceagent.domain.usecase.ExecuteTextCommandUseCase
import com.voiceagent.domain.usecase.ProcessingStep
import com.voicetouch.core.common.mvi.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface PlaygroundLogEntry {
    data class UserText(
        val text: String,
    ) : PlaygroundLogEntry

    data class Routed(
        val mode: RoutingMode,
    ) : PlaygroundLogEntry

    data class Planned(
        val plan: ActionPlan,
    ) : PlaygroundLogEntry

    data class Executed(
        val result: ExecutionResult,
    ) : PlaygroundLogEntry

    data class Failed(
        val reason: String,
    ) : PlaygroundLogEntry
}

data class PlaygroundState(
    val inputText: String,
    val log: List<PlaygroundLogEntry>,
    val isExecuting: Boolean,
    val suggestedCommands: List<String>,
) {
    companion object {
        fun initial(suggestions: List<String>): PlaygroundState = PlaygroundState(
            inputText = "",
            log = emptyList(),
            isExecuting = false,
            suggestedCommands = suggestions,
        )
    }
}

sealed interface PlaygroundIntent {
    data class UpdateInput(
        val text: String,
    ) : PlaygroundIntent

    data object Submit : PlaygroundIntent

    data class UseSuggestion(
        val text: String,
    ) : PlaygroundIntent

    data object Clear : PlaygroundIntent
}

sealed interface PlaygroundEffect

fun reducePlayground(
    state: PlaygroundState,
    intent: PlaygroundIntent,
): PlaygroundState = when (intent) {
    is PlaygroundIntent.UpdateInput -> state.copy(inputText = intent.text)
    is PlaygroundIntent.UseSuggestion -> state.copy(inputText = intent.text)
    PlaygroundIntent.Clear -> state.copy(log = emptyList())
    PlaygroundIntent.Submit -> state.copy(isExecuting = true)
}

@HiltViewModel
class PlaygroundViewModel
@Inject
constructor(
    private val executeTextCommandUseCase: ExecuteTextCommandUseCase,
    @ApplicationContext ctx: Context,
) : MviViewModel<PlaygroundState, PlaygroundIntent, PlaygroundEffect>(
    PlaygroundState.initial(
        listOf(
            ctx.getString(R.string.playground_suggestion_open_youtube),
            ctx.getString(R.string.playground_suggestion_back),
            ctx.getString(R.string.playground_suggestion_scroll_down),
        ),
    ),
) {
    override fun onIntent(intent: PlaygroundIntent) {
        setState { reducePlayground(it, intent) }
        when (intent) {
            PlaygroundIntent.Submit -> execute()
            is PlaygroundIntent.UpdateInput -> Unit
            is PlaygroundIntent.UseSuggestion -> Unit
            PlaygroundIntent.Clear -> Unit
        }
    }

    private fun execute() {
        val text = state.value.inputText.trim()
        if (text.isEmpty()) {
            setState { it.copy(isExecuting = false) }
            return
        }
        setState { it.copy(log = it.log + PlaygroundLogEntry.UserText(text)) }
        viewModelScope.launch {
            executeTextCommandUseCase(text).collectLatest { step ->
                when (step) {
                    is ProcessingStep.Routed ->
                        setState { st ->
                            st.copy(
                                log =
                                st.log + PlaygroundLogEntry.Routed(step.mode),
                            )
                        }
                    is ProcessingStep.Planned ->
                        setState { st ->
                            st.copy(
                                log =
                                st.log + PlaygroundLogEntry.Planned(step.plan),
                            )
                        }
                    is ProcessingStep.Executed ->
                        setState { st ->
                            st.copy(log = st.log + PlaygroundLogEntry.Executed(step.result), isExecuting = false)
                        }

                    is ProcessingStep.Failed ->
                        setState { st ->
                            st.copy(log = st.log + PlaygroundLogEntry.Failed(step.reason), isExecuting = false)
                        }

                    else -> Unit
                }
            }
        }
    }
}
