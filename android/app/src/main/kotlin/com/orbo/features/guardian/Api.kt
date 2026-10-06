package com.orbo.features.guardian

import android.content.Context

/**
 * Public API of the `guardian` feature (S-01 §2.3): the ONLY file other features may import.
 * Owns: accessibility observation of approved apps, brain decision per screen change, K4 Step-in / Nudge, fail closed.
 */
interface GuardianApi {
    /** Starts deciding every screen change for this profile and session. The accessibility service must be enabled. */
    suspend fun start(profileId: String, sessionId: String, onProtectionLost: () -> Unit)

    fun stop()

    /**
     * Protections Orbo mode cannot run without (flows.md F1 "all permissions still granted?"). Empty = ready.
     * Keys: `accessibility`, `overlay`. The hand-off refuses to start while any is missing (fail closed, S-05 §2).
     */
    fun missingProtections(context: Context): Set<String>
}
