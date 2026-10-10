package com.orbo.features.handoff.platform

import android.content.Context
import android.content.Intent
import androidx.fragment.app.FragmentActivity
import com.orbo.features.kiddevice.DeviceRole
import com.orbo.features.kiddevice.KidDeviceApi
import com.orbo.features.kiddevice.KidDeviceState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/** The parent credential follows the device role: PIN on a kid device, the phone's own credential otherwise. */
@RunWith(RobolectricTestRunner::class)
class RoleAwareParentUnlockTest {
    private class FakeKidDevice(private val role: DeviceRole?) : KidDeviceApi {
        var pinPrompts = 0
        private val snapshot = KidDeviceState(role, "sam", true)
        override val state: Flow<KidDeviceState> get() = flowOf(snapshot)
        override suspend fun current(): KidDeviceState = snapshot
        override suspend fun enroll(profileId: String, pin: String) = Unit
        override suspend fun setParentPhoneRole() = Unit
        override suspend fun disable() = Unit
        override suspend fun verifyPin(pin: String) = false
        override suspend fun confirmParentPin(activity: FragmentActivity, title: String, subtitle: String): Boolean { pinPrompts++; return true }
        override suspend fun homeIntent(context: Context): Intent? = null
        override fun missingProtections(context: Context): Set<String> = emptySet()
        override fun isParentWindowOpen() = false
    }

    private class FakeBiometric : ParentUnlock {
        var calls = 0
        override suspend fun confirm(activity: FragmentActivity, title: String, subtitle: String): Boolean { calls++; return false }
    }

    @Test
    fun kidDeviceUsesThePin() = runTest {
        val kid = FakeKidDevice(DeviceRole.kid_device)
        val bio = FakeBiometric()
        val activity = Robolectric.buildActivity(FragmentActivity::class.java).get()
        assertEquals(true, RoleAwareParentUnlock(bio, kid).confirm(activity, "t", "s"))
        assertEquals(1, kid.pinPrompts); assertEquals(0, bio.calls)
    }

    @Test
    fun parentPhoneUsesTheBiometricPath() = runTest {
        val kid = FakeKidDevice(DeviceRole.parent_phone)
        val bio = FakeBiometric()
        val activity = Robolectric.buildActivity(FragmentActivity::class.java).get()
        assertEquals(false, RoleAwareParentUnlock(bio, kid).confirm(activity, "t", "s"))
        assertEquals(1, bio.calls); assertEquals(0, kid.pinPrompts)
    }
}
