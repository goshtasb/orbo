package com.orbo.features.handoff.state

import androidx.fragment.app.FragmentActivity
import com.orbo.brain.Policy
import com.orbo.shared.profile.AgeBand
import com.orbo.shared.profile.ConsentRecord
import com.orbo.shared.profile.KidProfile
import com.orbo.shared.profile.SettingsSnapshot
import com.orbo.testing.FakeGuardian
import com.orbo.testing.FakeLock
import com.orbo.testing.FakeProfiles
import com.orbo.testing.FakeSummaries
import com.orbo.testing.FakeUnlock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** H1 rules: no unlock → nothing starts; no consent → nothing starts (S-05 §5); otherwise 3-2-1 then kid mode. */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class HandoffViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val sam = KidProfile("sam", "Sam", AgeBand.little)
    private val consented = SettingsSnapshot(consent = ConsentRecord("1", 0L, "h"), profiles = listOf(sam))
    private lateinit var activity: FragmentActivity

    @Before fun setUp() { Dispatchers.setMain(dispatcher); activity = Robolectric.buildActivity(FragmentActivity::class.java).get() }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun failedUnlockRefusesAndStartsNoSession() = runTest(dispatcher) {
        val summaries = FakeSummaries()
        val vm = HandoffViewModel(FakeUnlock(false), FakeProfiles(consented), summaries, FakeGuardian(), FakeLock())
        val events = ArrayList<HandoffEvent>()
        val job = launch { vm.events.collect { events += it } }
        vm.handOff(activity, sam)
        advanceTimeBy(5_000)
        assertEquals(listOf<HandoffEvent>(HandoffEvent.Refused("unlock_failed")), events)
        assertTrue(summaries.started.isEmpty())
        job.cancel()
    }

    @Test
    fun missingConsentRefusesEvenAfterUnlock() = runTest(dispatcher) {
        val summaries = FakeSummaries()
        val vm = HandoffViewModel(FakeUnlock(true), FakeProfiles(SettingsSnapshot(profiles = listOf(sam))), summaries, FakeGuardian(), FakeLock())
        val events = ArrayList<HandoffEvent>()
        val job = launch { vm.events.collect { events += it } }
        vm.handOff(activity, sam)
        advanceTimeBy(5_000)
        assertEquals(listOf<HandoffEvent>(HandoffEvent.Refused("consent_missing")), events)
        assertTrue(summaries.started.isEmpty())
        job.cancel()
    }

    @Test
    fun missingProtectionRefusesAndNamesIt() = runTest(dispatcher) {
        val summaries = FakeSummaries()
        val vm = HandoffViewModel(FakeUnlock(true), FakeProfiles(consented), summaries, FakeGuardian(setOf("overlay", "accessibility")), FakeLock(setOf("home_role")))
        val events = ArrayList<HandoffEvent>()
        val job = launch { vm.events.collect { events += it } }
        vm.handOff(activity, sam)
        advanceTimeBy(5_000)
        assertEquals(listOf<HandoffEvent>(HandoffEvent.Refused("protection_missing:accessibility,home_role,overlay")), events)
        assertTrue(summaries.started.isEmpty())
        job.cancel()
    }

    /** Repro (S10+ 2026-10-07): with lock_to_app_exit_locked = 0 the credential was asked first; F1 step D comes before E. */
    @Test
    fun missingProtectionRefusesBeforeTheCredentialIsAsked() = runTest(dispatcher) {
        val unlock = FakeUnlock(true)
        val summaries = FakeSummaries()
        val vm = HandoffViewModel(unlock, FakeProfiles(consented), summaries, FakeGuardian(), FakeLock(setOf("unpin_credential")))
        val events = ArrayList<HandoffEvent>()
        val job = launch { vm.events.collect { events += it } }
        vm.handOff(activity, sam)
        advanceTimeBy(5_000)
        assertEquals(listOf<HandoffEvent>(HandoffEvent.Refused("protection_missing:unpin_credential")), events)
        assertEquals(0, unlock.calls, "no credential prompt for a hand-off that cannot start")
        assertTrue(summaries.started.isEmpty())
        job.cancel()
    }

    @Test
    fun successCountsDownThenStartsKidModeWithAnOpenSession() = runTest(dispatcher) {
        val summaries = FakeSummaries()
        val vm = HandoffViewModel(FakeUnlock(true), FakeProfiles(consented), summaries, FakeGuardian(), FakeLock())
        val events = ArrayList<HandoffEvent>()
        val numbers = ArrayList<Int>()
        val job = launch { vm.events.collect { events += it } }
        val watch = launch { vm.phase.collect { if (it is HandoffPhase.Countdown) numbers += it.number } }
        vm.handOff(activity, sam)
        advanceTimeBy(100); assertEquals(listOf(3), numbers)
        advanceTimeBy(900); assertEquals(listOf(3, 2), numbers)
        advanceTimeBy(2_000)
        assertEquals(listOf(3, 2, 1), numbers)
        assertEquals(listOf("sam" to Policy.current.version), summaries.started)
        assertEquals(listOf<HandoffEvent>(HandoffEvent.StartKidMode("sam", "session-1", "Sam")), events)
        job.cancel(); watch.cancel()
    }
}
