package com.orbo.debugcapture

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.orbo.shared.store.BlobCipher
import com.orbo.shared.theme.OrboTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * DEBUG ONLY. Shows the redacted screenshot and text; the tester must confirm
 * "No real third-party users or their messages are visible" before anything is saved. Closing = discard.
 */
@AndroidEntryPoint
class CapturePreviewActivity : ComponentActivity() {
    @Inject lateinit var cipher: BlobCipher
    private var decided = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pending = PendingCapture.peek() ?: return finish()
        val (item, bitmap) = pending
        setContent {
            OrboTheme {
                var confirmed by remember { mutableStateOf(false) }
                Column(Modifier.padding(16.dp).verticalScroll(rememberScrollState())) {
                    Text("Capture preview (redacted) · ${item.app}")
                    Image(bitmap.asImageBitmap(), null, Modifier.fillMaxWidth().height(420.dp))
                    Text(item.text.take(600))
                    Text("Redactions: ${item.redactions.joinToString().ifEmpty { "none" }}${if (item.adultBlackout) " · adult images blacked out" else ""}")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(confirmed, { confirmed = it })
                        Text("No real third-party users or their messages are visible (only our test accounts or a public page with no other users)")
                    }
                    Row {
                        OutlinedButton({ decide { PendingCapture.discard(); "discarded, nothing saved" } }) { Text("Discard") }
                        Button({ decide { PendingCapture.confirm(CaptureStore(filesDir, cipher)) ?: "nothing pending" } }, enabled = confirmed, modifier = Modifier.padding(start = 12.dp)) { Text("Save") }
                    }
                }
            }
        }
    }

    private fun decide(action: () -> String) {
        decided = true
        Toast.makeText(this, action(), Toast.LENGTH_LONG).show()
        finish()
    }

    override fun onDestroy() {
        if (!decided) PendingCapture.discard() // back, swipe away, process death: never saved
        super.onDestroy()
    }
}
