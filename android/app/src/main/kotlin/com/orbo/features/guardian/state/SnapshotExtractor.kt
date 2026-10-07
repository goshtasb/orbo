package com.orbo.features.guardian.state

/** Minimal view of an accessibility node so the walk is unit-testable without AccessibilityNodeInfo. */
interface NodeView {
    val text: CharSequence?
    val contentDescription: CharSequence?
    val className: CharSequence?
    val viewIdResourceName: String?
    val isVisibleToUser: Boolean
    val childCount: Int
    fun child(index: Int): NodeView?

    /** Screen bounds (left, top, right, bottom) in px, when the source knows them. */
    val boundsInScreen: IntArray? get() = null
}

/** Text budget per snapshot: the brain truncates at 4,000 code units anyway (brain-algorithm.md §1). */
const val MAX_SNAPSHOT_CHARS = 4_000

private val URL_FIELD_IDS = listOf("url_bar", "url_field", "url", "address_bar", "location_bar", "mozac_browser_toolbar_url_view")

/** Depth-first visible text + content descriptions, space-joined, bounded. Nothing is kept after the return. */
fun collectText(root: NodeView?, max: Int = MAX_SNAPSHOT_CHARS): String {
    val out = StringBuilder()
    fun walk(node: NodeView?, depth: Int) {
        if (node == null || out.length >= max || depth > 60) return
        if (node.isVisibleToUser) {
            for (piece in listOf(node.text, node.contentDescription)) {
                val s = piece?.toString()?.trim().orEmpty()
                if (s.isNotEmpty()) { if (out.isNotEmpty()) out.append(' '); out.append(s) }
            }
        }
        for (i in 0 until node.childCount) walk(node.child(i), depth + 1)
    }
    walk(root, 0)
    return if (out.length > max) out.substring(0, max) else out.toString()
}

/** Browser address bar text (by well-known view ids, else an edit field holding a host). Null when none. */
fun findUrl(root: NodeView?): String? {
    var found: String? = null
    fun walk(node: NodeView?, depth: Int) {
        if (node == null || found != null || depth > 60) return
        val id = node.viewIdResourceName?.substringAfter('/').orEmpty()
        val text = node.text?.toString()?.trim().orEmpty()
        if (text.isNotEmpty() && (id in URL_FIELD_IDS || (node.className?.toString()?.endsWith("EditText") == true && looksLikeUrl(text)))) {
            found = if (text.contains("://")) text else "https://$text"
            return
        }
        for (i in 0 until node.childCount) walk(node.child(i), depth + 1)
    }
    walk(root, 0)
    return found
}

private fun looksLikeUrl(s: String): Boolean = s.contains("://") || Regex("^[a-z0-9-]+(\\.[a-z0-9-]+)+(/.*)?$", RegexOption.IGNORE_CASE).matches(s)
