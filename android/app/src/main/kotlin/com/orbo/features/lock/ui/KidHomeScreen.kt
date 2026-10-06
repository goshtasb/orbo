package com.orbo.features.lock.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.orbo.R
import com.orbo.features.ask.AskOrboBubble
import com.orbo.features.ask.AskPhase
import com.orbo.features.ask.orboStateForAsk
import com.orbo.features.lock.state.KidHomeUiState
import com.orbo.features.overlay.OrboFloatingDock
import com.orbo.shared.apps.InstalledApp
import com.orbo.shared.orbo.SoundBars
import com.orbo.shared.theme.KidType
import com.orbo.shared.theme.OrboThemeExt
import com.orbo.shared.theme.Radius
import com.orbo.shared.theme.Size
import com.orbo.shared.theme.Space

/** K1 Kid home: greeting, 3-column grid of approved apps (icons from the apps themselves), Orbo bottom-right. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun KidHomeScreen(
    state: KidHomeUiState,
    askPhase: AskPhase = AskPhase.Idle,
    onOpen: (InstalledApp) -> Unit,
    onHold: (InstalledApp) -> Unit,
    onOrboTap: () -> Unit,
    onExitHold: () -> Unit = {},
) {
    val kid = OrboThemeExt.colors
    val profile = state.profile ?: return
    Box(Modifier.fillMaxSize().background(kid.kidBackground)) {
        Column(Modifier.padding(top = 72.dp, start = Space.x20, end = Space.x20)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.k1_greeting, profile.nickname), style = KidType.greeting, color = kid.kidOnBackground)
                if (state.greetingPlaying) {
                    Spacer(Modifier.width(Space.x14))
                    Box(Modifier.background(kid.bubble, RoundedCornerShape(Radius.badge * 2)).padding(horizontal = Space.x14, vertical = Space.x10)) {
                        SoundBars(color = kid.onBubble)
                    }
                }
            }
            Spacer(Modifier.height(Space.x40))
            LazyVerticalGrid(GridCells.Fixed(3), verticalArrangement = Arrangement.spacedBy(Space.x24), horizontalArrangement = Arrangement.spacedBy(Space.x10)) {
                items(state.apps, key = { it.packageName }) { app ->
                    KidAppTile(app, showLabel = !state.isLittle, speaking = state.speakingApp == app.packageName,
                        onOpen = { onOpen(app) }, onHold = { if (state.isLittle) onHold(app) })
                }
            }
        }
        // Floating Orbo start position (284, 640) in the 360×780 frame: 12 dp from the right, 76 dp above the bottom.
        // The bubble sits on the side facing the screen center (K3), 12 dp gap.
        Row(Modifier.align(Alignment.BottomEnd).padding(end = Size.edgeInset - 8.dp, bottom = 76.dp - 8.dp), verticalAlignment = Alignment.CenterVertically) {
            AskOrboBubble(askPhase)
            if (askPhase != AskPhase.Idle) Spacer(Modifier.width(Space.x12))
            OrboFloatingDock(orboStateForAsk(askPhase), onTap = onOrboTap, onHoldComplete = onExitHold)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun KidAppTile(app: InstalledApp, showLabel: Boolean, speaking: Boolean, onOpen: () -> Unit, onHold: () -> Unit) {
    val kid = OrboThemeExt.colors
    val a11y = stringResource(R.string.a11y_kid_app, app.label)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(Size.kidAppIcon).scale(if (speaking) 1.08f else 1f)
                .background(Color.Black.copy(alpha = 0.14f), RoundedCornerShape(Radius.kidAppIcon)) // hard 6 dp drop, drawn below
                .padding(bottom = 6.dp),
        ) {
            Box(
                Modifier.fillMaxSize().clip(RoundedCornerShape(Radius.kidAppIcon)).background(kid.bubble)
                    .combinedClickable(onClick = onOpen, onLongClick = onHold).semantics { contentDescription = a11y },
            ) {
                app.icon?.let { drawable ->
                    val bitmap = drawable.toBitmap(176, 176).asImageBitmap()
                    androidx.compose.foundation.Image(BitmapPainter(bitmap), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                }
            }
        }
        if (showLabel) {
            Spacer(Modifier.height(Space.x8))
            Text(app.label, style = KidType.appLabel, color = kid.kidOnBackground, textAlign = TextAlign.Center, modifier = Modifier.widthIn(max = 104.dp))
        }
    }
}
