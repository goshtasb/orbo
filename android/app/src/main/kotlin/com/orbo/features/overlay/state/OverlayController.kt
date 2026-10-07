package com.orbo.features.overlay.state

import android.content.Context
import com.orbo.features.overlay.OrboPrompt
import com.orbo.features.overlay.platform.OrboOverlayService
import com.orbo.features.overlay.OverlayApi
import com.orbo.shared.orbo.OrboState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

/** Process-wide prompt state shared by the overlay window and whoever presents (guardian, ask). */
@Singleton
class OverlayController @Inject constructor() : OverlayApi {
    private val _prompt = MutableStateFlow<OrboPrompt?>(null)
    override val prompt: StateFlow<OrboPrompt?> = _prompt

    override fun present(prompt: OrboPrompt) { _prompt.value = prompt }
    override fun dismiss() { _prompt.value = null }

    override fun start(context: Context, profileId: String, sessionId: String, nickname: String, onTap: () -> Unit, onHoldComplete: () -> Unit) {
        this.onTap = onTap
        this.onHoldComplete = onHoldComplete
        OrboOverlayService.start(context, profileId, sessionId, nickname)
    }

    override fun setStepInDoneListener(listener: (() -> Unit)?) { onStepInDone = listener }

    override fun stop(context: Context) {
        onTap = null; onHoldComplete = null; onStepInDone = null
        _prompt.value = null
        OrboOverlayService.stop(context)
    }

    /** Floating Orbo's animation state while no prompt shows (ask sets Listening/Thinking/Speaking). */
    val orboState = MutableStateFlow(OrboState.Idle)

    /** Hooks the kid-mode host installs: K3 on tap, X1 on a completed 2 s hold, return-to-app after a step-in. */
    @Volatile var onTap: (() -> Unit)? = null
    @Volatile var onHoldComplete: (() -> Unit)? = null
    @Volatile var onStepInDone: (() -> Unit)? = null
}
