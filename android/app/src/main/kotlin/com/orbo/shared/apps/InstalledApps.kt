package com.orbo.shared.apps

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** One installed, launchable app. Icons come from the installed app itself (design/README.md: never mock brands). */
data class InstalledApp(val packageName: String, val label: String, val icon: Drawable?)

/** Reads labels, icons and launch intents for app ids. Package names are the only identifier Orbo keeps. */
@Singleton
class InstalledApps @Inject constructor(@ApplicationContext private val context: Context) {
    private val pm: PackageManager get() = context.packageManager

    fun lookup(packageName: String): InstalledApp? = runCatching {
        val info = pm.getApplicationInfo(packageName, 0)
        InstalledApp(packageName, pm.getApplicationLabel(info).toString(), pm.getApplicationIcon(info))
    }.getOrNull()

    /** Installed apps among [packageNames], in the given order. Uninstalled ids are skipped. */
    fun resolve(packageNames: Collection<String>): List<InstalledApp> = packageNames.mapNotNull(::lookup)

    fun label(packageName: String): String = lookup(packageName)?.label ?: packageName

    fun launchIntent(packageName: String): Intent? = pm.getLaunchIntentForPackage(packageName)

    /**
     * SP2 experiment (S10+ session 1): while Orbo's task is pinned, a NEW_TASK launch is a "Lock Task Mode violation".
     * Without that flag a standard-launch-mode activity starts inside the pinned task, which lock task mode allows.
     * Apps whose launcher activity is singleTask/singleInstance will still be refused by the system (observed, logged).
     */
    fun launchIntentInCallerTask(packageName: String): Intent? =
        pm.getLaunchIntentForPackage(packageName)?.apply { flags = flags and Intent.FLAG_ACTIVITY_NEW_TASK.inv() and Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED.inv() }
}
