package com.orbo.features.guardian.platform

import android.content.Context
import android.content.Intent
import com.orbo.features.lock.LockApi
import com.orbo.shared.apps.InstalledApps
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** After a step-in: back to the last approved app, or to the kid home when there is none (K4 "returns"). */
@Singleton
class ReturnToApp @Inject constructor(@ApplicationContext private val context: Context, private val apps: InstalledApps, private val lock: LockApi) {
    @Volatile var kidHomeIntent: Intent? = null

    fun go(packageName: String?) {
        val intent = packageName?.let(apps::launchIntent)?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) ?: kidHomeIntent ?: return
        runCatching { context.startActivity(intent) }
    }
}
