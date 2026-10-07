package com.orbo.features.lock.state

import com.orbo.shared.profile.ActiveSession
import com.orbo.shared.profile.SettingsSnapshot
import com.orbo.testing.FakeProfiles
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** The active session routes Home presses and survives a process restart (reboot / crash resume, finding h). */
@OptIn(ExperimentalCoroutinesApi::class)
class KidModeStateTest {
    @Test
    fun startPersistsAndEndClears() = runTest {
        val profiles = FakeProfiles()
        val state = KidModeState(profiles, TestScope(testScheduler))
        assertNull(state.active)
        state.start("sam", "s1", "Sam")
        assertEquals(KidModeState.Active("sam", "s1", "Sam"), state.active)
        advanceUntilIdle()
        val stored = profiles.current().activeSession!!
        assertEquals(listOf("sam", "s1", "Sam"), listOf(stored.profileId, stored.sessionId, stored.nickname))
        state.end()
        advanceUntilIdle()
        assertNull(state.active)
        assertNull(profiles.current().activeSession)
    }

    @Test
    fun resumeAfterProcessRestartReadsTheStoredSession() = runTest {
        val profiles = FakeProfiles(SettingsSnapshot(activeSession = ActiveSession("sam", "s1", "Sam", 0L)))
        val fresh = KidModeState(profiles, TestScope(testScheduler)) // new process: memory empty
        assertNull(fresh.active)
        assertEquals(KidModeState.Active("sam", "s1", "Sam"), fresh.resume())
        assertEquals(KidModeState.Active("sam", "s1", "Sam"), fresh.active, "cached after resume")
    }

    @Test
    fun resumeWithoutAStoredSessionIsNull() = runTest {
        assertNull(KidModeState(FakeProfiles(), TestScope(testScheduler)).resume())
    }
}
