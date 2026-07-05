package com.voiceagent.data.accessibility

import android.content.Context
import android.content.Intent
import android.provider.Settings

public fun isEnabled(context: Context): Boolean {
    val enabledServices =
        Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
        ) ?: return false

    val serviceName = "${context.packageName}/${VoiceAgentAccessibilityService::class.java.name}"
    return enabledServices.split(':').any { it.equals(serviceName, ignoreCase = true) }
}

public fun openSettings(context: Context) {
    val intent =
        Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
}
