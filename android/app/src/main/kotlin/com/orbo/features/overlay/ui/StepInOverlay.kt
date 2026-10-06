package com.orbo.features.overlay.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.orbo.R
import com.orbo.features.overlay.OrboPrompt
import com.orbo.shared.orbo.Orbo
import com.orbo.shared.orbo.OrboState
import com.orbo.shared.orbo.SoundBars
import com.orbo.shared.theme.KidType
import com.orbo.shared.theme.Motion
import com.orbo.shared.theme.OrboThemeExt
import com.orbo.shared.theme.Radius
import com.orbo.shared.theme.Size
import com.orbo.shared.theme.Space
import kotlinx.coroutines.delay

/**
 * K4 step-in: 80 % scrim over 0.4 s (never a flash), Orbo pops in at 180 dp, the copy-deck line (caption for 8–12,
 * speaking pill for 4–7), [OK] skips the wait, a 120×6 bar fills over the auto-return time. No red, ever.
 */
@Composable
fun StepInOverlay(prompt: OrboPrompt.StepIn, onDone: () -> Unit, modifier: Modifier = Modifier) {
    val kid = OrboThemeExt.colors
    val scrim by animateFloatAsState(1f, tween(Motion.STEP_IN_SCRIM_FADE_MS), label = "scrim")
    val progress by animateFloatAsState(1f, tween(prompt.autoReturnMs.toInt().coerceAtLeast(1)), label = "autoReturn")
    LaunchedEffect(prompt) { delay(prompt.autoReturnMs); onDone() }
    Box(modifier.fillMaxSize().graphicsLayer { alpha = scrim }.background(kid.stepInScrim), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = Space.x32)) {
            Orbo(OrboState.StepIn, Size.orboStepIn)
            Spacer(Modifier.height(Space.x24))
            if (prompt.showCaption) {
                Text(
                    prompt.line, style = KidType.stepInCaption, color = kid.onBubble, textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(max = Size.stepCaptionMaxWidth).background(kid.bubble, RoundedCornerShape(Radius.cardLarge))
                        .padding(horizontal = 20.dp, vertical = 18.dp).semantics { liveRegion = LiveRegionMode.Polite },
                )
            } else {
                Box(Modifier.background(kid.bubble, RoundedCornerShape(Radius.badge * 2)).padding(horizontal = Space.x16, vertical = Space.x12)) {
                    SoundBars(color = kid.onBubble, bars = 5)
                }
            }
            Spacer(Modifier.height(Space.x24))
            Button(
                onClick = onDone, modifier = Modifier.height(Size.okButton).defaultMinSize(minWidth = Size.okButtonMinWidth),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
            ) {
                Icon(Icons.Rounded.Check, null)
                Spacer(Modifier.width(Space.x8))
                Text(stringResource(R.string.k_ok), style = KidType.okButton)
            }
            Spacer(Modifier.height(Space.x12))
            Box(Modifier.width(120.dp).height(6.dp).background(kid.bubble.copy(alpha = 0.3f), RoundedCornerShape(Radius.barTrack))) {
                Box(Modifier.fillMaxWidth(progress).height(6.dp).background(MaterialTheme.colorScheme.primary, RoundedCornerShape(Radius.barTrack)))
            }
        }
    }
}

/** K4 nudge and K3 answer bubble: white, radius 22, max width 232; caption for 8–12 or sound bars for 4–7. */
@Composable
fun OrboBubble(text: String?, modifier: Modifier = Modifier) {
    val kid = OrboThemeExt.colors
    Box(modifier.widthIn(max = Size.captionMaxWidth).background(kid.bubble, RoundedCornerShape(Radius.bubble))
        .padding(horizontal = Space.x16, vertical = Space.x12).semantics { liveRegion = LiveRegionMode.Polite }) {
        if (text != null) Text(text, style = KidType.caption, color = kid.onBubble) else SoundBars(color = kid.onBubble, bars = 5)
    }
}
