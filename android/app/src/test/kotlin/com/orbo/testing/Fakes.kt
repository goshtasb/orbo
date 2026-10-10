package com.orbo.testing

import androidx.datastore.core.DataStore
import androidx.fragment.app.FragmentActivity
import com.orbo.features.handoff.platform.ParentUnlock
import com.orbo.features.summary.SessionRecord
import com.orbo.features.summary.SummaryApi
import com.orbo.shared.profile.ConsentRecord
import com.orbo.shared.profile.KidProfile
import com.orbo.shared.profile.ProfileRepository
import com.orbo.shared.profile.SettingsSnapshot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** In-memory DataStore for store tests (no disk, no Keystore). */
class MemoryDataStore<T>(initial: T) : DataStore<T> {
    private val state = MutableStateFlow(initial)
    override val data: Flow<T> get() = state
    override suspend fun updateData(transform: suspend (t: T) -> T): T = transform(state.value).also { state.value = it }
}

class FakeProfiles(initial: SettingsSnapshot = SettingsSnapshot()) : ProfileRepository {
    private val store = MemoryDataStore(initial)
    override val snapshot: Flow<SettingsSnapshot> get() = store.data
    override suspend fun current(): SettingsSnapshot = store.data.first()
    override suspend fun upsert(profile: KidProfile) { store.updateData { s -> s.copy(profiles = s.profiles.filterNot { it.id == profile.id } + profile) } }
    override suspend fun remove(profileId: String) { store.updateData { s -> s.copy(profiles = s.profiles.filterNot { it.id == profileId }) } }
    override suspend fun recordConsent(record: ConsentRecord) { store.updateData { it.copy(consent = record) } }
    override suspend fun setActiveSession(session: com.orbo.shared.profile.ActiveSession?) { store.updateData { it.copy(activeSession = session) } }
    override suspend fun setDeviceRole(role: String?, kidDeviceProfileId: String?) { store.updateData { it.copy(deviceRole = role, kidDeviceProfileId = kidDeviceProfileId) } }
    override suspend fun setParentPin(pin: com.orbo.shared.profile.ParentPin?) { store.updateData { it.copy(parentPin = pin) } }
}

class FakeUnlock(private val result: Boolean) : ParentUnlock {
    var calls = 0
    override suspend fun confirm(activity: FragmentActivity, title: String, subtitle: String): Boolean { calls++; return result }
}

class FakeSummaries : SummaryApi {
    val started = ArrayList<Pair<String, String>>()
    private val sessions = MutableStateFlow<List<SessionRecord>>(emptyList())
    override fun sessions(): Flow<List<SessionRecord>> = sessions
    override fun lastSessionByProfile(): Flow<Map<String, SessionRecord>> = sessions.map { l -> l.groupBy { it.profileId }.mapValues { it.value.first() } }
    override suspend fun startSession(profileId: String, policyVersion: String): String {
        started += profileId to policyVersion
        return "session-${started.size}"
    }
    data class RecordedStepIn(val sessionId: String, val action: String, val category: String?, val appId: String)
    val stepIns = ArrayList<RecordedStepIn>()
    val appTime = ArrayList<Pair<String, Long>>()
    override suspend fun recordStepIn(sessionId: String, action: String, category: String?, appId: String) { stepIns += RecordedStepIn(sessionId, action, category, appId) }
    override suspend fun addAppTime(sessionId: String, appId: String, millis: Long) { appTime += appId to millis }
    override suspend fun endSession(sessionId: String, reason: String) = Unit
    val flags = ArrayList<String>()
    override suspend fun recordSensitiveFlag(sessionId: String) { flags += sessionId }
}

class FakeGuardian(private val missing: Set<String> = emptySet()) : com.orbo.features.guardian.GuardianApi {
    var started = 0
    override suspend fun start(profileId: String, sessionId: String, onProtectionLost: () -> Unit) { started++ }
    override fun stop() = Unit
    override fun missingProtections(context: android.content.Context): Set<String> = missing
}

class FakeLock(private val missing: Set<String> = emptySet()) : com.orbo.features.lock.LockApi {
    override fun kidModeIntent(context: android.content.Context, profileId: String, sessionId: String, nickname: String) = android.content.Intent()
    override fun missingProtections(): Set<String> = missing
    val returned = ArrayList<String?>()
    override fun returnToKidTask(context: android.content.Context, openPackage: String?) { returned += openPackage }
    var homeRole = true
    override fun isHomeRoleHeld(): Boolean = homeRole
    override fun requestHomeRoleIntent() = android.content.Intent("role")
}
