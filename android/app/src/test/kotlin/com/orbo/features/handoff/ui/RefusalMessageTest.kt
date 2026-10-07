package com.orbo.features.handoff.ui

import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.ResolveInfo
import android.provider.Settings
import androidx.test.core.app.ApplicationProvider
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** A refused hand-off tells the parent what to fix, with the device's own path; a cancelled credential says nothing (F1 step D). */
@RunWith(RobolectricTestRunner::class)
class RefusalMessageTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val token = "protection_missing:unpin_credential" // verbatim log line from the S10+ with the setting off

    @Test
    fun samsungGetsTheOneUiPath() {
        val r = refusalMessage(context, token, manufacturer = "samsung")!!
        assertEquals("Orbo needs one more setting. Turn on \"Ask for PIN before unpinning\" in Settings → Biometrics and security → Other security settings → Pin windows.", r.text)
    }

    @Test
    fun stockGetsTheAppPinningPath() {
        val r = refusalMessage(context, token, manufacturer = "Google")!!
        assertEquals("Orbo needs one more setting. Turn on \"Ask for PIN before unpinning\" in Settings → Security → App pinning.", r.text)
    }

    @Test
    fun openSettingsOnlyWhereTheDeviceResolvesAScreen() {
        assertNull(refusalMessage(context, token, manufacturer = "samsung")!!.settings, "nothing resolves on a bare test device")
        val info = ResolveInfo().apply { activityInfo = ActivityInfo().apply { packageName = "com.android.settings"; name = "Security" } }
        shadowOf(context.packageManager).addResolveInfoForIntent(Intent(Settings.ACTION_SETTINGS), info)
        assertEquals(Settings.ACTION_SETTINGS, refusalMessage(context, token, manufacturer = "samsung")!!.settings?.action, "Samsung: Settings home, never the security screen that crashed")
        assertEquals(Settings.ACTION_SETTINGS, refusalMessage(context, token, manufacturer = "Google")!!.settings?.action, "no alias resolves: Settings home")
        assertEquals(Settings.ACTION_HOME_SETTINGS, refusalMessage(context, "protection_missing:home_role,overlay")!!.settings?.action)
    }

    @Test
    fun otherReasons() {
        assertTrue("Home app" in refusalMessage(context, "protection_missing:home_role,overlay")!!.text)
        assertTrue("setup" in refusalMessage(context, "protection_missing:something_new")!!.text)
        assertNull(refusalMessage(context, "unlock_failed"))
        assertEquals("Orbo can't start yet: finish the consent step in setup.", refusalMessage(context, "consent_missing")!!.text)
    }
}
