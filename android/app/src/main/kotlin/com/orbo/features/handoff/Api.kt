package com.orbo.features.handoff

/**
 * Public API of the `handoff` feature (S-01 §2.3): the ONLY file other features may import.
 * Owns: H1 Start (hand-off, countdown) and X1 Exit; the persistent notice K6 (Round 2).
 * The parent home (P8) and countdown (H1) composables are hosted by MainActivity (the composition root).
 */
interface HandoffApi {
    /** Exit flow entry point (X1): parent unlock, then the session summary. Wired when the overlay lands. */
    suspend fun requestExit(sessionId: String): Boolean
}
