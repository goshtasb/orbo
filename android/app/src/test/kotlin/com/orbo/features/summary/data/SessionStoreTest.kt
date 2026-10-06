package com.orbo.features.summary.data

import com.orbo.testing.MemoryDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SessionStoreTest {
    private var now = 1_000_000_000_000L
    private val store = SessionStore(MemoryDataStore(SummariesSnapshot()), now = { now })

    @Test
    fun sessionLifecycleKeepsEventsOnly() = runTest {
        val id = store.startSession("sam", "1.1.2")
        now += 5 * 60_000L
        store.recordStepIn(id, "step_in_flag", "stranger_contact", "com.roblox.client")
        store.recordStepIn(id, "nudge", "scary", "com.google.android.apps.youtube.kids")
        store.addAppTime(id, "com.roblox.client", 7 * 60_000L)
        now += 33 * 60_000L
        store.endSession(id, "parent_exit")
        val s = store.sessions().first().single()
        assertEquals(38, s.minutes)
        assertEquals(1, s.stepInCount) // nudges are not step-ins
        assertEquals(1, s.seriousCount)
        assertEquals("parent_exit", s.endReason)
        assertEquals(mapOf("com.roblox.client" to 7 * 60_000L), s.appMillis)
        // Nothing but ids, times, actions and categories is stored (Invariant 3).
        assertTrue(s.events.all { it.category in setOf("stranger_contact", "scary") })
    }

    @Test
    fun feedbackCanBeSetAndUndone() = runTest {
        val id = store.startSession("maya", "1.1.2")
        store.recordStepIn(id, "nudge", "scary", "app")
        val event = store.session(id)?.events?.single() ?: error("no event")
        store.setFeedback(event.id, "fine")
        assertEquals("fine", store.session(id)?.events?.single()?.feedback)
        store.setFeedback(event.id, null)
        assertNull(store.session(id)?.events?.single()?.feedback)
    }

    @Test
    fun sessionsOlderThanRetentionAreDroppedOnWrite() = runTest {
        store.startSession("sam", "1.1.2")
        now += 31L * 86_400_000L
        store.startSession("sam", "1.1.2")
        assertEquals(1, store.sessions().first().size)
    }

    @Test
    fun lastSessionByProfileIsTheNewest() = runTest {
        store.startSession("sam", "1.1.2"); now += 60_000L
        val newer = store.startSession("sam", "1.1.2")
        assertEquals(newer, store.lastSessionByProfile().first().getValue("sam").id)
    }
}
