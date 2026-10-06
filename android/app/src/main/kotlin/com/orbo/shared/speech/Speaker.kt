package com.orbo.shared.speech

/**
 * Orbo's voice. Callers pass only text that is either a scripted line from brain data or an answer that
 * passed `AskGate.checkAnswer` (S-05 §2 "guards wrap outcomes"). Audio is never recorded or stored.
 */
interface Speaker {
    /** Speaks [text] and returns when the utterance finished or was stopped. */
    suspend fun speak(text: String)

    fun stop()
}
