package com.voiceagent.service

import android.content.Context
import com.voiceagent.domain.model.AppLanguage
import com.voiceagent.domain.model.FeatureFlags
import com.voiceagent.domain.model.ExecutionResult
import com.voiceagent.domain.model.ModeManager
import com.voiceagent.domain.model.PlanContext
import com.voiceagent.domain.model.RecognitionEvent
import com.voiceagent.domain.model.RoutingMode
import com.voiceagent.domain.model.ServiceState
import com.voiceagent.domain.model.VoiceCommand
import com.voiceagent.domain.model.ToolCall
import com.voiceagent.domain.port.ActionExecutor
import com.voiceagent.domain.port.LlmRouter
import com.voiceagent.domain.port.ScreenStateProvider
import com.voiceagent.domain.port.ServiceController
import com.voiceagent.domain.port.SettingsRepository
import com.voiceagent.domain.port.Speaker
import com.voiceagent.domain.port.SpeechRecognizer
import com.voiceagent.domain.port.ToolRegistry
import com.voiceagent.overlay.OverlayPhase
import com.voiceagent.overlay.OverlayStateStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
public class VoiceSessionController @Inject constructor(
    private val recognizer: SpeechRecognizer,
    private val router: LlmRouter,
    private val toolRegistry: ToolRegistry,
    private val executor: ActionExecutor,
    private val screenStateProvider: ScreenStateProvider,
    private val speaker: Speaker,
    private val settings: SettingsRepository,
    private val modeManager: ModeManager,
    private val overlayStateStore: OverlayStateStore,
    @ApplicationContext private val ctx: Context,
) : ServiceController {
    private val _state: MutableStateFlow<ServiceState> = MutableStateFlow(ServiceState.Idle)
    override val state: StateFlow<ServiceState> = _state
    override val routingMode: StateFlow<RoutingMode> = router.currentMode
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var sessionJob: Job? = null
    private var finalizeGuardJob: Job? = null
    @Volatile
    private var finishCaptureRequested: Boolean = false
    @Volatile
    private var finishCaptureSent: Boolean = false

    override suspend fun start() {
        if (sessionJob?.isActive == true) return
        Timber.tag(TAG).d("Voice session starting")
        finishCaptureSent = false
        _state.value = ServiceState.Listening
        overlayStateStore.setPhase(OverlayPhase.LISTENING, locStr("listening", settings.language.first()))
        sessionJob = scope.launch { runSession() }
        requestFinishCaptureIfNeeded()
        if (finishCaptureRequested) {
            armFinalizeGuard()
        }
    }

    private suspend fun runSession() {
        try {
            val lang = settings.language.first()
            Timber.tag(TAG).d("Voice session listening language=%s", lang)
            val terminalEvent = recognizer.listen(lang)
                .onEach { event ->
                    when (event) {
                        is RecognitionEvent.Partial -> Unit
                        is RecognitionEvent.Ended ->
                            Timber.tag(TAG).d("Voice recognition ended event observed, waiting for terminal result")
                        else -> Unit
                    }
                }
                .filter { it is RecognitionEvent.Final || it is RecognitionEvent.Failed }
                .firstOrNull()

            when (terminalEvent) {
                is RecognitionEvent.Final -> handleUtterance(terminalEvent.text, lang)
                is RecognitionEvent.Failed -> {
                    Timber.tag(TAG).w("Voice recognition failed reason=%s", terminalEvent.reason)
                    overlayStateStore.showConfused(terminalEvent.reason.toString())
                    _state.value = ServiceState.Idle
                }
                null -> {
                    Timber.tag(TAG).w("Voice recognition closed without final or failed event")
                    overlayStateStore.showConfused(locStr("didnt_understand", lang))
                    _state.value = ServiceState.Idle
                }
                else -> Unit
            }
        } finally {
            finalizeGuardJob?.cancel()
            finalizeGuardJob = null
            finishCaptureRequested = false
            finishCaptureSent = false
            sessionJob = null
            if (_state.value == ServiceState.Listening) {
                _state.value = ServiceState.Idle
            }
            if (_state.value == ServiceState.Idle) overlayStateStore.setPhase(OverlayPhase.IDLE, "")
        }
    }

    private suspend fun handleUtterance(text: String, lang: AppLanguage) {
        Timber.tag(TAG).d("Handling utterance language=%s text=%s", lang, text)
        _state.value = ServiceState.Processing(text)
        overlayStateStore.setPhase(OverlayPhase.INTERPRETING, text)
        val command = VoiceCommand(text, lang, System.currentTimeMillis())
        val mode = modeManager.current()
        val schema = toolRegistry.schemaForLlm(mode, includeDeprecated = !FeatureFlags.useNewToolSchema)
        val snapshot = if (mode == ModeManager.Mode.CURSOR) null else screenStateProvider.currentSnapshot()
        val planResult = router.plan(
            PlanContext(
                command = command,
                schema = schema,
                snapshot = snapshot,
                mode = mode,
            ),
        )
        planResult.fold(
            onSuccess = { plan ->
                if (plan.calls.isEmpty()) {
                    Timber.tag(TAG).w("Voice utterance produced empty plan text=%s", text)
                    overlayStateStore.showConfused(locStr("didnt_understand", lang))
                    if (_state.value !is ServiceState.Error) _state.value = ServiceState.Idle
                    return
                }
                Timber.tag(TAG).d("Voice utterance plan calls=%d", plan.calls.size)
                _state.value = ServiceState.Executing(plan)
                overlayStateStore.setPhase(OverlayPhase.EXECUTING, "Executing: ${describeCall(plan.calls.first())}")
                overlayStateStore.pulseCue(describeCall(plan.calls.first()))
                val result = executor.execute(plan, snapshot ?: emptySnapshot())
                Timber.tag(TAG).d("Voice utterance execution result=%s", result::class.simpleName)
                handleExecutionResult(result, lang, plan.calls.first())
            },
            onFailure = {
                Timber.tag(TAG).w(it, "Voice utterance plan failed text=%s", text)
                _state.value = ServiceState.Error(it.message ?: "plan failed")
                overlayStateStore.showConfused(it.message ?: "plan failed")
            },
        )
        _state.value = ServiceState.Idle
    }

    private suspend fun handleExecutionResult(
        result: ExecutionResult,
        lang: AppLanguage,
        primaryCall: ToolCall,
    ) {
        when (result) {
            ExecutionResult.Success -> {
                overlayStateStore.setPhase(OverlayPhase.DONE, locStr("done", lang))
                overlayStateStore.pulseCue(describeCall(primaryCall))
            }
            is ExecutionResult.Clarification -> {
                overlayStateStore.showConfused(result.question)
            }
            is ExecutionResult.NotFound -> {
                overlayStateStore.showConfused(result.reason)
            }
            is ExecutionResult.Error -> {
                _state.value = ServiceState.Error(result.message)
                overlayStateStore.showConfused(result.message)
            }
        }
    }

    override suspend fun stop() {
        Timber.tag(TAG).d("Voice session stopping")
        finishCaptureRequested = false
        finishCaptureSent = false
        finalizeGuardJob?.cancel()
        finalizeGuardJob = null
        sessionJob?.cancel()
        sessionJob = null
        recognizer.cancel()
        speaker.stop()
        _state.value = ServiceState.Idle
        overlayStateStore.setPhase(OverlayPhase.IDLE, "")
    }

    override suspend fun finishCapture() {
        finishCaptureRequested = true
        if (_state.value != ServiceState.Listening && sessionJob?.isActive != true) return
        Timber.tag(TAG).d("Voice session finish_capture requested")
        requestFinishCaptureIfNeeded()
        armFinalizeGuard()
    }

    override suspend fun processText(text: String, language: AppLanguage) {
        Timber.tag(TAG).d("Processing text through service controller language=%s text=%s", language, text)
        handleUtterance(text, language)
    }

    // TODO(phase2): Move all localized phrases to string resources and reuse app localization pipeline.
    private fun locStr(key: String, language: AppLanguage): String = when (key) {
        "didnt_understand" -> if (language == AppLanguage.Ru) "Не понял команду" else "I didn't understand"
        "error_try_again" -> if (language == AppLanguage.Ru) "Произошла ошибка, попробуйте снова" else "Something went wrong, try again"
        "done" -> if (language == AppLanguage.Ru) "Готово" else "Done"
        "listening" -> if (language == AppLanguage.Ru) "Слушаю..." else "Listening..."
        "couldnt_complete" -> if (language == AppLanguage.Ru) "Не смог выполнить команду" else "Couldn't complete"
        else -> ctx.getString(com.voicetouch.voiceagent.R.string.app_name)
    }

    private companion object {
        const val TAG = "VoiceSession"
    }

    private suspend fun requestFinishCaptureIfNeeded() {
        if (!finishCaptureRequested || finishCaptureSent) return
        if (_state.value != ServiceState.Listening || sessionJob?.isActive != true) return
        finishCaptureSent = true
        recognizer.finishCapture()
    }

    private fun armFinalizeGuard() {
        finalizeGuardJob?.cancel()
        finalizeGuardJob = scope.launch {
            delay(4_500)
            if (_state.value == ServiceState.Listening && finishCaptureRequested) {
                Timber.tag(TAG).w("Voice session finalize guard fired without final result")
                stop()
            }
        }
    }

    private fun describeCall(call: com.voiceagent.domain.model.ToolCall): String = when (call) {
        is com.voiceagent.domain.model.ToolCall.OpenApp -> "opening ${call.name}"
        is com.voiceagent.domain.model.ToolCall.ScrollScreen -> "scrolling ${call.direction.name.lowercase()}"
        is com.voiceagent.domain.model.ToolCall.Go -> "navigating ${call.target.name.lowercase()}"
        com.voiceagent.domain.model.ToolCall.EnableCursor -> "enabling cursor"
        com.voiceagent.domain.model.ToolCall.DisableCursor -> "disabling cursor"
        else -> call::class.simpleName ?: "executing action"
    }

    private fun emptySnapshot() = com.voiceagent.domain.model.ScreenSnapshot(
        screenId = "cursor",
        timestamp = System.currentTimeMillis(),
        windowGeneration = 0L,
        appPackage = "",
        activityName = null,
        elements = emptyList(),
        truncated = false,
        totalVisible = 0,
    )
}
