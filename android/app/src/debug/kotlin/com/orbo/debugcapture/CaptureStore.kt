package com.orbo.debugcapture

import android.graphics.Bitmap
import com.orbo.shared.store.BlobCipher
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

/** One captured item, saved as docs/ml/data-pipeline.md §4 (label and band are filled by human labelers later). */
data class CaptureItem(
    val id: String, val app: String, val text: String, val url: String?,
    val testerId: String, val date: LocalDate, val redactions: List<String>, val adultBlackout: Boolean,
    val capturedAtEpochMs: Long = System.currentTimeMillis(),
) {
    fun toJson(imageName: String): JSONObject = JSONObject()
        .put("id", id).put("set", "screens-v1-raw").put("app", app).put("band", JSONObject.NULL)
        .put("image", imageName).put("text", text).put("url", url ?: JSONObject.NULL)
        .put("label", JSONObject.NULL).put("action_expected", JSONObject.NULL)
        .put("labels_raw", JSONArray()).put("hard_negative", false).put("injection", false)
        .put("source", "capture:$testerId:$date").put("redactions", JSONArray(redactions))
        .put("adult_images_blacked_out", adultBlackout).put("captured_at", Instant.ofEpochMilli(capturedAtEpochMs).toString())
        .put("tester_confirmed_no_third_parties", true).put("license", "own-capture")
}

/**
 * Captures rest encrypted with the ADR-010 Keystore cipher (`files/capture/<id>/`, `.enc` files) until a deliberate
 * export by the tester, which decrypts into `files/export/<timestamp>/` with a manifest.
 */
class CaptureStore(private val root: File, private val cipher: BlobCipher) {
    fun newId(): String = "scr-" + UUID.randomUUID().toString().take(8)

    fun save(item: CaptureItem, redacted: Bitmap): File {
        val dir = File(root, "capture/${item.id}").apply { mkdirs() }
        val png = ByteArrayOutputStream().also { redacted.compress(Bitmap.CompressFormat.PNG, 100, it) }.toByteArray()
        File(dir, "screenshot.png.enc").writeBytes(cipher.encrypt(png))
        File(dir, "item.json.enc").writeBytes(cipher.encrypt(item.toJson("screenshot.png").toString(2).encodeToByteArray()))
        return dir
    }

    fun count(): Int = itemDirs().size

    /**
     * Decrypts this tester's items into a new export folder and writes `manifest.json`
     * (source, app id, tester, redactions, timestamp per item). Returns null when [testerId] is blank.
     */
    fun export(testerId: String): File? {
        if (testerId.isBlank()) return null
        val out = File(root, "export/${System.currentTimeMillis()}").apply { mkdirs() }
        val manifest = JSONArray()
        for (dir in itemDirs()) {
            val json = JSONObject(cipher.decrypt(File(dir, "item.json.enc").readBytes()).decodeToString())
            if (json.getString("source").split(":").getOrNull(1) != testerId.trim()) continue
            val target = File(out, dir.name).apply { mkdirs() }
            File(target, "screenshot.png").writeBytes(cipher.decrypt(File(dir, "screenshot.png.enc").readBytes()))
            File(target, "item.json").writeText(json.toString(2))
            manifest.put(JSONObject().put("id", json.getString("id")).put("source", json.getString("source")).put("app", json.getString("app"))
                .put("tester", testerId.trim()).put("redactions", json.getJSONArray("redactions")).put("captured_at", json.getString("captured_at")))
        }
        File(out, "manifest.json").writeText(JSONObject().put("exported_at", Instant.now().toString()).put("tester", testerId.trim()).put("items", manifest).toString(2))
        return out
    }

    fun deleteAll() {
        File(root, "capture").deleteRecursively()
        File(root, "export").deleteRecursively()
    }

    private fun itemDirs(): List<File> = File(root, "capture").listFiles()?.filter { File(it, "item.json.enc").exists() }.orEmpty().sortedBy { it.name }
}
