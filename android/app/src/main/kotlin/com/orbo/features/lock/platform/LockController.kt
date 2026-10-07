package com.orbo.features.lock.platform

import android.app.Activity
import android.app.ActivityManager
import android.app.NotificationManager
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * SP2 lock (docs/architecture/security.md T1, flows.md F1 step F): home role + screen pinning + Do Not Disturb.
 * Engage only inside a consented session; release restores DND. The home role cannot be handed back by code:
 * `homeSettingsIntent()` opens the system picker for the parent (M2 exit flow). Over adb (dev phone):
 * `adb shell cmd package set-home-activity <previous launcher component>`.
 */
@Singleton
class LockController @Inject constructor(@ApplicationContext private val context: Context) {
    private val notifications: NotificationManager get() = context.getSystemService(NotificationManager::class.java)
    private val roles: RoleManager get() = context.getSystemService(RoleManager::class.java)
    private var previousFilter: Int? = null

    fun isHomeRoleHeld(): Boolean = roles.isRoleAvailable(RoleManager.ROLE_HOME) && roles.isRoleHeld(RoleManager.ROLE_HOME)
    fun hasDndAccess(): Boolean = notifications.isNotificationPolicyAccessGranted

    /** Android's "Ask for PIN before unpinning" (S10+ session 1: without it the Back+Recents hold unpins silently). */
    fun unpinNeedsCredential(): Boolean = Settings.Secure.getInt(context.contentResolver, "lock_to_app_exit_locked", 0) == 1

    /** Lock-related protections still missing (P6 walkthrough asks for them; hand-off refuses without them). */
    fun missing(): Set<String> = buildSet {
        if (!isHomeRoleHeld()) add("home_role")
        if (!hasDndAccess()) add("dnd_access")
        if (!unpinNeedsCredential()) add("unpin_credential")
    }

    fun requestHomeRoleIntent(): Intent = roles.createRequestRoleIntent(RoleManager.ROLE_HOME)
    fun dndAccessIntent(): Intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
    fun homeSettingsIntent(): Intent = Intent(Settings.ACTION_HOME_SETTINGS)

    /** DND on (priority only) and screen pinning for [activity]. Pinning asks the user to confirm unless Orbo is device owner. */
    fun engage(activity: Activity) {
        if (hasDndAccess()) {
            if (previousFilter == null) previousFilter = notifications.currentInterruptionFilter // first engage only (S10+: re-engage overwrote it with PRIORITY)
            notifications.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY)
        }
        val am = activity.getSystemService(ActivityManager::class.java)
        if (am.lockTaskModeState == ActivityManager.LOCK_TASK_MODE_NONE) runCatching { activity.startLockTask() }
    }

    private val handler = Handler(Looper.getMainLooper())
    private var watchdog: Runnable? = null

    fun isPinned(): Boolean = context.getSystemService(ActivityManager::class.java).lockTaskModeState != ActivityManager.LOCK_TASK_MODE_NONE

    /**
     * Fail closed on an unexpected unpin (S10+ session 1: the Back+Recents hold unpinned with no credential and Orbo
     * noticed nothing). Polls the lock task state every [POLL_MS]. The system's "Pin this app?" dialog waits for the
     * parent's tap, so the unpin check arms only after the task was seen pinned (S10+ session 2: a fixed 3 s grace fired
     * during that dialog and ended the session). A pin never confirmed within [PIN_CONFIRM_MS] fails closed too:
     * [onUnpinned] gets `"unpinned"` or `"pin_not_confirmed"`. Runs until [stopWatching] / [release].
     */
    fun watchUnpin(onUnpinned: (String) -> Unit) {
        stopWatching()
        var sawPinned = false
        var waitedMs = 0L
        val r = object : Runnable {
            override fun run() {
                val pinned = isPinned()
                if (pinned) sawPinned = true
                waitedMs += POLL_MS
                when {
                    !pinned && sawPinned -> { watchdog = null; onUnpinned("unpinned") }
                    !pinned && waitedMs >= PIN_CONFIRM_MS -> { watchdog = null; onUnpinned("pin_not_confirmed") }
                    else -> handler.postDelayed(this, POLL_MS)
                }
            }
        }
        watchdog = r
        handler.postDelayed(r, POLL_MS)
    }

    fun stopWatching() { watchdog?.let(handler::removeCallbacks); watchdog = null }

    /** After the parent unlocked: unpin and restore the previous DND filter. */
    fun release(activity: Activity) {
        stopWatching()
        runCatching { activity.stopLockTask() }
        previousFilter?.let { if (hasDndAccess()) notifications.setInterruptionFilter(it) }
        previousFilter = null
    }

    companion object {
        const val POLL_MS = 1_000L
        const val PIN_CONFIRM_MS = 20_000L
    }
}
