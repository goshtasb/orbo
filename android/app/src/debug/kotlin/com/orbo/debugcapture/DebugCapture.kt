package com.orbo.debugcapture

import android.content.Context
import android.content.Intent
import android.graphics.Rect
import com.orbo.brain.Brain
import com.orbo.brain.Profile
import com.orbo.brain.Screen
import com.orbo.features.guardian.platform.GuardianAccessibilityService
import com.orbo.features.guardian.state.NodeView
import com.orbo.features.guardian.state.collectText
import com.orbo.features.guardian.state.findUrl
import com.orbo.features.guardian.state.GuardianController
import java.time.LocalDate

/**
 * DEBUG ONLY (docs/ml/data-pipeline.md §9): adult testers capture real app screens for the datasets.
 * Order: refuse (Orbo mode on, own app, no service, no tester id) → screenshot + tree → redact faces, handles, names
 * → black out image regions when the brain says `adult` → preview for the tester's confirmation → save encrypted.
 * Raw pixels never leave this function unredacted; nothing is written before the tester confirms.
 */
class DebugCapture(private val context: Context, private val guardian: GuardianController, private val brain: Brain, private val prefs: CapturePrefs) {

    fun capture(onResult: (String) -> Unit) {
        val service = GuardianAccessibilityService.instance
        val root = service?.currentRoot()
        val app = root?.let { packageOf(it) }
        CaptureGuard.refusalReason(guardian.isActive, app, context.packageName, service != null, prefs.testerId)?.let {
            return onResult("refused: $it")
        }
        val nodes = ArrayList<CaptureNode>()
        collectNodes(root, nodes)
        val text = collectText(root)
        val url = findUrl(root)
        service?.screenshot { bitmap ->
            if (bitmap == null) return@screenshot onResult("failed: no screenshot (API 30+ and canTakeScreenshot required)")
            val names = prefs.names
            val regions = faceRegions(bitmap) + personalRegions(nodes, names)
            regions.forEach { pixelate(bitmap, it.rect) }
            val adult = isAdultScreen(app.orEmpty(), text, url)
            val images = if (adult) imageRegions(nodes).ifEmpty { listOf(Region(Rect(0, 0, bitmap.width, bitmap.height), "images")) } else emptyList()
            images.forEach { blackout(bitmap, it.rect) }
            val item = CaptureItem("scr-" + java.util.UUID.randomUUID().toString().take(8), app.orEmpty(), redactText(text, names), url,
                prefs.testerId, LocalDate.now(), (regions + images).map { it.kind }.distinct(), adult)
            PendingCapture.offer(item, bitmap)
            context.startActivity(Intent(context, CapturePreviewActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            onResult("preview: confirm or discard")
        }
    }

    /** The brain's own verdict decides the blackout; no threshold is duplicated here (Invariant 1). */
    private fun isAdultScreen(app: String, text: String, url: String?): Boolean {
        val d = brain.decide(Screen(app, text, url), Profile("little", setOf(app), "filtered"))
        return d.category == "adult" || d.rules.any { it.startsWith("adult.") }
    }

    private fun packageOf(root: NodeView): String? = (root as? PackageAware)?.packageName
        ?: GuardianAccessibilityService.instance?.rootInActiveWindow?.packageName?.toString()

    private fun collectNodes(node: NodeView?, out: MutableList<CaptureNode>, depth: Int = 0) {
        if (node == null || depth > 60) return
        val text = listOfNotNull(node.text, node.contentDescription).joinToString(" ").trim()
        val b = node.boundsInScreen
        if (node.isVisibleToUser && (text.isNotEmpty() || b != null)) {
            out += CaptureNode(text, node.className?.toString().orEmpty(), b?.let { Rect(it[0], it[1], it[2], it[3]) })
        }
        for (i in 0 until node.childCount) collectNodes(node.child(i), out, depth + 1)
    }
}

interface PackageAware { val packageName: String? }

/** Tester id and the names to redact, entered in the debug Capture screen. Never kid data. */
class CapturePrefs(context: Context) {
    private val sp = context.getSharedPreferences("debug_capture", Context.MODE_PRIVATE)
    var testerId: String
        get() = sp.getString("tester", "").orEmpty()
        set(v) = sp.edit().putString("tester", v.trim()).apply()
    var names: List<String>
        get() = sp.getString("names", "").orEmpty().split(',').map { it.trim() }.filter { it.isNotEmpty() }
        set(v) = sp.edit().putString("names", v.joinToString(",")).apply()
}
