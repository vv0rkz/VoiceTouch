package com.voiceagent.data.speech

public const val WhisperFrameMs: Long = 100L
public const val WhisperSilenceThreshold: Float = 0.01f

public fun detectEndOfSpeech(rmsHistory: List<Float>, silenceMs: Long): Boolean {
    if (silenceMs <= 0) return false
    val frames = (silenceMs / WhisperFrameMs).toInt().coerceAtLeast(1)
    if (rmsHistory.size < frames) return false
    return rmsHistory.takeLast(frames).all { it < WhisperSilenceThreshold }
}
