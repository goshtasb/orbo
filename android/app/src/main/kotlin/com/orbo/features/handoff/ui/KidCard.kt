package com.orbo.features.handoff.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.FrontHand
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orbo.R
import com.orbo.features.handoff.state.KidCardState
import com.orbo.features.summary.SessionRecord
import com.orbo.shared.format.relativeDay
import com.orbo.shared.profile.AgeBand
import com.orbo.shared.theme.OrboThemeExt
import com.orbo.shared.theme.Radius
import com.orbo.shared.theme.Size
import com.orbo.shared.theme.Space

/** P8 kid card: avatar + name + band, last-session row (opens P9), "Hand to {name}" (design/v1/README.md P8). */
@Composable
fun KidCard(kid: KidCardState, onHandOff: () -> Unit, onOpenSession: (SessionRecord) -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val extra = OrboThemeExt.colors
    Column(
        modifier.fillMaxWidth().background(colors.surfaceContainerLowest, RoundedCornerShape(Radius.cardLarge))
            .border(1.dp, colors.outlineVariant, RoundedCornerShape(Radius.cardLarge)).padding(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(Size.avatar).background(extra.avatar, CircleShape), contentAlignment = Alignment.Center) {
                Text(kid.profile.nickname.take(1).uppercase(), color = extra.onAvatar, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }
            Spacer(Modifier.width(Space.x14))
            Column {
                Text(kid.profile.nickname, style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                Text(
                    stringResource(if (kid.profile.ageBand == AgeBand.little) R.string.age_little else R.string.age_big),
                    style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(Space.x14))
        LastSessionRow(kid.lastSession, onOpenSession)
        Spacer(Modifier.height(Space.x14))
        Button(
            onClick = onHandOff,
            modifier = Modifier.fillMaxWidth().height(Size.primaryButton),
            colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary),
        ) {
            Icon(Icons.Rounded.FrontHand, contentDescription = null)
            Spacer(Modifier.width(Space.x10))
            Text(stringResource(R.string.p8_hand_to, kid.profile.nickname), fontWeight = FontWeight.Bold, fontSize = 17.sp)
        }
    }
}

@Composable
private fun LastSessionRow(session: SessionRecord?, onOpen: (SessionRecord) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val text = session?.let { sessionLine(it) } ?: stringResource(R.string.p8_no_sessions)
    val a11y = stringResource(R.string.a11y_last_session, text)
    Row(
        Modifier.fillMaxWidth().defaultMinSize(minHeight = Size.touchMin)
            .background(colors.surfaceContainer, RoundedCornerShape(Radius.row))
            .then(if (session != null) Modifier.clickable { onOpen(session) } else Modifier)
            .padding(horizontal = Space.x12, vertical = Space.x10).semantics { contentDescription = a11y },
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.x10),
    ) {
        Icon(Icons.Rounded.History, null, tint = colors.onSurfaceVariant)
        Text(text, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = colors.onSurface)
        if (session != null && session.seriousCount > 0) SeriousBadge(stringResource(R.string.p8_serious_count, session.seriousCount))
        if (session != null) Icon(Icons.Rounded.ChevronRight, null, tint = colors.onSurfaceVariant)
    }
}

/** "Yesterday · 42 min · 1 step-in": day, duration and a count. Never content (Invariant 3). */
@Composable
fun sessionLine(session: SessionRecord): String {
    val context = LocalContext.current
    return stringResource(
        R.string.p8_last_session,
        relativeDay(context, session.startedAtEpochMs),
        stringResource(R.string.minutes_short, session.minutes),
        pluralStringResource(R.plurals.p8_stepin_count, session.stepInCount, session.stepInCount),
    )
}

/** Flag icon plus a word, never color alone (design/v1/accessibility.md). */
@Composable
fun SeriousBadge(label: String, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier.background(colors.tertiaryContainer, RoundedCornerShape(Radius.badge)).padding(horizontal = Space.x10, vertical = Space.x4),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.x4),
    ) {
        Icon(Icons.Rounded.Flag, null, Modifier.size(16.dp), tint = colors.onTertiaryContainer)
        Text(label, color = colors.onTertiaryContainer, style = MaterialTheme.typography.labelSmall)
    }
}
