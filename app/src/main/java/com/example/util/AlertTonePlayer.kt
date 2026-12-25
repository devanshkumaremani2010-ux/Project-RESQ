package com.example.util

import android.media.AudioManager
import android.media.ToneGenerator

class AlertTonePlayer {
    private var generator: ToneGenerator? = null

    fun beep(urgent: Boolean = false) {
        try {
            if (generator == null) {
                generator = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 75)
            }
            val tone = if (urgent) ToneGenerator.TONE_PROP_BEEP2 else ToneGenerator.TONE_PROP_BEEP
            val durationMs = if (urgent) 160 else 95
            generator?.startTone(tone, durationMs)
        } catch (_: Exception) {
            // Silently ignore if audio sink is unavailable in test/emulator container
        }
    }

    fun release() {
        try {
            generator?.release()
        } catch (_: Exception) {
            // Ignore cleanup errors
        } finally {
            generator = null
        }
    }
}
