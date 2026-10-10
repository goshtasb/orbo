package com.orbo.features.handoff.platform

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.orbo.features.kiddevice.DeviceRole
import com.orbo.features.kiddevice.KidDeviceApi
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

/**
 * Parent authority. Hand-off mode (S-06 §2): the phone's own biometric or device credential, never a bypass. Kid-device
 * mode (PRD v2 S1.4/S2.3, amendment 003): the parent PIN, because the kid's device has no parent credential.
 */
interface ParentUnlock {
    /** False on cancel, error, or when the phone has no credential set up. */
    suspend fun confirm(activity: FragmentActivity, title: String, subtitle: String): Boolean
}

@Singleton
class BiometricParentUnlock @Inject constructor() : ParentUnlock {
    override suspend fun confirm(activity: FragmentActivity, title: String, subtitle: String): Boolean {
        val can = BiometricManager.from(activity).canAuthenticate(AUTHENTICATORS)
        if (can != BiometricManager.BIOMETRIC_SUCCESS) return false
        return suspendCancellableCoroutine { cont ->
            val callback = object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) { if (cont.isActive) cont.resume(true) }
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) { if (cont.isActive) cont.resume(false) }
            }
            val prompt = BiometricPrompt(activity, ContextCompat.getMainExecutor(activity), callback)
            val info = BiometricPrompt.PromptInfo.Builder()
                .setTitle(title)
                .setSubtitle(subtitle)
                .setAllowedAuthenticators(AUTHENTICATORS)
                .build()
            prompt.authenticate(info)
            cont.invokeOnCancellation { prompt.cancelAuthentication() }
        }
    }

    private companion object {
        const val AUTHENTICATORS = BIOMETRIC_STRONG or DEVICE_CREDENTIAL
    }
}

/** Picks the credential for the device role (amendment 003): PIN on a kid's device, biometric on the parent's phone. */
@Singleton
class RoleAwareParentUnlock(private val biometric: ParentUnlock, private val kidDevice: KidDeviceApi) : ParentUnlock {
    @Inject constructor(biometric: BiometricParentUnlock, kidDevice: KidDeviceApi) : this(biometric as ParentUnlock, kidDevice)

    override suspend fun confirm(activity: FragmentActivity, title: String, subtitle: String): Boolean =
        if (kidDevice.current().role == DeviceRole.kid_device) kidDevice.confirmParentPin(activity, title, subtitle) else biometric.confirm(activity, title, subtitle)
}
