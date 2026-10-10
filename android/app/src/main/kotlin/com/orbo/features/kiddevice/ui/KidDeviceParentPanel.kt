package com.orbo.features.kiddevice.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.orbo.R
import com.orbo.shared.theme.Space

/** What the parent sees on the kid's device after the PIN (K1 minimum; P10-style settings are later work orders). */
@Composable
fun KidDeviceParentPanel(nickname: String, missing: Set<String>, onBackToKid: () -> Unit, onChangeHome: () -> Unit, onTurnOff: () -> Unit) {
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(Space.x24), verticalArrangement = Arrangement.spacedBy(Space.x16)) {
        Text(stringResource(R.string.kd_panel_title, nickname), style = MaterialTheme.typography.titleLarge)
        Text(
            if (missing.isEmpty()) stringResource(R.string.kd_protections_ok) else stringResource(R.string.kd_protections_missing, missing.sorted().joinToString(", ")),
            style = MaterialTheme.typography.bodyLarge, color = if (missing.isEmpty()) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error,
        )
        Button(onClick = onBackToKid, modifier = Modifier.fillMaxWidth().testTag("kd_back")) { Text(stringResource(R.string.kd_back_home, nickname)) }
        OutlinedButton(onClick = onChangeHome, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.kd_change_home)) }
        TextButton(onClick = onTurnOff, modifier = Modifier.fillMaxWidth().testTag("kd_turn_off")) { Text(stringResource(R.string.kd_turn_off)) }
    }
}
