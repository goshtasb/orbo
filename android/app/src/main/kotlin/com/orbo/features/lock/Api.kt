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

    /** Lock protections still missing: `home_role`, `dnd_access` (SP2). Hand-off refuses to start while any is missing. */
    fun missingProtections(): Set<String>
}
