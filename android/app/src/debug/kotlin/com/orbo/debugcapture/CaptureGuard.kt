package com.orbo.debugcapture

/**
 * Who may be captured (docs/ml/data-pipeline.md §1–2): adult testers on real apps, never a kid session.
 * Pure, so the refusal rules are unit-tested. Null = allowed.
 */
object CaptureGuard {
    const val ORBO_MODE_ON = "orbo_mode_on"
    const val OWN_APP = "own_app"
    const val NO_SERVICE = "no_accessibility_service"
    const val NO_TESTER = "no_tester_id"

    fun refusalReason(kidModeActive: Boolean, foregroundPackage: String?, ownPackage: String, serviceConnected: Boolean, testerId: String): String? = when {
        kidModeActive -> ORBO_MODE_ON // kid sessions are never capturable (Invariant 3)
        !serviceConnected -> NO_SERVICE
        foregroundPackage == null || foregroundPackage == ownPackage -> OWN_APP
        testerId.isBlank() -> NO_TESTER
        else -> null
    }
}
