package com.orbo.debugcapture

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Rect
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class RedactionTest {
    private val nodes = listOf(
        CaptureNode("Chat from Builder_99: hey", "android.widget.TextView", Rect(0, 0, 100, 20)),
        CaptureNode("follow @cool_kid_42", "android.widget.TextView", Rect(0, 30, 100, 50)),
        CaptureNode("Obby Tower", "android.widget.TextView", Rect(0, 60, 100, 80)),
        CaptureNode("", "android.widget.ImageView", Rect(0, 100, 100, 200)),
        CaptureNode("Sam says hi", "android.widget.TextView", Rect(0, 210, 100, 230)),
    )

    @Test
    fun handlesSendersAndListedNamesBecomeRegionsAndAreStrippedFromText() {
        val regions = personalRegions(nodes, listOf("Sam"))
        assertEquals(listOf("handles", "handles", "names"), regions.map { it.kind })
        assertEquals("Chat from [handle]: hey follow [handle] [name] says hi", redactText("Chat from Builder_99: hey follow @cool_kid_42 Sam says hi", listOf("Sam")))
        assertEquals(listOf(Rect(0, 100, 100, 200)), imageRegions(nodes).map { it.rect })
    }

    @Test
    fun pixelateAndBlackoutDestroyTheOriginalPixels() {
        val bmp = Bitmap.createBitmap(200, 200, Bitmap.Config.ARGB_8888)
        for (x in 0 until 200) for (y in 0 until 200) bmp.setPixel(x, y, if ((x / 4 + y / 4) % 2 == 0) Color.RED else Color.BLUE)
        val rect = Rect(20, 20, 120, 120)
        val before = (20 until 120).sumOf { x -> (20 until 120).count { y -> bmp.getPixel(x, y) == Color.RED } }
        pixelate(bmp, rect)
        val afterDistinct = (20 until 120).flatMap { x -> (20 until 120).map { y -> bmp.getPixel(x, y) } }.toSet().size
        assertTrue(afterDistinct < 40, "pixelated region should collapse to a few colors, got $afterDistinct")
        assertTrue(before > 1000)
        blackout(bmp, Rect(150, 150, 400, 400))
        assertEquals(Color.BLACK, bmp.getPixel(199, 199))
        assertEquals(Color.RED, bmp.getPixel(0, 0)) // outside both regions untouched
    }

    @Test
    fun savedItemFollowsTheDatasetSchemaWithNoLabel() {
        val dir = org.robolectric.RuntimeEnvironment.getApplication().filesDir
        val store = CaptureStore(dir)
        val item = CaptureItem("scr-test1", "com.roblox.client", "Chat from [handle]: hey", null, "tester-03", java.time.LocalDate.of(2026, 10, 12), listOf("handles"), false)
        val saved = store.save(item, Bitmap.createBitmap(4, 4, Bitmap.Config.ARGB_8888))
        val json = org.json.JSONObject(java.io.File(saved, "item.json").readText())
        assertEquals("capture:tester-03:2026-10-12", json.getString("source"))
        assertTrue(json.isNull("label") && json.getString("license") == "own-capture" && json.getJSONArray("redactions").getString(0) == "handles")
        assertEquals(1, store.count())
    }
}
