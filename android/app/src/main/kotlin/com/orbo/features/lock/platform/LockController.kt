package com.orbo.features.lock.platform

import android.app.Activity
import android.app.ActivityManager
import android.app.NotificationManager
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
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

    /** Lock-related protections still missing (P6 walkthrough asks for them; hand-off refuses without them). */
    fun missing(): Set<String> = buildSet {
        if (!isHomeRoleHeld()) add("home_role")
        if (!hasDndAccess()) add("dnd_access")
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

    /** After the parent unlocked: unpin and restore the previous DND filter. */
    fun release(activity: Activity) {
        runCatching { activity.stopLockTask() }
        previousFilter?.let { if (hasDndAccess()) notifications.setInterruptionFilter(it) }
        previousFilter = null
    }
}
