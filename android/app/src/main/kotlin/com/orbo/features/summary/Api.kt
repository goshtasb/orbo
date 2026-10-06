package com.orbo.features.summary

import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable

/**
 * Public API of the `summary` feature (S-01 §2.3): the events-only session store and P9.
 * Records hold what docs/architecture/data-model.md lists and nothing else: never screen text, questions,
 * answers or URLs (Invariant 3).
 */
interface SummaryApi {
    /** All stored sessions, newest first. */
    fun sessions(): Flow<List<SessionRecord>>

    /** The most recent session per profile id. */
    fun lastSessionByProfile(): Flow<Map<String, SessionRecord>>

    /** Opens a session for [profileId]; returns its id. Called by `handoff` when Orbo mode starts. */
    suspend fun startSession(profileId: String, policyVersion: String): String

    /** Records a non-allow decision outcome (action, category, app id) for an open session. */
    suspend fun recordStepIn(sessionId: String, action: String, category: String?, appId: String)

    suspend fun addAppTime(sessionId: String, appId: String, millis: Long)

    suspend fun endSession(sessionId: String, reason: String)

    /** A sensitive question was asked (scripted answer given). Only the time is kept, never the question. */
    suspend fun recordSensitiveFlag(sessionId: String)
}

@Serializable
data class StepInEvent(
    val id: String,
    val atEpochMs: Long,
    val action: String, // nudge | step_in | step_in_flag
    val category: String?, // taxonomy id, null for guardian_error / app_not_allowed
    val appId: String,
    val feedback: String? = null, // fine | too_strict (P9 buttons, soft step-ins only)
) {
    val isSerious: Boolean get() = action == "step_in_flag"
}

@Serializable
data class SensitiveFlag(val atEpochMs: Long, val kind: String = "sensitive_question")

@Serializable
data class SessionRecord(
    val id: String,
    val profileId: String,
    val startedAtEpochMs: Long,
    val endedAtEpochMs: Long? = null,
    val appMillis: Map<String, Long> = emptyMap(),
    val policyVersion: String,
    val endReason: String? = null, // parent_exit | fail_closed | time_limit
    val events: List<StepInEvent> = emptyList(),
    val flags: List<SensitiveFlag> = emptyList(),
) {
    val minutes: Int get() = (((endedAtEpochMs ?: startedAtEpochMs) - startedAtEpochMs) / 60_000L).toInt()
    val stepInCount: Int get() = events.count { it.action != "nudge" }
    val seriousCount: Int get() = events.count { it.isSerious }
}
