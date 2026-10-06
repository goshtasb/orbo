package com.orbo.features.summary.data

import androidx.datastore.core.DataStore
import com.orbo.features.summary.SensitiveFlag
import com.orbo.features.summary.SessionRecord
import com.orbo.features.summary.StepInEvent
import com.orbo.features.summary.SummaryApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import java.util.UUID

/** The `summaries` store snapshot (data-model.md, ADR-010). */
@Serializable
data class SummariesSnapshot(val schemaVersion: Int = 1, val sessions: List<SessionRecord> = emptyList())

const val DEFAULT_RETENTION_DAYS = 30

/**
 * Events-only session store. Writes are whole-snapshot updates on an encrypted DataStore file.
 * Retention: sessions older than [retentionDays] are dropped on every write (S-05 §3, 30 days default).
 */
class SessionStore(
    private val store: DataStore<SummariesSnapshot>,
    private val now: () -> Long = System::currentTimeMillis,
    private val retentionDays: Int = DEFAULT_RETENTION_DAYS,
) : SummaryApi {
    override fun sessions(): Flow<List<SessionRecord>> = store.data.map { s -> s.sessions.sortedByDescending { it.startedAtEpochMs } }

    override fun lastSessionByProfile(): Flow<Map<String, SessionRecord>> =
        sessions().map { list -> list.groupBy { it.profileId }.mapValues { (_, v) -> v.first() } }

    override suspend fun startSession(profileId: String, policyVersion: String): String {
        val record = SessionRecord(UUID.randomUUID().toString(), profileId, now(), policyVersion = policyVersion)
        update { it + record }
        return record.id
    }

    override suspend fun recordStepIn(sessionId: String, action: String, category: String?, appId: String) {
        val event = StepInEvent(UUID.randomUUID().toString(), now(), action, category, appId)
        edit(sessionId) { it.copy(events = it.events + event) }
    }

    override suspend fun addAppTime(sessionId: String, appId: String, millis: Long) {
        edit(sessionId) { it.copy(appMillis = it.appMillis + (appId to (it.appMillis[appId] ?: 0L) + millis)) }
    }

    override suspend fun endSession(sessionId: String, reason: String) {
        edit(sessionId) { if (it.endedAtEpochMs == null) it.copy(endedAtEpochMs = now(), endReason = reason) else it }
    }

    override suspend fun recordSensitiveFlag(sessionId: String) {
        edit(sessionId) { it.copy(flags = it.flags + SensitiveFlag(now())) }
    }

    /** P9 feedback on one event; null clears it (Undo). */
    suspend fun setFeedback(eventId: String, feedback: String?) {
        update { list -> list.map { s -> s.copy(events = s.events.map { e -> if (e.id == eventId) e.copy(feedback = feedback) else e }) } }
    }

    suspend fun session(sessionId: String): SessionRecord? = store.data.first().sessions.firstOrNull { it.id == sessionId }

    suspend fun deleteAll() = store.updateData { SummariesSnapshot() }

    private suspend fun edit(sessionId: String, fn: (SessionRecord) -> SessionRecord) =
        update { list -> list.map { if (it.id == sessionId) fn(it) else it } }

    private suspend fun update(fn: (List<SessionRecord>) -> List<SessionRecord>) {
        val cutoff = now() - retentionDays * 86_400_000L
        store.updateData { s -> s.copy(sessions = fn(s.sessions).filter { it.startedAtEpochMs >= cutoff }) }
    }
}
