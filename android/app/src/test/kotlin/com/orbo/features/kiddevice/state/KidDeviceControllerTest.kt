package com.orbo.features.kiddevice.state

import android.content.Context
import androidx.fragment.app.FragmentActivity
import androidx.test.core.app.ApplicationProvider
import com.orbo.features.kiddevice.DeviceRole
import com.orbo.features.kiddevice.EXTRA_KID_DEVICE
import com.orbo.features.kiddevice.platform.PinPrompt
import com.orbo.shared.profile.AgeBand
import com.orbo.shared.profile.KidProfile
import com.orbo.shared.profile.SettingsSnapshot
import com.orbo.testing.FakeGuardian
import com.orbo.testing.FakeLock
import com.orbo.testing.FakeProfiles
import com.orbo.testing.FakeSummaries
import kotlinx.coroutines.test.runTest
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Kid-device role, PIN and the one-session-per-day model (amendment 003 §2). */
@RunWith(RobolectricTestRunner::class)
class KidDeviceControllerTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val sam = KidProfile("sam", "Sam", AgeBand.little, setOf("a"))
    private var today = LocalDate.of(2026, 10, 10)
    private val prompt = object : PinPrompt() { var answer = true; override suspend fun confirm(activity: FragmentActivity, title: String, subtitle: String) = answer }

    private fun controller(profiles: FakeProfiles, summaries: FakeSummaries = FakeSummaries()) =
        KidDeviceController(profiles, summaries, FakeLock(), FakeGuardian(), ParentPinHasher(), prompt) { today }

    @Test
    fun notAKidDeviceUntilEnrolled() = runTest {
        val c = controller(FakeProfiles(SettingsSnapshot(profiles = listOf(sam))))
        assertNull(c.current().role)
        assertNull(c.homeIntent(context))
        assertFalse(c.verifyPin("1234"))
    }

    @Test
    fun enrollSetsRoleAndPinAndOpensTodaysSessionOnce() = runTest {
        val profiles = FakeProfiles(SettingsSnapshot(profiles = listOf(sam)))
        val summaries = FakeSummaries()
        val c = controller(profiles, summaries)
        c.enroll("sam", "4821")
        assertEquals(DeviceRole.kid_device, c.current().role)
        assertTrue(c.current().isKidDevice)
        assertTrue(c.verifyPin("4821")); assertFalse(c.verifyPin("0000"))
        val first = c.homeIntent(context)!!
        assertTrue(first.getBooleanExtra(EXTRA_KID_DEVICE, false))
        assertEquals(1, summaries.started.size)
        c.homeIntent(context) // same day: reused
        assertEquals(1, summaries.started.size)
        assertEquals("session-1", profiles.current().activeSession?.sessionId)
    }

    @Test
    fun aNewDayOpensANewSession() = runTest {
        val profiles = FakeProfiles(SettingsSnapshot(profiles = listOf(sam)))
        val summaries = FakeSummaries()
        val c = controller(profiles, summaries)
        c.enroll("sam", "4821")
        c.homeIntent(context)
        today = today.plusDays(1)
        c.homeIntent(context)
        assertEquals(2, summaries.started.size)
        assertEquals("session-2", profiles.current().activeSession?.sessionId)
    }

    @Test
    fun disableEndsTheDayAndClearsTheRole() = runTest {
        val profiles = FakeProfiles(SettingsSnapshot(profiles = listOf(sam)))
        val c = controller(profiles)
        c.enroll("sam", "4821"); c.homeIntent(context)
        c.disable()
        assertNull(c.current().role)
        assertNull(profiles.current().activeSession)
        assertNull(c.homeIntent(context))
    }

    @Test
    fun confirmParentPinNeedsAStoredPinAndOpensTheParentWindow() = runTest {
        val profiles = FakeProfiles(SettingsSnapshot(profiles = listOf(sam)))
        val c = controller(profiles)
        val activity = org.robolectric.Robolectric.buildActivity(FragmentActivity::class.java).get()
        assertFalse(c.confirmParentPin(activity, "t", "s"), "no PIN set: never confirmed")
        assertFalse(c.isParentWindowOpen())
        c.enroll("sam", "4821")
        assertTrue(c.confirmParentPin(activity, "t", "s"))
        assertTrue(c.isParentWindowOpen())
        prompt.answer = false
        assertFalse(c.confirmParentPin(activity, "t", "s"))
    }
}
