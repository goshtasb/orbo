package com.orbo.features.ask.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.orbo.R
import com.orbo.features.ask.AskPhase
import com.orbo.shared.orbo.OrboState
import com.orbo.shared.orbo.SoundBars
import com.orbo.shared.theme.KidType
import com.orbo.shared.theme.OrboThemeExt
import com.orbo.shared.theme.Radius
import com.orbo.shared.theme.Size
import com.orbo.shared.theme.Space

/** Orbo's animation state for a K3 phase. */
fun orboStateFor(phase: AskPhase): OrboState = when (phase) {
    AskPhase.Idle -> OrboState.Idle
    AskPhase.Listening -> OrboState.Listening
    AskPhase.Thinking -> OrboState.Thinking
    is AskPhase.Speaking -> OrboState.Speaking
}

/** K3 bubble beside Orbo: mic + bars (listening), three dots (thinking), caption or volume + bars (speaking). */
@Composable
fun AskBubble(phase: AskPhase, modifier: Modifier = Modifier) {
    val kid = OrboThemeExt.colors
    val label = when (phase) {
        AskPhase.Listening -> stringResource(R.string.a11y_orbo_listening)
        AskPhase.Thinking -> stringResource(R.string.a11y_orbo_thinking)
        is AskPhase.Speaking -> stringResource(R.string.a11y_orbo_speaking)
        AskPhase.Idle -> return
    }
    Row(
        modifier.widthIn(max = Size.captionMaxWidth).background(kid.bubble, RoundedCornerShape(Radius.bubble))
            .padding(horizontal = Space.x16, vertical = Space.x12).semantics { contentDescription = label; liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when (phase) {
            AskPhase.Listening -> { Icon(Icons.Rounded.Mic, null, tint = kid.onBubble); Spacer(Modifier.width(Space.x8)); SoundBars(color = kid.onBubble, bars = 3) }
            AskPhase.Thinking -> repeat(3) { i -> if (i > 0) Spacer(Modifier.width(Space.x6)); Box(Modifier.size(8.dp).background(kid.onBubble, CircleShape)) }
            is AskPhase.Speaking -> if (phase.caption != null) Text(phase.caption, style = KidType.caption, color = kid.onBubble) else {
                Icon(Icons.AutoMirrored.Rounded.VolumeUp, null, tint = kid.onBubble); Spacer(Modifier.width(Space.x8)); SoundBars(color = kid.onBubble, bars = 5)
            }
            AskPhase.Idle -> Unit
        }
    }
}
