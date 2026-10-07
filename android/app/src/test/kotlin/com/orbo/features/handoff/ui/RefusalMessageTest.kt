package com.orbo.features.handoff.ui

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** A refused hand-off tells the parent what to fix; a cancelled credential says nothing (F1 step D). */
@RunWith(RobolectricTestRunner::class)
class RefusalMessageTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    /** Verbatim token logged on the S10+ when "Ask for PIN before unpinning" was off. */
    @Test
    fun missingUnpinCredentialNamesTheSetting() {
        val text = refusalMessage(context, "protection_missing:unpin_credential")!!
        assertTrue(text.startsWith("Orbo can't start yet"), text)
        assertTrue("Ask for PIN before unpinning" in text, text)
    }

    @Test
    fun firstMissingProtectionIsNamedUnknownOnesFallBack() {
        assertTrue("Home app" in refusalMessage(context, "protection_missing:home_role,overlay")!!)
        assertTrue("setup" in refusalMessage(context, "protection_missing:something_new")!!)
    }

    @Test
    fun cancelledCredentialShowsNothingConsentShowsSetup() {
        assertNull(refusalMessage(context, "unlock_failed"))
        assertEquals("Orbo can't start yet: finish the consent step in setup.", refusalMessage(context, "consent_missing"))
    }
}
