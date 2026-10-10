package com.orbo.features.kiddevice.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.orbo.R
import com.orbo.shared.orbo.Orbo
import com.orbo.shared.orbo.OrboState
import com.orbo.shared.theme.Size
import com.orbo.shared.theme.Space

/**
 * Grown-up PIN pad (PRD v2 S1.4 / S2.3), Round 1 visual language; pending Round 2 visual design (design/README.md).
 * Shows only dots for the digits typed; the caller verifies.
 */
@Composable
fun PinPad(title: String, subtitle: String, pin: String, error: String?, onDigit: (Char) -> Unit, onBackspace: () -> Unit, onOk: () -> Unit, onCancel: () -> Unit) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(Space.x24), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Orbo(OrboState.Idle, Size.orboAppBar * 2)
        Spacer(Modifier.height(Space.x16))
        Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(Space.x24))
        Row(horizontalArrangement = Arrangement.spacedBy(Space.x12), modifier = Modifier.testTag("pin_dots")) {
            repeat(6) { i -> Box(Modifier.size(14.dp).background(if (i < pin.length) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant, CircleShape)) }
        }
        Text(error ?: " ", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = Space.x8))
        Spacer(Modifier.height(Space.x16))
        for (row in listOf("123", "456", "789")) {
            Row(horizontalArrangement = Arrangement.spacedBy(Space.x12)) { row.forEach { d -> Key(d.toString()) { onDigit(d) } } }
            Spacer(Modifier.height(Space.x12))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Space.x12)) {
            Key("⌫", onBackspace)
            Key("0") { onDigit('0') }
            Button(onClick = onOk, enabled = pin.length in 4..6, modifier = Modifier.size(72.dp).testTag("pin_ok")) { Text(stringResource(R.string.kd_pin_ok)) }
        }
        Spacer(Modifier.height(Space.x16))
        TextButton(onClick = onCancel) { Text(stringResource(R.string.kd_pin_cancel)) }
    }
}

@Composable
private fun Key(label: String, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = Modifier.size(72.dp).testTag("pin_key_$label")) { Text(label, style = MaterialTheme.typography.titleLarge) }
}
