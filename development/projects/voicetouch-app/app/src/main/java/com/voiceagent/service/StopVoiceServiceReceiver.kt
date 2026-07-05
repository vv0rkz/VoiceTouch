package com.voiceagent.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat

public class StopVoiceServiceReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent?,
    ) {
        val stopIntent =
            Intent(context, VoiceOrchestratorService::class.java).apply {
                action = VoiceOrchestratorService.ACTION_STOP
            }
        ContextCompat.startForegroundService(context, stopIntent)
    }
}
