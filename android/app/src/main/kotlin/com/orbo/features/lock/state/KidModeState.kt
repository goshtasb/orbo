package com.orbo.features.lock.state

import com.orbo.shared.profile.ActiveSession
import com.orbo.shared.profile.ProfileRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The one active Orbo mode session (profile, session, nickname) so the home-role activity can route Home presses.
 * Persisted in the encrypted settings store: after a reboot or a crash the process starts empty, [resume] reads the
 * stored session and Orbo comes back locked instead of opening the parent app (lock-escape rows 10–11, finding h).
 */
@Singleton
class KidModeState(private val profiles: ProfileRepository, private val scope: CoroutineScope) {
    @Inject constructor(profiles: ProfileRepository) : this(profiles, CoroutineScope(SupervisorJob() + Dispatchers.IO))

    data class Active(val profileId: String, val sessionId: String, val nickname: String)

    @Volatile var active: Active? = null
        private set

    fun start(profileId: String, sessionId: String, nickname: String) {
        active = Active(profileId, sessionId, nickname)
        scope.launch { profiles.setActiveSession(ActiveSession(profileId, sessionId, nickname, System.currentTimeMillis())) }
    }

    fun end() {
        active = null
        scope.launch { profiles.setActiveSession(null) }
    }

    /** In-memory session, or the stored one after a process restart (null when no session runs). */
    suspend fun resume(): Active? = active ?: profiles.current().activeSession?.let { Active(it.profileId, it.sessionId, it.nickname) }?.also { active = it }
}
