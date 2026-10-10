package com.orbo.features.kiddevice

import android.content.Context
import android.content.Intent
import androidx.fragment.app.FragmentActivity
import kotlinx.coroutines.flow.Flow

/**
 * Public API of the `kiddevice` feature (S-01 §2.3): the ONLY file other features may import.
 * Owns (amendment 003, PRD v2 E1/E2): the device role, the kid this device belongs to, the parent PIN, the continuous
 * "day" session of a kid device, and the always-on kid-device mode entry (K1). Lock mechanics stay in `lock`, the
 * block screen is the guardian's step-in, the floating Orbo is `overlay`.
 */
interface KidDeviceApi {
    val state: Flow<KidDeviceState>
    suspend fun current(): KidDeviceState

    /** S1.4 + role: this device becomes [profileId]'s own device, guarded by [pin] (4–6 digits). */
    suspend fun enroll(profileId: String, pin: String)
    suspend fun setParentPhoneRole()
    /** Parent turned kid-device mode off (after the PIN): role cleared, day session ended. */
    suspend fun disable()
    suspend fun verifyPin(pin: String): Boolean

    /** Shows the PIN pad on [activity]; false on cancel or mismatch. The parent authority on a kid device (PRD v2 S2.3). */
    suspend fun confirmParentPin(activity: FragmentActivity, title: String, subtitle: String): Boolean

    /** Kid-device home (K1 for the enrolled kid, today's day session), or null when this device is not a kid device. */
    suspend fun homeIntent(context: Context): Intent?

    /** Protections kid-device mode cannot run without: `home_role`, `accessibility`, `overlay`. Empty = ready. */
    fun missingProtections(context: Context): Set<String>

    /** True for [PARENT_WINDOW_MS] after a successful PIN: the parent screens open without asking again (in memory only). */
    fun isParentWindowOpen(): Boolean
}

const val PARENT_WINDOW_MS = 2 * 60_000L

enum class DeviceRole { parent_phone, kid_device }

data class KidDeviceState(val role: DeviceRole? = null, val profileId: String? = null, val pinSet: Boolean = false) {
    val isKidDevice: Boolean get() = role == DeviceRole.kid_device && profileId != null
}

/** Extra on the kid-mode intent: this instance runs the always-on kid-device mode (no pinning, PIN exit). */
const val EXTRA_KID_DEVICE = "kidDevice"
