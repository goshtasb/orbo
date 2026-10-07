package com.orbo.debugcapture

import android.graphics.Bitmap

/**
 * The one redacted capture waiting for the tester's confirmation, in RAM only. Saved only through [confirm];
 * [discard] (or the preview closing) drops it. Nothing reaches disk before confirmation.
 */
object PendingCapture {
    @Volatile private var bitmap: Bitmap? = null
    @Volatile private var item: CaptureItem? = null

    @Synchronized fun offer(newItem: CaptureItem, redacted: Bitmap) { discard(); item = newItem; bitmap = redacted }
    @Synchronized fun peek(): Pair<CaptureItem, Bitmap>? = item?.let { i -> bitmap?.let { i to it } }

    /** Tester confirmed "no real third-party users or their messages are visible": save, then forget. */
    @Synchronized fun confirm(store: CaptureStore): String? {
        val (i, b) = peek() ?: return null
        val dir = store.save(i, b)
        discard()
        return "saved ${i.id} (${store.count()} total) → ${dir.path}"
    }

    @Synchronized fun discard() { bitmap?.recycle(); bitmap = null; item = null }
}
