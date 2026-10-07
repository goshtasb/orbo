package com.orbo.features.handoff.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.orbo.R

/** What P8 shows for a refused hand-off: the sentence, and the settings screen to open when the device has one. */
data class Refusal(val text: String, val settings: Intent?)

/**
 * P8 message for a refused hand-off (flows.md F1 step D: "Ask parent to re-grant; Orbo mode stays off"). The reason is
 * the view model's fixed token; a cancelled credential shows nothing. Copy per Ashkan's review 2026-10-07 (device-aware
 * path, "Open settings" where supported); pending copy review until the Round 2 setup screens replace it.
 */
fun refusalMessage(context: Context, reason: String, manufacturer: String = Build.MANUFACTURER): Refusal? {
    if (reason == "consent_missing") return Refusal(context.getString(R.string.handoff_refused_consent), null)
    val list = reason.removePrefix("protection_missing:")
    if (list == reason) return null
    val first = list.split(",").firstOrNull { it.isNotBlank() } ?: return null
    val samsung = manufacturer.equals("samsung", ignoreCase = true)
    fun needs(fix: Int, intent: Intent?) = Refusal(context.getString(R.string.handoff_refused_protection, context.getString(fix)), intent)
    return when (first) {
        "unpin_credential" -> Refusal(
            context.getString(if (samsung) R.string.protection_unpin_credential_samsung else R.string.protection_unpin_credential_stock),
            pinningSettingsIntent(context, samsung),
        )
        "home_role" -> needs(R.string.protection_home_role, Intent(Settings.ACTION_HOME_SETTINGS))
        "dnd_access" -> needs(R.string.protection_dnd_access, Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
        "accessibility" -> needs(R.string.protection_accessibility, Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        "overlay" -> needs(R.string.protection_overlay, Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + context.packageName)))
        else -> needs(R.string.protection_other, null)
    }
}

/**
 * Stock Android: the Settings app's screen-pinning alias (unverified on a Pixel; resolved at runtime). Everywhere else,
 * and on Samsung always, the Settings home page with the written path (ruling 2026-10-07): One UI 4.1 routes the alias to
 * its home page, exports no pinning activity, and its Biometrics and security screen crashed when opened by intent
 * (S10+ session 2, `Tile.getKey` NullPointerException in Samsung's dynamic menu).
 */
private fun pinningSettingsIntent(context: Context, samsung: Boolean): Intent? {
    val pm = context.packageManager
    if (!samsung) {
        val alias = Intent().setClassName("com.android.settings", "com.android.settings.Settings\$ScreenPinningSettingsActivity")
        if (pm.resolveActivity(alias, 0) != null) return alias
    }
    return Intent(Settings.ACTION_SETTINGS).takeIf { pm.resolveActivity(it, 0) != null }
}
