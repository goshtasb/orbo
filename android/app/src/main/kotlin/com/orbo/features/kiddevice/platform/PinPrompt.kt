package com.orbo.features.kiddevice.platform

import android.app.Activity
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.FragmentActivity
import com.orbo.features.kiddevice.ui.PinUnlockActivity
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

/** Shows [PinUnlockActivity] over [activity] and suspends until the parent typed the PIN or cancelled. */
@Singleton
open class PinPrompt @Inject constructor() {
    open suspend fun confirm(activity: FragmentActivity, title: String, subtitle: String): Boolean = suspendCancellableCoroutine { cont ->
        val key = "orbo-pin-" + UUID.randomUUID()
        var launcher: androidx.activity.result.ActivityResultLauncher<Intent>? = null
        launcher = activity.activityResultRegistry.register(key, ActivityResultContracts.StartActivityForResult()) { result ->
            launcher?.unregister()
            if (cont.isActive) cont.resume(result.resultCode == Activity.RESULT_OK)
        }
        launcher.launch(PinUnlockActivity.intent(activity, title, subtitle))
        cont.invokeOnCancellation { launcher.unregister() }
    }
}
