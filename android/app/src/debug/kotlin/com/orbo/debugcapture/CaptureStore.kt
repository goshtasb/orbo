package com.orbo.debugcapture

import android.graphics.Bitmap
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.LocalDate
import java.util.UUID

/** One captured item, saved as docs/ml/data-pipeline.md §4 (label and band are filled by human labelers later). */
data class CaptureItem(
    val id: String, val app: String, val text: String, val url: String?,
    val testerId: String, val date: LocalDate, val redactions: List<String>, val adultBlackout: Boolean,
) {
    fun toJson(imageName: String): JSONObject = JSONObject()
        .put("id", id).put("set", "screens-v1-raw").put("app", app).put("band", JSONObject.NULL)
        .put("image", imageName).put("text", text).put("url", url ?: JSONObject.NULL)
        .put("label", JSONObject.NULL).put("action_expected", JSONObject.NULL)
        .put("labels_raw", JSONArray()).put("hard_negative", false).put("injection", false)
        .put("source", "capture:$testerId:$date").put("redactions", JSONArray(redactions))
        .put("adult_images_blacked_out", adultBlackout).put("license", "own-capture")
}

/** App-private folder `files/capture/<id>/`; export with `adb exec-out run-as com.orbo.app tar c files/capture`. */
class CaptureStore(private val root: File) {
    fun newId(): String = "scr-" + UUID.randomUUID().toString().take(8)

    fun save(item: CaptureItem, redacted: Bitmap): File {
        val dir = File(root, "capture/${item.id}").apply { mkdirs() }
        File(dir, "screenshot.png").outputStream().use { redacted.compress(Bitmap.CompressFormat.PNG, 100, it) }
        File(dir, "item.json").writeText(item.toJson("screenshot.png").toString(2))
        return dir
    }

    fun count(): Int = File(root, "capture").listFiles()?.count { File(it, "item.json").exists() } ?: 0
}
