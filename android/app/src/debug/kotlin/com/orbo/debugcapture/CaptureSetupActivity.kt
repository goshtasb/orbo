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
import com.orbo.shared.store.BlobCipher
import com.orbo.shared.theme.OrboTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/** DEBUG ONLY tester settings (not a product screen): tester id, names to redact, encrypted store export. */
@AndroidEntryPoint
class CaptureSetupActivity : ComponentActivity() {
    @Inject lateinit var cipher: BlobCipher

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = CapturePrefs(this)
        val store = CaptureStore(filesDir, cipher)
        setContent {
            OrboTheme {
                var tester by remember { mutableStateOf(prefs.testerId) }
                var names by remember { mutableStateOf(prefs.names.joinToString(", ")) }
                Column(Modifier.padding(24.dp)) {
                    Text("Orbo capture tool (debug builds only)")
                    OutlinedTextField(tester, { tester = it }, Modifier.fillMaxWidth(), label = { Text("Tester id (e.g. tester-03)") })
                    OutlinedTextField(names, { names = it }, Modifier.fillMaxWidth(), label = { Text("Names to redact, comma-separated") })
                    Button({ prefs.testerId = tester; prefs.names = names.split(',').map { it.trim() } }) { Text("Save") }
                    Text("Add the \"Orbo capture\" Quick Settings tile. Open a real app (your own test account or a public page with no other users), pull down, tap the tile, confirm the preview. Refused while Orbo mode is on.")
                    var status by remember { mutableStateOf("Saved (encrypted): ${store.count()}") }
                    Text(status)
                    Button({ val out = store.export(tester); status = if (out == null) "Export needs your tester id" else "Exported to ${out.path} (manifest.json inside). Pull: adb exec-out run-as com.orbo.app tar c files/export > export.tar, then tap Delete all." }) { Text("Export my captures") }
                    Button({ store.deleteAll(); status = "Deleted all captures and exports" }) { Text("Delete all on this phone") }
                }
            }
        }
    }
}
