package com.orbo.features.summary.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.orbo.R
import com.orbo.features.summary.StepInEvent
import com.orbo.features.summary.state.AppUsage
import com.orbo.shared.theme.OrboThemeExt
import com.orbo.shared.theme.Radius
import com.orbo.shared.theme.Size
import com.orbo.shared.theme.Space

@Composable
internal fun SummaryCard(content: @Composable ColumnScope.() -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth().background(colors.surfaceContainerLowest, RoundedCornerShape(Radius.card))
            .border(1.dp, colors.outlineVariant, RoundedCornerShape(Radius.card)).padding(Space.x16),
        content = content,
    )
}

@Composable
internal fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier.background(colors.surfaceContainerLowest, RoundedCornerShape(Radius.card))
            .border(1.dp, colors.outlineVariant, RoundedCornerShape(Radius.card)).padding(Space.x16),
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.headlineSmall, color = colors.onSurface)
    }
}

/** Rows ≥ 56 dp: 32 dp icon from the installed app, name, minutes, 6 dp bar scaled to the top app. */
@Composable
internal fun AppsUsedCard(apps: List<AppUsage>) {
    val colors = MaterialTheme.colorScheme
    SummaryCard {
        apps.forEachIndexed { i, usage ->
            if (i > 0) Spacer(Modifier.height(Space.x14))
            Row(Modifier.defaultMinSize(minHeight = 56.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(32.dp).clip(RoundedCornerShape(Radius.appIconSmall)).background(colors.surfaceContainer)) {
                    usage.app?.icon?.let { androidx.compose.foundation.Image(BitmapPainter(it.toBitmap(64, 64).asImageBitmap()), null) }
                }
                Spacer(Modifier.width(Space.x12))
                Column(Modifier.weight(1f)) {
                    Row {
                        Text(usage.app?.label ?: usage.packageName, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, color = colors.onSurface)
                        Text(stringResource(R.string.minutes_short, usage.minutes), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(Space.x6))
                    Box(Modifier.fillMaxWidth().height(6.dp).background(colors.surfaceContainer, RoundedCornerShape(Radius.barTrack))) {
                        Box(Modifier.fillMaxWidth(usage.fraction.coerceIn(0.02f, 1f)).height(6.dp).background(colors.onSurfaceVariant, RoundedCornerShape(Radius.barTrack)))
                    }
                }
            }
        }
    }
}

@Composable
internal fun SeriousChip() {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier.background(colors.tertiaryContainer, RoundedCornerShape(Radius.badge)).padding(horizontal = Space.x10, vertical = Space.x6),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.x4),
    ) {
        Icon(Icons.Rounded.Flag, null, Modifier.size(16.dp), tint = colors.onTertiaryContainer)
        Text(stringResource(R.string.p9_serious), color = colors.onTertiaryContainer, style = MaterialTheme.typography.labelSmall)
    }
}

/** [That was fine] [Too strict] → "Marked as …" with Undo. Soft step-ins only (hard lines show the badge instead). */
@Composable
internal fun FeedbackRow(event: StepInEvent, onFeedback: (String, String?) -> Unit) {
    val colors = MaterialTheme.colorScheme
    when (event.feedback) {
        null -> Row(horizontalArrangement = Arrangement.spacedBy(Space.x10)) {
            OutlinedButton({ onFeedback(event.id, "fine") }, Modifier.weight(1f).height(Size.touchMin)) { Text(stringResource(R.string.p9_fine), color = colors.onSurface) }
            OutlinedButton({ onFeedback(event.id, "too_strict") }, Modifier.weight(1f).height(Size.touchMin)) { Text(stringResource(R.string.p9_too_strict), color = colors.onSurface) }
        }
        else -> Row(
            Modifier.fillMaxWidth().background(colors.surfaceContainer, RoundedCornerShape(Radius.badge * 2)).padding(start = Space.x14, end = Space.x4),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.Check, null, Modifier.size(18.dp), tint = OrboThemeExt.colors.success)
            Spacer(Modifier.width(Space.x10))
            Text(stringResource(if (event.feedback == "fine") R.string.p9_marked_fine else R.string.p9_marked_strict), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = colors.onSurface)
            TextButton({ onFeedback(event.id, null) }, Modifier.height(Size.touchMin)) { Text(stringResource(R.string.p9_undo), color = colors.onSurface) }
        }
    }
}
