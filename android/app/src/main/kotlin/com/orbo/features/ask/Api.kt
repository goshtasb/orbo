package com.orbo.features.ask

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.orbo.features.ask.ui.AskBubble
import com.orbo.features.ask.ui.orboStateFor
import com.orbo.shared.orbo.OrboState

/**
 * Public API of the `ask` feature (S-01 §2.3): the ONLY file other features may import.
 * Owns: K3 Ask Orbo: tap-to-talk, routing through the brain's AskGate, speaking the checked answer.
 */
interface AskApi {
    /** One tap-to-talk turn: listen → route → speak. Returns when Orbo is done talking. */
    suspend fun ask(profileId: String, sessionId: String)

    val phase: kotlinx.coroutines.flow.StateFlow<AskPhase>
}

/** What K3 shows while a turn runs. */
sealed interface AskPhase {
    data object Idle : AskPhase
    data object Listening : AskPhase
    data object Thinking : AskPhase
    data class Speaking(val caption: String?) : AskPhase
}

/** K3 bubble for hosts that draw Orbo in their own window (K1): mic + bars, dots, caption or volume + bars. */
@Composable
fun AskOrboBubble(phase: AskPhase, modifier: Modifier = Modifier) = AskBubble(phase, modifier)

/** Orbo's animation state for a K3 phase. */
fun orboStateForAsk(phase: AskPhase): OrboState = orboStateFor(phase)
