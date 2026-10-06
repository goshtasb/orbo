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
}
