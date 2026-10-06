package com.orbo.features.ask.state

import com.orbo.brain.AskGate
import com.orbo.features.ask.AskApi
import com.orbo.features.ask.AskPhase
import com.orbo.features.summary.SummaryApi
import com.orbo.shared.brain.toBrainProfile
import com.orbo.shared.profile.AgeBand
import com.orbo.shared.profile.ProfileRepository
import com.orbo.shared.speech.Speaker
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

/** Runs one K3 turn for a profile. No local model and no relay in this build → scripted lines only. */
@Singleton
class AskCoordinator @Inject constructor(
    gate: AskGate,
    speaker: Speaker,
    listener: SpeechListener,
    summaries: SummaryApi,
    private val profiles: ProfileRepository,
) : AskApi {
    private val turn = AskTurn(gate, speaker, listener, summaries, hasLocalModel = false)
    override val phase: StateFlow<AskPhase> get() = turn.phase

    override suspend fun ask(profileId: String, sessionId: String) {
        if (turn.phase.value != AskPhase.Idle) return
        val profile = profiles.current().profiles.firstOrNull { it.id == profileId } ?: return
        turn.run(profile.toBrainProfile(), sessionId, showCaption = profile.ageBand == AgeBand.big)
    }
}
