package com.orbo.features.lock.platform

import android.app.ActivityManager
import android.content.Context
import android.os.Looper
import android.provider.Settings
import androidx.test.core.app.ApplicationProvider
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.time.Duration
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** SP2 unpin watchdog and the "Ask for PIN before unpinning" requirement (S10+ sessions 1 and 2). */
@RunWith(RobolectricTestRunner::class)
class LockControllerTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val am = shadowOf(context.getSystemService(ActivityManager::class.java))
    private val looper = shadowOf(Looper.getMainLooper())

    /** Repro (S10+ 2026-10-07 07:22:02–07:22:05): lock state NONE while the system "Pin this app?" dialog waits for the parent. */
    @Test
    fun watchdogWaitsForThePinDialogAndFiresOnlyAfterAPinnedTaskIsUnpinned() {
        val lock = LockController(context)
        val fired = ArrayList<String>()
        am.setLockTaskModeState(ActivityManager.LOCK_TASK_MODE_NONE)
        lock.watchUnpin { fired += it }
        looper.idleFor(Duration.ofSeconds(5))
        assertEquals(emptyList(), fired, "the dialog grace must not end the session")
        am.setLockTaskModeState(ActivityManager.LOCK_TASK_MODE_PINNED)
        looper.idleFor(Duration.ofSeconds(60))
        assertEquals(emptyList(), fired)
        am.setLockTaskModeState(ActivityManager.LOCK_TASK_MODE_NONE)
        looper.idleFor(Duration.ofSeconds(2))
        assertEquals(listOf("unpinned"), fired)
        looper.idleFor(Duration.ofSeconds(5))
        assertEquals(listOf("unpinned"), fired, "fires once")
    }

    @Test
    fun pinNeverConfirmedFailsClosedAfterTheTimeout() {
        val lock = LockController(context)
        val fired = ArrayList<String>()
        am.setLockTaskModeState(ActivityManager.LOCK_TASK_MODE_NONE)
        lock.watchUnpin { fired += it }
        looper.idleFor(Duration.ofMillis(LockController.PIN_CONFIRM_MS - 1_500))
        assertEquals(emptyList(), fired)
        looper.idleFor(Duration.ofSeconds(2))
        assertEquals(listOf("pin_not_confirmed"), fired)
    }

    @Test
    fun stopWatchingCancelsThePoll() {
        val lock = LockController(context)
        val fired = ArrayList<String>()
        am.setLockTaskModeState(ActivityManager.LOCK_TASK_MODE_PINNED)
        lock.watchUnpin { fired += it }
        looper.idleFor(Duration.ofSeconds(3))
        lock.stopWatching()
        am.setLockTaskModeState(ActivityManager.LOCK_TASK_MODE_NONE)
        looper.idleFor(Duration.ofSeconds(5))
        assertEquals(emptyList(), fired)
    }

    /** Repro (S10+ session 1, row 9): lock_to_app_exit_locked = 0 let the Back+Recents hold unpin without a credential. */
    @Test
    fun handOffNeedsTheUnpinCredentialSetting() {
        val lock = LockController(context)
        Settings.Secure.putInt(context.contentResolver, "lock_to_app_exit_locked", 0)
        assertTrue("unpin_credential" in lock.missing())
        Settings.Secure.putInt(context.contentResolver, "lock_to_app_exit_locked", 1)
        assertFalse("unpin_credential" in lock.missing())
    }
}
