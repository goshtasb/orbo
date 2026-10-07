package com.orbo.features.lock.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.orbo.features.lock.platform.LockController
import com.orbo.features.lock.state.KidModeState
import com.orbo.testing.FakeProfiles
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** K4 return goes through the pinned task root; nothing starts without a session (S10+ session 1: NEW_TASK = lock-task violation). */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class LockApiImplTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun returnIntentTargetsKidActivityWithTheAppAndClearTop() {
        val i = LockApiImpl.returnIntent(context, KidModeState.Active("sam", "s1", "Sam"), "com.android.chrome")
        assertEquals(KidActivity::class.java.name, i.component?.className)
        assertEquals("com.android.chrome", i.getStringExtra(KidActivity.EXTRA_OPEN_APP))
        assertEquals("s1", i.getStringExtra(KidActivity.EXTRA_SESSION_ID))
        assertTrue(i.flags and Intent.FLAG_ACTIVITY_CLEAR_TOP != 0)
        assertTrue(i.flags and Intent.FLAG_ACTIVITY_NEW_TASK != 0)
        assertNull(LockApiImpl.returnIntent(context, KidModeState.Active("sam", "s1", "Sam"), null).getStringExtra(KidActivity.EXTRA_OPEN_APP), "null = kid home")
    }

    @Test
    fun noSessionNoLaunch() = runTest {
        val kidMode = KidModeState(FakeProfiles(), TestScope(testScheduler))
        LockApiImpl(LockController(context), kidMode).returnToKidTask(context, "com.android.chrome")
        assertNull(shadowOf(context as Application).nextStartedActivity)
        kidMode.start("sam", "s1", "Sam")
        LockApiImpl(LockController(context), kidMode).returnToKidTask(context, "com.android.chrome")
        assertEquals("com.android.chrome", shadowOf(context).nextStartedActivity?.getStringExtra(KidActivity.EXTRA_OPEN_APP))
    }
}
