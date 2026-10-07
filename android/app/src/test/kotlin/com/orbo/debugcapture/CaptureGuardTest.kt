package com.orbo.debugcapture

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CaptureGuardTest {
    @Test
    fun kidSessionsAreNeverCapturable() {
        assertEquals(CaptureGuard.ORBO_MODE_ON, CaptureGuard.refusalReason(true, "com.roblox.client", "com.orbo.app", true, "tester-01"))
    }

    @Test
    fun ownAppMissingServiceAndMissingTesterAreRefused() {
        assertEquals(CaptureGuard.NO_SERVICE, CaptureGuard.refusalReason(false, "com.roblox.client", "com.orbo.app", false, "tester-01"))
        assertEquals(CaptureGuard.OWN_APP, CaptureGuard.refusalReason(false, "com.orbo.app", "com.orbo.app", true, "tester-01"))
        assertEquals(CaptureGuard.OWN_APP, CaptureGuard.refusalReason(false, null, "com.orbo.app", true, "tester-01"))
        assertEquals(CaptureGuard.NO_TESTER, CaptureGuard.refusalReason(false, "com.roblox.client", "com.orbo.app", true, " "))
    }

    @Test
    fun adultTesterOnARealAppIsAllowed() {
        assertNull(CaptureGuard.refusalReason(false, "com.roblox.client", "com.orbo.app", true, "tester-01"))
    }
}
