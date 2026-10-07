package com.orbo.features.lock.state

import javax.inject.Inject
import javax.inject.Singleton

/** The one active Orbo mode session (profile, session, nickname) so the home-role activity can route Home presses. */
@Singleton
class KidModeState @Inject constructor() {
    data class Active(val profileId: String, val sessionId: String, val nickname: String)

    @Volatile var active: Active? = null
        private set

    fun start(profileId: String, sessionId: String, nickname: String) { active = Active(profileId, sessionId, nickname) }
    fun end() { active = null }
}
