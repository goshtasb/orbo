package com.orbo.features.handoff.ui

import android.content.Context
import com.orbo.R

/**
 * P8 message for a refused hand-off (flows.md F1 step D: "Ask parent to re-grant; Orbo mode stays off"). The reason is
 * the view model's fixed token; a cancelled credential shows nothing. Ruling 2026-10-07 (Ashkan): a refusal must show a
 * clear parent message and never start unprotected.
 */
fun refusalMessage(context: Context, reason: String): String? {
    if (reason == "consent_missing") return context.getString(R.string.handoff_refused_consent)
    val list = reason.removePrefix("protection_missing:")
    if (list == reason) return null
    val first = list.split(",").firstOrNull { it.isNotBlank() } ?: return null
    val fix = when (first) {
        "unpin_credential" -> R.string.protection_unpin_credential
        "home_role" -> R.string.protection_home_role
        "dnd_access" -> R.string.protection_dnd_access
        "accessibility" -> R.string.protection_accessibility
        "overlay" -> R.string.protection_overlay
        else -> R.string.protection_other
    }
    return context.getString(R.string.handoff_refused_protection, context.getString(fix))
}
