package com.orbo.features.kiddevice.state

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/** PRD v2 S1.4: 4–6 digits, salted hash only, never the PIN. */
class ParentPinHasherTest {
    private val h = ParentPinHasher()

    @Test
    fun hashVerifiesTheSamePinAndRejectsOthers() {
        val stored = h.hash("4821", iterations = 1_000)
        assertTrue(h.verify("4821", stored))
        assertFalse(h.verify("4822", stored))
        assertFalse(h.verify("48210", stored))
        assertFalse(stored.hashHex.contains("4821"), "the PIN is never stored in clear")
        assertEquals(32, stored.saltHex.length)
    }

    @Test
    fun saltDiffersPerHash() {
        assertNotEquals(h.hash("123456", 1_000).saltHex, h.hash("123456", 1_000).saltHex)
    }

    @Test
    fun formatIsFourToSixDigits() {
        assertTrue(h.isValidFormat("0000")); assertTrue(h.isValidFormat("123456"))
        assertFalse(h.isValidFormat("123")); assertFalse(h.isValidFormat("1234567")); assertFalse(h.isValidFormat("12a4"))
        assertFailsWith<IllegalArgumentException> { h.hash("12") }
    }
}
