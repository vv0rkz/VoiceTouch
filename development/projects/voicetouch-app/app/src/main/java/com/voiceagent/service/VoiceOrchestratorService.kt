package com.voiceagent.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import com.voiceagent.domain.model.RoutingMode
import com.voiceagent.domain.model.ServiceState
import com.voiceagent.domain.port.ServiceController
import com.voiceagent.overlay.OverlayPhase
import com.voiceagent.overlay.OverlayStateStore
import com.voiceagent.overlay.OverlayWindowController
import com.voicetouch.voiceagent.R
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
public class VoiceOrchestratorService : LifecycleService() {
    @Inject
    lateinit var controller: ServiceController
    @Inject
    lateinit var overlayWindowController: OverlayWindowController
    @Inject
    lateinit var overlayStateStore: OverlayStateStore

    private var stateJob: Job? = null
    private var modeJob: Job? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        ensureChannel()
        startForeground(NOTIFICATION_ID, buildNotification(controller.state.value, controller.routingMode.value))
        overlayWindowController.bind(
            scope = lifecycleScope,
            listener = object : OverlayWindowController.PushToTalkListener {
                override fun onPressStart() {
                    lifecycleScope.launch { controller.start() }
                }

                override fun onPressEnd() {
                    lifecycleScope.launch { controller.finishCapture() }
                }
            },
        )
        observeStateIfNeeded()
        when (intent?.action) {
            ACTION_START -> {
                overlayStateStore.setPhase(OverlayPhase.IDLE, "")
                overlayWindowController.show()
            }
            ACTION_STOP -> lifecycleScope.launch {
                controller.stop()
                overlayWindowController.hide()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        stateJob?.cancel()
        modeJob?.cancel()
        overlayWindowController.unbind()
        super.onDestroy()
    }

    private fun observeStateIfNeeded() {
        if (stateJob == null) {
            stateJob = lifecycleScope.launch {
                controller.state.collect { updateNotification(it, controller.routingMode.value) }
            }
        }
        if (modeJob == null) {
            modeJob = lifecycleScope.launch {
                controller.routingMode.collect { updateNotification(controller.state.value, it) }
            }
        }
    }

    private fun updateNotification(state: ServiceState, mode: RoutingMode) {
        val notification = buildNotification(state, mode)
        (getSystemService(NotificationManager::class.java)).notify(NOTIFICATION_ID, notification)
    }

    private fun buildNotification(state: ServiceState, mode: RoutingMode): Notification {
        val stopIntent = Intent(this, StopVoiceServiceReceiver::class.java).setAction(ACTION_STOP)
        val stopPendingIntent = PendingIntent.getBroadcast(
            this,
            1002,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentTitle(getString(R.string.app_name))
            .setContentText("${stateLabel(state)} (${modeLabel(mode)})")
            .setOngoing(true)
            .addAction(android.R.drawable.ic_media_pause, getString(R.string.service_stop_action), stopPendingIntent)
            .build()
    }

    private fun stateLabel(state: ServiceState): String = when (state) {
        ServiceState.Idle -> getString(R.string.service_state_idle)
        ServiceState.Listening -> getString(R.string.service_state_listening)
        is ServiceState.Processing -> getString(R.string.service_state_processing)
        is ServiceState.Executing -> getString(R.string.service_state_executing)
        is ServiceState.Error -> getString(R.string.service_state_error)
    }

    private fun modeLabel(mode: RoutingMode): String = when (mode) {
        RoutingMode.Simple -> getString(R.string.routing_mode_simple)
        RoutingMode.Agentic -> getString(R.string.routing_mode_agentic)
        is RoutingMode.Forced -> when (mode.role) {
            com.voiceagent.domain.model.ProviderRole.QuickCommand -> getString(R.string.routing_mode_simple)
            com.voiceagent.domain.model.ProviderRole.AgenticReasoning -> getString(R.string.routing_mode_agentic)
        }
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = getSystemService(NotificationManager::class.java)
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                getString(R.string.app_name),
                NotificationManager.IMPORTANCE_LOW,
            ),
        )
    }

    public companion object {
        public const val CHANNEL_ID: String = "voice_agent_service"
        public const val ACTION_START: String = "com.voiceagent.service.START"
        public const val ACTION_STOP: String = "com.voiceagent.service.STOP"
        private const val NOTIFICATION_ID: Int = 1001
    }
}
