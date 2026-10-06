package com.orbo.features.handoff

import androidx.fragment.app.FragmentActivity

/**
 * Public API of the `handoff` feature (S-01 §2.3): the ONLY file other features may import.
 * Owns: H1 Start (hand-off, countdown) and X1 Exit; the persistent notice K6 (Round 2).
 * The parent home (P8) and countdown (H1) composables are hosted by MainActivity (the composition root).
 */
interface HandoffApi {
    /**
     * X1: system unlock (subtitle "Leave Orbo mode"); on success ends the session and opens P9 for it.
     * Returns false when the parent cancelled or failed: the kid stays in Orbo mode.
     */
    suspend fun requestExit(activity: FragmentActivity, sessionId: String): Boolean
}
