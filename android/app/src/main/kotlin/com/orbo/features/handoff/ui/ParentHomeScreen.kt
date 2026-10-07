package com.orbo.features.handoff.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.orbo.R
import com.orbo.features.handoff.state.KidCardState
import com.orbo.features.handoff.state.ParentHomeUiState
import com.orbo.features.handoff.state.ParentTab
import com.orbo.features.summary.SessionRecord
import com.orbo.shared.orbo.Orbo
import com.orbo.shared.orbo.OrboState
import com.orbo.shared.theme.Radius
import com.orbo.shared.theme.Size
import com.orbo.shared.theme.Space

/** P8 Parent home: app bar with Orbo, kid cards, Quick Settings offer, bottom tabs Kids / Summaries / Settings. */
@Composable
fun ParentHomeScreen(
    state: ParentHomeUiState,
    onTab: (ParentTab) -> Unit,
    onHandOff: (KidCardState) -> Unit,
    onOpenSession: (SessionRecord) -> Unit,
    onDismissQsOffer: () -> Unit,
    message: String? = null, // refused hand-off (F1 step D); shown once, then cleared through [onMessageShown]
    messageAction: String? = null, // "Open settings" when the device has a screen to jump to
    onMessageAction: () -> Unit = {},
    onMessageShown: () -> Unit = {},
) {
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(message) {
        if (message != null) {
            val result = snackbar.showSnackbar(message, actionLabel = messageAction, duration = SnackbarDuration.Long)
            if (result == SnackbarResult.ActionPerformed) onMessageAction()
            onMessageShown()
        }
    }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbar) { data -> Snackbar(data, actionOnNewLine = true) } },
        topBar = { ParentAppBar(if (state.tab == ParentTab.Summaries) stringResource(R.string.tab_summaries) else stringResource(R.string.app_name)) },
        bottomBar = { ParentNavBar(state.tab, onTab) },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (state.tab) {
                ParentTab.Kids -> KidsTab(state, onHandOff, onOpenSession, onDismissQsOffer)
                ParentTab.Summaries -> SummariesTab(state.kids, onOpenSession)
                ParentTab.Settings -> Unit // P10 is Round 2 (design/README.md): no content until it is designed.
            }
        }
    }
}

@Composable
private fun ParentAppBar(title: String) {
    Row(Modifier.fillMaxWidth().statusBarsPadding().height(64.dp).padding(horizontal = Space.x16), verticalAlignment = Alignment.CenterVertically) {
        Orbo(OrboState.Idle, Size.orboAppBar)
        Spacer(Modifier.width(Space.x14))
        Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun ParentNavBar(tab: ParentTab, onTab: (ParentTab) -> Unit) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
        NavigationBarItem(tab == ParentTab.Kids, { onTab(ParentTab.Kids) }, { Icon(Icons.Rounded.Face, null) }, label = { Text(stringResource(R.string.tab_kids)) })
        NavigationBarItem(tab == ParentTab.Summaries, { onTab(ParentTab.Summaries) }, { Icon(Icons.Rounded.ReceiptLong, null) }, label = { Text(stringResource(R.string.tab_summaries)) })
        NavigationBarItem(tab == ParentTab.Settings, { onTab(ParentTab.Settings) }, { Icon(Icons.Rounded.Settings, null) }, label = { Text(stringResource(R.string.tab_settings)) })
    }
}

@Composable
private fun KidsTab(state: ParentHomeUiState, onHandOff: (KidCardState) -> Unit, onOpenSession: (SessionRecord) -> Unit, onDismissQsOffer: () -> Unit) {
    LazyColumn(contentPadding = androidx.compose.foundation.layout.PaddingValues(Space.x16), verticalArrangement = Arrangement.spacedBy(Space.x12)) {
        items(state.kids, key = { it.profile.id }) { kid -> KidCard(kid, { onHandOff(kid) }, onOpenSession) }
        if (state.qsOfferVisible) item { QsOfferCard(onDismissQsOffer) }
    }
}

/** Quick Settings offer (copy pending review). Both buttons dismiss; "Add tile" also requests the tile once it exists. */
@Composable
private fun QsOfferCard(onDismiss: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().background(colors.surfaceContainer, RoundedCornerShape(Radius.card)).padding(Space.x16)) {
        Row {
            Box(Modifier.size(56.dp).background(colors.onSurface, RoundedCornerShape(Radius.tileIcon)), contentAlignment = Alignment.Center) {
                Orbo(OrboState.Idle, 24.dp, glow = false)
            }
            Spacer(Modifier.width(Space.x14))
            Column {
                Text(stringResource(R.string.p8_qs_title), style = MaterialTheme.typography.bodyLarge, color = colors.onSurface)
                Text(stringResource(R.string.p8_qs_body), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(Space.x12))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.p8_qs_not_now), color = colors.onSurface) }
            Spacer(Modifier.width(Space.x8))
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = colors.onSurface, contentColor = colors.surface)) {
                Text(stringResource(R.string.p8_qs_add))
            }
        }
    }
}
