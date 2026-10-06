package com.orbo.features.handoff.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orbo.R
import com.orbo.features.handoff.state.KidCardState
import com.orbo.features.summary.SessionRecord
import com.orbo.shared.theme.OrboThemeExt
import com.orbo.shared.theme.Radius
import com.orbo.shared.theme.Size
import com.orbo.shared.theme.Space

/** P8 Summaries tab: one row per kid with the latest session line; tapping opens P9 (design 02_P8_summaries-tab). */
@Composable
fun SummariesTab(kids: List<KidCardState>, onOpenSession: (SessionRecord) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val extra = OrboThemeExt.colors
    val rows = kids.filter { it.lastSession != null }.sortedByDescending { it.lastSession?.startedAtEpochMs ?: 0L }
    LazyColumn(contentPadding = PaddingValues(Space.x16), verticalArrangement = Arrangement.spacedBy(Space.x12)) {
        items(rows, key = { it.profile.id }) { kid ->
            val session = kid.lastSession ?: return@items
            Row(
                Modifier.fillMaxWidth().background(colors.surfaceContainerLowest, RoundedCornerShape(Radius.cardLarge))
                    .border(1.dp, colors.outlineVariant, RoundedCornerShape(Radius.cardLarge))
                    .clickable { onOpenSession(session) }.padding(Space.x16),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.x12),
            ) {
                Box(Modifier.size(Size.avatar).background(extra.avatar, CircleShape), contentAlignment = Alignment.Center) {
                    Text(kid.profile.nickname.take(1).uppercase(), color = extra.onAvatar, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
                Column(Modifier.weight(1f)) {
                    Text(kid.profile.nickname, style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                    Text(sessionLine(session), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                }
                if (session.seriousCount > 0) SeriousBadge(stringResource(R.string.p8_serious_count, session.seriousCount))
                Icon(Icons.Rounded.ChevronRight, null, tint = colors.onSurfaceVariant)
            }
        }
    }
}
