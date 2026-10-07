package com.orbo.debugcapture

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.orbo.shared.theme.OrboTheme

/** DEBUG ONLY tester settings (not a product screen): tester id, names to redact, export instructions. */
class CaptureSetupActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = CapturePrefs(this)
        setContent {
            OrboTheme {
                var tester by remember { mutableStateOf(prefs.testerId) }
                var names by remember { mutableStateOf(prefs.names.joinToString(", ")) }
                Column(Modifier.padding(24.dp)) {
                    Text("Orbo capture tool (debug builds only)")
                    OutlinedTextField(tester, { tester = it }, Modifier.fillMaxWidth(), label = { Text("Tester id (e.g. tester-03)") })
                    OutlinedTextField(names, { names = it }, Modifier.fillMaxWidth(), label = { Text("Names to redact, comma-separated") })
                    Button({ prefs.testerId = tester; prefs.names = names.split(',').map { it.trim() } }) { Text("Save") }
                    Text("Add the \"Orbo capture\" Quick Settings tile. Open a real app, pull down, tap the tile. Refused while Orbo mode is on.")
                    Text("Export: adb exec-out run-as com.orbo.app tar c files/capture > capture.tar   (then delete from the phone)")
                    Text("Saved so far: ${CaptureStore(filesDir).count()}")
                }
            }
        }
    }
}
