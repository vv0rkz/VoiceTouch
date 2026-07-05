package com.voiceagent.data.accessibility

import javax.inject.Inject

public open class AccessibilityServiceHolder
@Inject
constructor() {
    public open fun current(): VoiceAgentAccessibilityService? = VoiceAgentAccessibilityService.instance
}
