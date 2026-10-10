package com.orbo.shared.profile

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

interface ProfileRepository {
    val snapshot: Flow<SettingsSnapshot>
    suspend fun current(): SettingsSnapshot
    suspend fun upsert(profile: KidProfile)
    suspend fun remove(profileId: String)
    suspend fun recordConsent(record: ConsentRecord)
    /** Marks Orbo mode running (or null = ended) so a process restart can resume locked. */
    suspend fun setActiveSession(session: ActiveSession?)
    /** Amendment 003: `parent_phone`, `kid_device` (with the kid it belongs to) or null = not chosen yet. */
    suspend fun setDeviceRole(role: String?, kidDeviceProfileId: String?)
    suspend fun setParentPin(pin: ParentPin?)
}

/** Encrypted DataStore implementation (ADR-010). */
class DataStoreProfileRepository(private val store: DataStore<SettingsSnapshot>) : ProfileRepository {
    override val snapshot: Flow<SettingsSnapshot> get() = store.data

    override suspend fun current(): SettingsSnapshot = store.data.first()

    override suspend fun upsert(profile: KidProfile) {
        store.updateData { s -> s.copy(profiles = s.profiles.filterNot { it.id == profile.id } + profile) }
    }

    override suspend fun remove(profileId: String) {
        store.updateData { s -> s.copy(profiles = s.profiles.filterNot { it.id == profileId }) }
    }

    override suspend fun recordConsent(record: ConsentRecord) {
        store.updateData { it.copy(consent = record) }
    }

    override suspend fun setActiveSession(session: ActiveSession?) {
        store.updateData { it.copy(activeSession = session) }
    }

    override suspend fun setDeviceRole(role: String?, kidDeviceProfileId: String?) {
        store.updateData { it.copy(deviceRole = role, kidDeviceProfileId = kidDeviceProfileId) }
    }

    override suspend fun setParentPin(pin: ParentPin?) {
        store.updateData { it.copy(parentPin = pin) }
    }
}

/** Fills an empty store with development data. The release source set binds a no-op (see ProfileSeeder impls). */
interface ProfileSeeder {
    suspend fun seedIfEmpty(repository: ProfileRepository)
}
