package com.orbo.features.kiddevice.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.orbo.R
import com.orbo.shared.orbo.Orbo
import com.orbo.shared.orbo.OrboState
import com.orbo.shared.theme.Size
import com.orbo.shared.theme.Space

/** First screen when no role is chosen (amendment 003 §3: one APK, two roles). Pending Round 2 visual design. */
@Composable
fun RoleChoiceScreen(onKidDevice: () -> Unit, onParentPhone: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(Space.x24), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Orbo(OrboState.Waving, Size.orboStepIn)
        Spacer(Modifier.height(Space.x24))
        Text(stringResource(R.string.role_title), style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(Space.x24))
        Button(onClick = onKidDevice, modifier = Modifier.fillMaxWidth().testTag("role_kid")) { Text(stringResource(R.string.role_kid)) }
        Spacer(Modifier.height(Space.x12))
        OutlinedButton(onClick = onParentPhone, modifier = Modifier.fillMaxWidth().testTag("role_parent")) { Text(stringResource(R.string.role_parent)) }
    }
}
