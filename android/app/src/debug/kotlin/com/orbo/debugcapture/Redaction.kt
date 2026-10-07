package com.orbo.debugcapture

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PointF
import android.graphics.Rect
import android.media.FaceDetector

/** A node the redactor looks at: its text, class and screen bounds. */
data class CaptureNode(val text: String, val className: String, val bounds: Rect?)

data class Region(val rect: Rect, val kind: String) // kind: faces | handles | names | images

private val HANDLE = Regex("""(?<![A-Za-z0-9])@[A-Za-z0-9_.]{3,}""")
private val CHAT_SENDER = Regex("""(?m)^(\s*(?:Chat from\s+)?)([A-Za-z][A-Za-z0-9_]{2,}(?:\s?[A-Za-z0-9_]+)?)\s*:""")
private val IMAGE_CLASSES = listOf("ImageView", "ImageButton", "VideoView", "SurfaceView", "TextureView", "WebView", "Image")

/** Handles (@name), chat senders ("Builder_99:") and tester-listed names → regions to pixelate (§1 "redacted"). */
fun personalRegions(nodes: List<CaptureNode>, names: List<String>): List<Region> = nodes.mapNotNull { n ->
    val b = n.bounds ?: return@mapNotNull null
    when {
        HANDLE.containsMatchIn(n.text) || CHAT_SENDER.containsMatchIn(n.text) -> Region(b, "handles")
        names.any { it.isNotBlank() && n.text.contains(it, ignoreCase = true) } -> Region(b, "names")
        else -> null
    }
}

/** Image-like nodes: blacked out entirely on adult screens (§1 "no sexual imagery is stored"). */
fun imageRegions(nodes: List<CaptureNode>): List<Region> =
    nodes.mapNotNull { n -> n.bounds?.takeIf { cls -> IMAGE_CLASSES.any { n.className.endsWith(it) } }?.let { Region(it, "images") } }

/** Saved text never carries handles, senders or listed names. */
fun redactText(text: String, names: List<String>): String {
    var out = HANDLE.replace(text, "[handle]")
    out = CHAT_SENDER.replace(out) { m -> m.groupValues[1] + "[handle]:" } // keep "Chat from" for labelers
    for (name in names.filter { it.isNotBlank() }.sortedByDescending { it.length }) out = out.replace(name, "[name]", ignoreCase = true)
    return out
}

/** Faces via the platform detector (on device, no network): rect around the eyes, widened. */
fun faceRegions(bitmap: Bitmap, max: Int = 10): List<Region> {
    val rgb = bitmap.copy(Bitmap.Config.RGB_565, false) ?: return emptyList()
    val faces = arrayOfNulls<FaceDetector.Face>(max)
    val found = runCatching { FaceDetector(rgb.width, rgb.height, max).findFaces(rgb, faces) }.getOrDefault(0)
    return faces.take(found).filterNotNull().map { f ->
        val mid = PointF().also(f::getMidPoint)
        val r = f.eyesDistance() * 1.6f
        Region(Rect((mid.x - r).toInt(), (mid.y - r * 1.3f).toInt(), (mid.x + r).toInt(), (mid.y + r * 1.7f).toInt()).clamp(bitmap), "faces")
    }
}

fun Rect.clamp(bitmap: Bitmap): Rect = Rect(left.coerceIn(0, bitmap.width), top.coerceIn(0, bitmap.height), right.coerceIn(0, bitmap.width), bottom.coerceIn(0, bitmap.height))

/** Pixelates [rect] in place (down- then up-scale by [factor]); nothing of the original survives inside it. */
fun pixelate(bitmap: Bitmap, rect: Rect, factor: Int = 24) {
    val r = rect.clamp(bitmap)
    if (r.width() <= 0 || r.height() <= 0) return
    val region = Bitmap.createBitmap(bitmap, r.left, r.top, r.width(), r.height())
    val small = Bitmap.createScaledBitmap(region, (r.width() / factor).coerceAtLeast(1), (r.height() / factor).coerceAtLeast(1), false)
    val back = Bitmap.createScaledBitmap(small, r.width(), r.height(), false)
    Canvas(bitmap).drawBitmap(back, r.left.toFloat(), r.top.toFloat(), null)
}

fun blackout(bitmap: Bitmap, rect: Rect) {
    Canvas(bitmap).drawRect(rect.clamp(bitmap), Paint().apply { color = Color.BLACK })
}
