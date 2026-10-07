package com.orbo.features.overlay.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import com.orbo.features.ask.AskApi
import com.orbo.features.ask.AskOrboBubble
import com.orbo.features.ask.AskPhase
import com.orbo.features.ask.orboStateForAsk
import com.orbo.features.overlay.OrboPrompt
import com.orbo.features.overlay.state.OverlayController
import com.orbo.shared.orbo.OrboState
import com.orbo.shared.theme.Motion
import com.orbo.shared.theme.Space
import kotlinx.coroutines.delay

/**
 * Content of the overlay window: floating Orbo with drag/snap, the nudge bubble, and the step-in scrim.
 * [onMove] repositions the window (dp) or switches it to full screen while a step-in is shown.
 * K3 tap and X1 hold are forwarded through [OverlayController] hooks set by the host (next wiring step).
 */
@Composable
fun OverlayRoot(controller: OverlayController, ask: AskApi, bounds: FloatingBounds, profileId: String, sessionId: String, onMove: (x: Float, y: Float, fullScreen: Boolean) -> Unit) {
    val density = LocalDensity.current
    val prompt by controller.prompt.collectAsState()
    val askPhase by ask.phase.collectAsState()
    val start = remember(bounds) { bounds.start() }
    var x by remember { mutableFloatStateOf(start.first) }
    var y by remember { mutableFloatStateOf(start.second) }
    val stepIn = prompt as? OrboPrompt.StepIn
    LaunchedEffect(x, y, stepIn) { onMove(x, y, stepIn != null) }
    LaunchedEffect(prompt) { if (prompt is OrboPrompt.Nudge) { delay(Motion.NUDGE_VISIBLE_MS); controller.dismiss() } }
    if (stepIn != null) {
        StepInOverlay(stepIn, onDone = { controller.dismiss(); controller.onStepInDone?.invoke() })
        return
    }
    val nudge = prompt as? OrboPrompt.Nudge
    val onLeft = bounds.isOnLeft(x)
    val bubbleVisible = nudge != null || askPhase != AskPhase.Idle
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (bubbleVisible && !onLeft) { Bubble(nudge, askPhase); Spacer(Modifier.width(Space.x12)) }
        Box {
            FloatingOrbo(
                state = if (nudge != null) OrboState.Speaking else orboStateForAsk(askPhase),
                onTap = { controller.onTap?.invoke() },
                onHoldComplete = { controller.onHoldComplete?.invoke() },
                onDrag = { dx, dy -> x += dx / density.density; y += dy / density.density },
                onDragEnd = { x = bounds.snapX(x); y = bounds.clampY(y) },
            )
        }
        if (bubbleVisible && onLeft) { Spacer(Modifier.width(Space.x12)); Bubble(nudge, askPhase) }
    }
}

/** K4 nudge bubble wins over the K3 bubble; both sit on the side of Orbo facing the screen center. */
@Composable
private fun Bubble(nudge: OrboPrompt.Nudge?, askPhase: AskPhase) {
    if (nudge != null) OrboBubble(if (nudge.showCaption) nudge.line else null) else AskOrboBubble(askPhase)
}
