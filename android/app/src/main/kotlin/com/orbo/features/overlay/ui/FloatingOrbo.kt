package com.orbo.features.overlay.ui

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.orbo.R
import com.orbo.shared.orbo.Orbo
import com.orbo.shared.orbo.OrboState
import com.orbo.shared.theme.Motion
import com.orbo.shared.theme.OrboThemeExt
import com.orbo.shared.theme.Size
import kotlinx.coroutines.delay

/**
 * K2 floating Orbo (64 dp). Tap under 8 dp → [onTap] (K3); hold 2 s → [onHoldComplete] (X1); drag follows the finger
 * and the host snaps/clamps the released position with [FloatingBounds]. Draws itself only; the window is the host's.
 */
@Composable
fun FloatingOrbo(state: OrboState, onTap: () -> Unit, onHoldComplete: () -> Unit, onDrag: (dx: Float, dy: Float) -> Unit, onDragEnd: () -> Unit, modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    val slopPx = with(density) { Motion.DRAG_SLOP_DP.dp.toPx() }
    var pressedAt by remember { mutableStateOf<Long?>(null) }
    var progress by remember { mutableFloatStateOf(0f) }
    val a11y = stringResource(R.string.a11y_orbo_floating)
    LaunchedEffect(pressedAt) {
        val start = pressedAt ?: run { progress = 0f; return@LaunchedEffect }
        while (true) {
            val p = holdProgress(System.currentTimeMillis() - start, Motion.HOLD_TO_EXIT_MS)
            progress = p
            if (p >= 1f) { pressedAt = null; onHoldComplete(); break }
            delay(16)
        }
    }
    Box(
        modifier.size(Size.holdRingBox).semantics { contentDescription = a11y }.pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown()
                val downAt = System.currentTimeMillis()
                pressedAt = downAt
                var moved = 0f to 0f
                var dragging = false
                drag(down.id) { change ->
                    val d = change.positionChange()
                    moved = (moved.first + d.x) to (moved.second + d.y)
                    if (!dragging && isDrag(moved.first, moved.second, slopPx)) { dragging = true; pressedAt = null }
                    if (dragging) { onDrag(d.x, d.y); change.consume() }
                }
                val held = System.currentTimeMillis() - downAt
                pressedAt = null
                when {
                    dragging -> onDragEnd()
                    held < Motion.HOLD_TO_EXIT_MS -> onTap()
                }
            }
        },
        contentAlignment = Alignment.Center,
    ) {
        if (progress > 0f) HoldRing(progress, OrboThemeExt.colors.holdRing)
        Orbo(state, Size.orboFloating)
    }
}
