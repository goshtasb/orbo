package com.orbo.features.kiddevice.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.orbo.R
import com.orbo.features.kiddevice.state.KidDeviceSetupUiState
import com.orbo.shared.theme.Space

/** Kid-device setup (K1): pick the kid, set the grown-up PIN, grant the three protections, start. Round 1 look; pending Round 2 design. */
@Composable
fun KidDeviceSetupScreen(state: KidDeviceSetupUiState, onSelect: (String) -> Unit, onPin: (String) -> Unit, onPinConfirm: (String) -> Unit, onOpen: (String) -> Unit, onStart: () -> Unit) {
    Column(Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(Space.x24), verticalArrangement = Arrangement.spacedBy(Space.x16)) {
        Text(stringResource(R.string.kd_pick_kid), style = MaterialTheme.typography.titleLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(Space.x8)) {
            state.profiles.forEach { p -> FilterChip(selected = p.id == state.selectedId, onClick = { onSelect(p.id) }, label = { Text(p.nickname) }) }
        }
        Text(stringResource(R.string.kd_pin_title), style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(state.pin, onPin, Modifier.fillMaxWidth().testTag("kd_pin"), label = { Text(stringResource(R.string.kd_pin_enter)) }, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), singleLine = true)
        OutlinedTextField(state.pinConfirm, onPinConfirm, Modifier.fillMaxWidth().testTag("kd_pin_confirm"), label = { Text(stringResource(R.string.kd_pin_confirm)) }, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), singleLine = true, isError = state.pinConfirm.isNotEmpty() && !state.pinsMatch)
        if (state.pinConfirm.isNotEmpty() && !state.pinsMatch) Text(stringResource(R.string.kd_pin_mismatch), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        Text(stringResource(R.string.kd_protections_title), style = MaterialTheme.typography.titleMedium)
        for ((key, label) in listOf("home_role" to R.string.kd_protection_home, "accessibility" to R.string.kd_protection_accessibility, "overlay" to R.string.kd_protection_overlay)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text((if (key in state.missing) "○ " else "✓ ") + stringResource(label), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                if (key in state.missing) TextButton(onClick = { onOpen(key) }, modifier = Modifier.testTag("kd_open_$key")) { Text(stringResource(R.string.kd_open)) }
            }
        }
        Spacer(Modifier.height(Space.x8))
        Button(onClick = onStart, enabled = state.canStart, modifier = Modifier.fillMaxWidth().testTag("kd_start")) { Text(stringResource(R.string.kd_start)) }
    }
}
