package com.orbo.features.kiddevice.state

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.fragment.app.FragmentActivity
import com.orbo.brain.Policy
import com.orbo.features.guardian.GuardianApi
import com.orbo.features.kiddevice.DeviceRole
import com.orbo.features.kiddevice.EXTRA_KID_DEVICE
import com.orbo.features.kiddevice.KidDeviceApi
import com.orbo.features.kiddevice.KidDeviceState
import com.orbo.features.kiddevice.PARENT_WINDOW_MS
import com.orbo.features.kiddevice.platform.PinPrompt
import com.orbo.features.lock.LockApi
import com.orbo.features.summary.SummaryApi
import com.orbo.shared.profile.ActiveSession
import com.orbo.shared.profile.ProfileRepository
import com.orbo.shared.profile.SettingsSnapshot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Kid-device role, parent PIN and the day model (amendment 003 §2): a kid device has one continuous session per
 * calendar day; the summary store keeps recording step-ins and app time into it, so P9 and the parent app read the
 * same records as hand-off sessions. Nothing here reads screen content (Invariant 3).
 */
@Singleton
class KidDeviceController(
    private val profiles: ProfileRepository,
    private val summaries: SummaryApi,
    private val lock: LockApi,
    private val guardian: GuardianApi,
    private val pins: ParentPinHasher,
    private val prompt: PinPrompt,
    private val today: () -> LocalDate,
) : KidDeviceApi {
    @Inject constructor(profiles: ProfileRepository, summaries: SummaryApi, lock: LockApi, guardian: GuardianApi, pins: ParentPinHasher, prompt: PinPrompt) :
        this(profiles, summaries, lock, guardian, pins, prompt, { LocalDate.now() })

    override val state: Flow<KidDeviceState> get() = profiles.snapshot.map { it.toState() }
    override suspend fun current(): KidDeviceState = profiles.current().toState()

    override suspend fun enroll(profileId: String, pin: String) {
        require(profiles.current().profiles.any { it.id == profileId }) { "unknown profile" }
        profiles.setParentPin(pins.hash(pin))
        profiles.setDeviceRole(DeviceRole.kid_device.name, profileId)
    }

    override suspend fun setParentPhoneRole() = profiles.setDeviceRole(DeviceRole.parent_phone.name, null)

    override suspend fun disable() {
        profiles.current().activeSession?.let { summaries.endSession(it.sessionId, "parent_exit") }
        profiles.setActiveSession(null)
        profiles.setDeviceRole(null, null)
    }

    override suspend fun verifyPin(pin: String): Boolean = profiles.current().parentPin?.let { pins.verify(pin, it) } ?: false

    @Volatile private var parentOkUntil = 0L

    override suspend fun confirmParentPin(activity: FragmentActivity, title: String, subtitle: String): Boolean {
        val ok = profiles.current().parentPin != null && prompt.confirm(activity, title, subtitle)
        if (ok) parentOkUntil = System.currentTimeMillis() + PARENT_WINDOW_MS
        return ok
    }

    override fun isParentWindowOpen(): Boolean = System.currentTimeMillis() < parentOkUntil

    override suspend fun homeIntent(context: Context): Intent? {
        val snap = profiles.current()
        val s = snap.toState()
        if (!s.isKidDevice) return null
        val profile = snap.profiles.firstOrNull { it.id == s.profileId } ?: return null
        val session = daySession(snap, profile.id)
        return lock.kidModeIntent(context, profile.id, session.sessionId, profile.nickname).putExtra(EXTRA_KID_DEVICE, true)
    }

    /** Today's session for the kid device: reuse the stored one if it started today, else close it and open a new day. */
    private suspend fun daySession(snap: SettingsSnapshot, profileId: String): ActiveSession {
        val stored = snap.activeSession
        if (stored != null && stored.profileId == profileId && dateOf(stored.startedAtEpochMs) == today()) return stored
        stored?.let { summaries.endSession(it.sessionId, "day_end") }
        val nickname = snap.profiles.first { it.id == profileId }.nickname
        val id = summaries.startSession(profileId, Policy.current.version)
        return ActiveSession(profileId, id, nickname, System.currentTimeMillis()).also { profiles.setActiveSession(it) }
    }

    private fun dateOf(epochMs: Long): LocalDate = Instant.ofEpochMilli(epochMs).atZone(ZoneId.systemDefault()).toLocalDate()

    override fun missingProtections(context: Context): Set<String> = buildSet {
        if (!lock.isHomeRoleHeld()) add("home_role")
        addAll(guardian.missingProtections(context))
        if (!Settings.canDrawOverlays(context)) add("overlay")
    }

    private fun SettingsSnapshot.toState() = KidDeviceState(
        role = deviceRole?.let { r -> DeviceRole.entries.firstOrNull { it.name == r } },
        profileId = kidDeviceProfileId,
        pinSet = parentPin != null,
    )
}
