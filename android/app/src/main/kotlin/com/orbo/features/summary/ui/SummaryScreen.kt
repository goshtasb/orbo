package com.orbo.features.summary.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.orbo.R
import com.orbo.features.summary.StepInEvent
import com.orbo.features.summary.state.SummaryUiState
import com.orbo.shared.format.clockTime
import com.orbo.shared.format.relativeDay
import com.orbo.shared.theme.OrboThemeExt
import com.orbo.shared.theme.Space

/** P9 Session summary: time, step-ins, apps used, one card per event with feedback. Events only, never content. */
@Composable
fun SummaryScreen(state: SummaryUiState, appLabel: (String) -> String, onBack: () -> Unit, onFeedback: (eventId: String, feedback: String?) -> Unit) {
    val session = state.session ?: return
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val subtitle = stringResource(
        R.string.p9_subtitle, relativeDay(context, session.startedAtEpochMs),
        clockTime(session.startedAtEpochMs), clockTime(session.endedAtEpochMs ?: session.startedAtEpochMs),
    )
    Scaffold(containerColor = colors.background, topBar = {
        Row(Modifier.fillMaxWidth().statusBarsPadding().height(72.dp).padding(horizontal = Space.x8), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.a11y_back), tint = colors.onSurface) }
            Column {
                Text(stringResource(R.string.p9_title, state.nickname), style = MaterialTheme.typography.titleLarge, color = colors.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            }
        }
    }) { padding ->
        LazyColumn(Modifier.padding(padding).fillMaxSize(), contentPadding = PaddingValues(Space.x16), verticalArrangement = Arrangement.spacedBy(Space.x12)) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(Space.x12)) {
                    StatCard(stringResource(R.string.p9_time), stringResource(R.string.minutes_short, session.minutes), Modifier.weight(1f))
                    StatCard(stringResource(R.string.p9_stepins), session.stepInCount.toString(), Modifier.weight(1f))
                }
            }
            if (state.apps.isNotEmpty()) {
                item { SectionLabel(stringResource(R.string.p9_apps_used)) }
                item { AppsUsedCard(state.apps) }
            }
            item { SectionLabel(stringResource(R.string.p9_stepins)) }
            if (session.events.isEmpty()) {
                item { EmptyStepIns() }
            } else {
                items(session.events, key = { it.id }) { event -> StepInCard(event, appLabel(event.appId), state.nickname, onFeedback) }
            }
            item { Footer() }
        }
    }
}

@Composable
private fun EmptyStepIns() {
    val colors = MaterialTheme.colorScheme
    SummaryCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.x10)) {
            Icon(Icons.Rounded.Check, null, tint = OrboThemeExt.colors.success)
            Text(stringResource(R.string.p9_none), style = MaterialTheme.typography.bodyMedium, color = colors.onSurface)
        }
    }
}

@Composable
private fun Footer() {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().padding(top = Space.x8), horizontalAlignment = Alignment.CenterHorizontally) {
        // Flow for "Orbo missed something?" is Round 2 (design/v1/README.md P9); the button is in the approved screen.
        TextButton(onClick = {}) { Text(stringResource(R.string.p9_missed), color = colors.onSurface) }
        Spacer(Modifier.height(Space.x8))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.x6)) {
            Icon(Icons.Rounded.Lock, null, Modifier.size(16.dp), tint = colors.onSurfaceVariant)
            Text(stringResource(R.string.p9_privacy), style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
internal fun SectionLabel(text: String) {
    Text(text, Modifier.padding(top = Space.x8), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
}

/** One step-in or nudge: meta line, category in plain words, kind line; serious badge or feedback buttons. */
@Composable
private fun StepInCard(event: StepInEvent, appName: String, nickname: String, onFeedback: (String, String?) -> Unit) {
    val colors = MaterialTheme.colorScheme
    SummaryCard {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text("${clockTime(event.atEpochMs)} · $appName", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                Text(categoryNameRes(event.category)?.let { stringResource(it) } ?: "", style = MaterialTheme.typography.bodyLarge, color = colors.onSurface)
                val kind = if (event.action == "nudge") stringResource(R.string.p9_kind_nudge, nickname) else stringResource(R.string.p9_kind_stepin, appName)
                Text(kind, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            }
            if (event.isSerious) { Spacer(Modifier.width(Space.x8)); SeriousChip() }
        }
        if (!event.isSerious) { Spacer(Modifier.height(Space.x12)); FeedbackRow(event, onFeedback) }
    }
}
