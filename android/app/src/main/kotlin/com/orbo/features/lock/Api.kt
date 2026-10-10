package com.orbo.features.lock

import android.content.Context
import android.content.Intent

/**
 * Public API of the `lock` feature (S-01 §2.3): the ONLY file other features may import.
 * Owns: K1 kid home, the launcher role, allowlist enforcement, screen pinning, Do Not Disturb (SP2 first).
 */
interface LockApi {
    /** Intent that opens kid mode (K1) for a profile and an open session. Lock enforcement itself lands with SP2. */
    fun kidModeIntent(context: Context, profileId: String, sessionId: String, nickname: String): Intent

    /** Lock protections still missing: `home_role`, `dnd_access`, `unpin_credential` (SP2). Hand-off refuses to start while any is missing. */
    fun missingProtections(): Set<String>

    /**
     * After a step-in: back to the approved app [openPackage], or to K1 when null. Goes through the kid-mode task
     * root, because while Orbo is pinned a NEW_TASK launch from a service is a lock-task violation (S10+ session 1).
     * No-op without an active session.
     */
    fun returnToKidTask(context: Context, openPackage: String?)

    /** Kid-device mode (amendment 003) needs only the HOME role from this feature; pinning and DND are hand-off mode. */
    fun isHomeRoleHeld(): Boolean
    fun requestHomeRoleIntent(): Intent
}
