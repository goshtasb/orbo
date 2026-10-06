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
    fun sessionsOlderThanThirtyDaysAreDroppedOnWriteAndYoungerOnesKept() = runTest {
        val day = 86_400_000L
        val old = store.startSession("sam", "1.1.2") // t0
        now += 29 * day
        val recent = store.startSession("sam", "1.1.2") // t0 + 29 d: still inside the window
        now += 2 * day // t0 + 31 d
        store.startSession("maya", "1.1.2") // any write purges
        val ids = store.sessions().first().map { it.id }
        assertTrue(old !in ids, "31-day-old session must be purged (S-05 §3, ADR-010 condition 1)")
        assertTrue(recent in ids, "2-day-old session must be kept")
        assertEquals(2, ids.size)
    }

    @Test
    fun lastSessionByProfileIsTheNewest() = runTest {
        store.startSession("sam", "1.1.2"); now += 60_000L
        val newer = store.startSession("sam", "1.1.2")
        assertEquals(newer, store.lastSessionByProfile().first().getValue("sam").id)
    }
}
