package com.orbo.features.guardian.platform

import android.content.Context
import com.orbo.features.lock.LockApi
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * After a step-in: back to the last approved app, or to the kid home when there is none (K4 "returns"). The lock
 * feature relays the launch through the pinned task root; a NEW_TASK launch from here would be a lock-task violation.
 */
@Singleton
class ReturnToApp @Inject constructor(@ApplicationContext private val context: Context, private val lock: LockApi) {
    fun go(packageName: String?) = lock.returnToKidTask(context, packageName)
}
