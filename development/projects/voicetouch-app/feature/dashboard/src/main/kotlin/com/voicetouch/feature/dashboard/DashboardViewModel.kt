package com.voicetouch.feature.dashboard

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewModelScope
import com.voiceagent.data.accessibility.isEnabled
import com.voiceagent.data.accessibility.openSettings
import com.voiceagent.domain.model.ModelStatus
import com.voiceagent.domain.model.RoutingMode
import com.voiceagent.domain.model.ServiceState
import com.voiceagent.domain.port.LlmRouter
import com.voiceagent.domain.port.ModelRepository
import com.voiceagent.domain.port.ServiceController
import com.voiceagent.domain.port.SettingsRepository
import com.voiceagent.domain.usecase.ObserveRoutingModeUseCase
import com.voiceagent.domain.usecase.ObserveServiceStateUseCase
import com.voicetouch.core.common.mvi.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardState(
    val serviceState: ServiceState,
    val routingMode: RoutingMode,
    val accessibilityEnabled: Boolean,
    val overlayPermissionGranted: Boolean,
    val serviceEnabled: Boolean,
    val activeRecognizerLabel: String,
    val isReady: Boolean,
    val hasInstalledModels: Boolean,
) {
    companion object {
        fun initial(): DashboardState = DashboardState(
            serviceState = ServiceState.Idle,
            routingMode = RoutingMode.Simple,
            accessibilityEnabled = false,
            overlayPermissionGranted = false,
            serviceEnabled = false,
            activeRecognizerLabel = "Android built-in",
            isReady = true,
            hasInstalledModels = false,
        )
    }
}

sealed interface DashboardIntent {
    data object ToggleService : DashboardIntent
    data object RefreshStatus : DashboardIntent
    data object OpenAccessibilitySettings : DashboardIntent
    data object OpenOverlayPermission : DashboardIntent
    data object OpenPlayground : DashboardIntent
    data object OpenSettings : DashboardIntent
    data object DismissError : DashboardIntent
}

sealed interface DashboardEffect {
    data class NavigateTo(val route: String) : DashboardEffect
    data class LaunchIntent(val intent: Intent) : DashboardEffect
}

fun reduceDashboard(state: DashboardState, intent: DashboardIntent): DashboardState = when (intent) {
    DashboardIntent.DismissError -> {
        if (state.serviceState is ServiceState.Error) state.copy(serviceState = ServiceState.Idle) else state
    }

    else -> state
}

@HiltViewModel
class DashboardViewModel @Inject constructor(
    observeState: ObserveServiceStateUseCase,
    observeRouting: ObserveRoutingModeUseCase,
    router: LlmRouter,
    modelRepository: ModelRepository,
    settings: SettingsRepository,
    private val controller: ServiceController,
    @ApplicationContext private val ctx: Context,
) : MviViewModel<DashboardState, DashboardIntent, DashboardEffect>(DashboardState.initial()) {

    init {
        viewModelScope.launch {
            observeState().collectLatest { serviceState ->
                setState { it.copy(serviceState = serviceState) }
            }
        }
        viewModelScope.launch {
            observeRouting().collectLatest { mode ->
                setState { it.copy(routingMode = mode) }
            }
        }
        viewModelScope.launch {
            router.isReady.collectLatest { ready ->
                setState { it.copy(isReady = ready) }
            }
        }
        viewModelScope.launch {
            modelRepository.models.collectLatest { statuses ->
                val installed = statuses.values.any { status -> status is ModelStatus.Installed }
                setState { it.copy(hasInstalledModels = installed) }
            }
        }
        viewModelScope.launch {
            settings.activeSpeechRecognizerId.collectLatest { recognizerId ->
                setState { it.copy(activeRecognizerLabel = recognizerLabel(recognizerId)) }
            }
        }
        setState { it.copy(accessibilityEnabled = isEnabled(ctx)) }
        viewModelScope.launch { refreshStatus() }
    }

    override fun onIntent(intent: DashboardIntent) {
        setState { reduceDashboard(it, intent) }
        when (intent) {
            DashboardIntent.ToggleService -> viewModelScope.launch {
                val running = isVoiceServiceRunning(ctx)
                setState { it.copy(serviceEnabled = running) }
                if (running) {
                    val stopIntent = Intent().apply {
                        setClassName(ctx, VOICE_SERVICE_CLASS)
                        action = ACTION_STOP
                    }
                    runCatching { ContextCompat.startForegroundService(ctx, stopIntent) }
                    setState { it.copy(serviceEnabled = false) }
                    return@launch
                }
                if (!state.value.overlayPermissionGranted) {
                    emit(DashboardEffect.LaunchIntent(createOverlayPermissionIntent(ctx)))
                    return@launch
                }
                val serviceIntent = Intent().apply {
                    setClassName(ctx, VOICE_SERVICE_CLASS)
                    action = ACTION_START
                }
                runCatching { ContextCompat.startForegroundService(ctx, serviceIntent) }
                    .onSuccess { setState { it.copy(serviceEnabled = true) } }
            }

            DashboardIntent.OpenAccessibilitySettings -> viewModelScope.launch {
                openSettings(ctx)
                refreshStatus()
            }

            DashboardIntent.OpenOverlayPermission -> viewModelScope.launch {
                emit(DashboardEffect.LaunchIntent(createOverlayPermissionIntent(ctx)))
            }
            DashboardIntent.RefreshStatus -> viewModelScope.launch { refreshStatus() }
            DashboardIntent.OpenPlayground -> viewModelScope.launch { emit(DashboardEffect.NavigateTo("playground")) }
            DashboardIntent.OpenSettings -> viewModelScope.launch { emit(DashboardEffect.NavigateTo("settings")) }
            DashboardIntent.DismissError -> Unit
        }
    }

    private suspend fun refreshStatus() {
        setState {
            it.copy(
                accessibilityEnabled = isEnabled(ctx),
                overlayPermissionGranted = canDrawOverlaysCompat(ctx),
                serviceEnabled = isVoiceServiceRunning(ctx),
            )
        }
    }
}

private fun canDrawOverlaysCompat(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(context)

private fun createOverlayPermissionIntent(context: Context): Intent =
    Intent(
        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
        Uri.parse("package:${context.packageName}"),
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

@Suppress("DEPRECATION")
private fun isVoiceServiceRunning(context: Context): Boolean {
    val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return false
    return manager.getRunningServices(Int.MAX_VALUE).any { it.service.className == VOICE_SERVICE_CLASS }
}

private const val VOICE_SERVICE_CLASS: String = "com.voiceagent.service.VoiceOrchestratorService"
private const val ACTION_START: String = "com.voiceagent.service.START"
private const val ACTION_STOP: String = "com.voiceagent.service.STOP"

private fun recognizerLabel(id: String): String = when (id) {
    "android-builtin" -> "Android built-in"
    "whisper-tiny-local" -> "Whisper tiny (on-device)"
    else -> id
}
