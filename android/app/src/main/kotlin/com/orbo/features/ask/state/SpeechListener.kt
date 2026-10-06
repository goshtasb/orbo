package com.orbo.features.ask.state

/**
 * On-device speech to text. Audio stays in RAM and is dropped after transcription (S-05 §3); nothing is written.
 * Returns the transcript, or null when nothing usable was heard. The Android recognizer is the v1 baseline.
 */
fun interface SpeechListener {
    suspend fun listen(maxMs: Long): String?
}
