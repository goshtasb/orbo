package com.orbo.features.ask.state

import com.orbo.brain.AskGate
import com.orbo.brain.Profile
import com.orbo.features.ask.AskPhase
import com.orbo.features.summary.SummaryApi
import com.orbo.shared.speech.Speaker
import com.orbo.shared.theme.Motion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * K3 turn (docs/architecture/flows.md F3, brain-algorithm.md §6): listen → sensitive? scripted line + parent flag →
 * route. In this build there is no local model (SP1) and no relay, so every non-sensitive route ends in the
 * scripted fallback line. Every spoken line comes from brain data; the question and transcript are dropped.
 */
class AskTurn(
    private val gate: AskGate,
    private val speaker: Speaker,
    private val listener: SpeechListener,
    private val summaries: SummaryApi,
    private val hasLocalModel: Boolean = false,
) {
    private val _phase = MutableStateFlow<AskPhase>(AskPhase.Idle)
    val phase: StateFlow<AskPhase> = _phase

    suspend fun run(profile: Profile, sessionId: String, showCaption: Boolean) {
        try {
            _phase.value = AskPhase.Listening
            val question = listener.listen(Motion.LISTEN_MAX_MS).orEmpty()
            _phase.value = AskPhase.Thinking
            val route = gate.route(question, profile, hasLocalModel)
            if (route.flag != null) summaries.recordSensitiveFlag(sessionId)
            // "local" and "cloud" routes have no engine yet (SP1 / relay): fall back to the scripted line.
            val line = route.line ?: gate.route("", profile, hasLocalModel = false).line ?: return
            _phase.value = AskPhase.Speaking(if (showCaption) line else null)
            speaker.speak(line)
        } finally {
            _phase.value = AskPhase.Idle
        }
    }
}
