package com.orbo.features.overlay

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.orbo.features.overlay.ui.FloatingOrbo
import com.orbo.shared.orbo.OrboState
import kotlinx.coroutines.flow.StateFlow

/**
 * Public API of the `overlay` feature (S-01 §2.3): the ONLY file other features may import.
 * Owns: K2 floating Orbo over approved apps, K3 bubbles, K4 step-in / nudge rendering, X1 hold ring.
 * The overlay never reads the screen and never decides; it shows what `guardian` and `ask` tell it to.
 */
interface OverlayApi {
    val prompt: StateFlow<OrboPrompt?>

    /** Shows a step-in or nudge. The line is the brain's `Decision.line`, verbatim (Invariant 1). */
    fun present(prompt: OrboPrompt)

    fun dismiss()

    /** Puts floating Orbo over approved apps (K2) and shows the K6 notice. Needs the overlay permission (P6). */
    fun start(context: Context, profileId: String, sessionId: String, nickname: String, onTap: () -> Unit, onHoldComplete: () -> Unit)

    fun stop(context: Context)

    /** Who to tell when a step-in ended ([OK] or auto-return); the guardian returns the kid to the approved app. */
    fun setStepInDoneListener(listener: (() -> Unit)?)
}

sealed interface OrboPrompt {
    val line: String

    /** K4 step-in: scrim, Orbo at center, line (caption for 8–12), [OK], auto-return after [autoReturnMs]. */
    data class StepIn(override val line: String, val showCaption: Boolean, val autoReturnMs: Long) : OrboPrompt

    /** K4 nudge: bubble next to floating Orbo for ~5 s; the kid stays. */
    data class Nudge(override val line: String, val showCaption: Boolean) : OrboPrompt
}

/** The same floating Orbo (K2 gestures: tap, 2 s hold, drag) for hosts that draw it inside their own window (K1). */
@Composable
fun OrboFloatingDock(state: OrboState, onTap: () -> Unit, onHoldComplete: () -> Unit, modifier: Modifier = Modifier) {
    FloatingOrbo(state, onTap, onHoldComplete, onDrag = { _, _ -> }, onDragEnd = {}, modifier = modifier)
}
