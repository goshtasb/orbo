package com.orbo.debugcapture

import android.graphics.Bitmap
import com.orbo.shared.store.BlobCipher
import org.json.JSONObject
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.io.File
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Reversible test cipher: proves framing and that nothing readable touches disk (the Keystore cipher is ADR-010's). */
private object XorCipher : BlobCipher {
    override fun encrypt(plain: ByteArray) = plain.map { (it.toInt() xor 0x5A).toByte() }.toByteArray()
    override fun decrypt(blob: ByteArray) = encrypt(blob)
}

@RunWith(RobolectricTestRunner::class)
class CaptureStoreTest {
    private val root = File(RuntimeEnvironment.getApplication().filesDir, "t-${System.nanoTime()}").apply { mkdirs() }
    private val store = CaptureStore(root, XorCipher)
    private val item = CaptureItem("scr-test1", "com.roblox.client", "Chat from [handle]: hey", null, "tester-03", LocalDate.of(2026, 10, 12), listOf("handles"), false, 1_760_000_000_000L)
    private val bitmap = Bitmap.createBitmap(4, 4, Bitmap.Config.ARGB_8888)

    @Test
    fun unconfirmedCaptureIsNeverWritten() {
        PendingCapture.offer(item, bitmap)
        PendingCapture.discard()
        assertNull(PendingCapture.peek())
        assertNull(PendingCapture.confirm(store))
        assertEquals(0, store.count())
        assertFalse(File(root, "capture").exists())
    }

    @Test
    fun confirmedCaptureIsStoredEncryptedOnly() {
        PendingCapture.offer(item, bitmap)
        val msg = PendingCapture.confirm(store)
        assertTrue(msg?.startsWith("saved scr-test1") == true)
        val dir = File(root, "capture/scr-test1")
        assertEquals(setOf("screenshot.png.enc", "item.json.enc"), dir.list()?.toSet())
        val raw = File(dir, "item.json.enc").readBytes().decodeToString()
        assertFalse(raw.contains("roblox") || raw.contains("tester-03") || raw.contains("[handle]"), "plaintext on disk")
        val png = File(dir, "screenshot.png.enc").readBytes()
        assertFalse(png.size > 8 && png[1] == 'P'.code.toByte() && png[2] == 'N'.code.toByte(), "PNG header on disk")
        assertNull(PendingCapture.peek())
    }

    @Test
    fun exportNeedsTheTesterIdAndWritesAManifest() {
        store.save(item, bitmap)
        store.save(item.copy(id = "scr-other", testerId = "tester-09"), bitmap)
        assertNull(store.export(" "))
        val out = store.export("tester-03") ?: error("no export")
        val manifest = JSONObject(File(out, "manifest.json").readText())
        assertEquals("tester-03", manifest.getString("tester"))
        val items = manifest.getJSONArray("items")
        assertEquals(1, items.length()) // only this tester's items
        val first = items.getJSONObject(0)
        assertEquals("capture:tester-03:2026-10-12", first.getString("source"))
        assertEquals("com.roblox.client", first.getString("app"))
        assertEquals("handles", first.getJSONArray("redactions").getString(0))
        assertTrue(first.getString("captured_at").startsWith("2025") || first.getString("captured_at").startsWith("2026"))
        assertTrue(File(out, "scr-test1/screenshot.png").readBytes().let { it[1] == 'P'.code.toByte() })
        val json = JSONObject(File(out, "scr-test1/item.json").readText())
        assertTrue(json.isNull("label") && json.getBoolean("tester_confirmed_no_third_parties"))
    }
}
