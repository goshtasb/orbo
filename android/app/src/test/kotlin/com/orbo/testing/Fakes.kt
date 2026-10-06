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
    override suspend fun recordStepIn(sessionId: String, action: String, category: String?, appId: String) = Unit
    override suspend fun addAppTime(sessionId: String, appId: String, millis: Long) = Unit
    override suspend fun endSession(sessionId: String, reason: String) = Unit
    val flags = ArrayList<String>()
    override suspend fun recordSensitiveFlag(sessionId: String) { flags += sessionId }
}
