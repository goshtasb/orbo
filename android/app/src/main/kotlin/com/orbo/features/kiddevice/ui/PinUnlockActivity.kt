package com.orbo.features.kiddevice.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.orbo.R
import com.orbo.features.kiddevice.KidDeviceApi
import com.orbo.shared.theme.OrboTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

/** The PIN gate (PRD v2 S2.3): RESULT_OK only after the stored hash matched. Nothing about the attempt is stored in K1 (lockout is K3). */
@AndroidEntryPoint
class PinUnlockActivity : FragmentActivity() {
    @Inject lateinit var kidDevice: KidDeviceApi

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val title = intent.getStringExtra(EXTRA_TITLE) ?: getString(R.string.kd_pin_prompt_title)
        val subtitle = intent.getStringExtra(EXTRA_SUBTITLE) ?: getString(R.string.kd_pin_enter)
        setContent {
            OrboTheme {
                var pin by mutableStateOf("")
                var error by mutableStateOf<String?>(null)
                PinPad(
                    title, subtitle, pin, error,
                    onDigit = { if (pin.length < 6) { pin += it; error = null } },
                    onBackspace = { pin = pin.dropLast(1) },
                    onOk = {
                        lifecycleScope.launch {
                            if (kidDevice.verifyPin(pin)) { setResult(RESULT_OK); finish() } else { error = getString(R.string.kd_pin_wrong); pin = "" }
                        }
                    },
                    onCancel = { setResult(RESULT_CANCELED); finish() },
                )
            }
        }
    }

    companion object {
        private const val EXTRA_TITLE = "title"
        private const val EXTRA_SUBTITLE = "subtitle"
        fun intent(context: Context, title: String, subtitle: String): Intent =
            Intent(context, PinUnlockActivity::class.java).putExtra(EXTRA_TITLE, title).putExtra(EXTRA_SUBTITLE, subtitle)
    }
}
