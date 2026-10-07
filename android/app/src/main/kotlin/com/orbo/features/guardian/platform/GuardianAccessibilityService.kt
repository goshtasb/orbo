package com.orbo.features.guardian.platform

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.orbo.features.guardian.state.GuardianController
import com.orbo.features.guardian.state.NodeView
import com.orbo.features.guardian.state.collectText
import com.orbo.features.guardian.state.findUrl
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Reads only what the guardian needs (window content, package) and passes it in memory to the controller,
 * which drops it after the decision (S-05 §3, S-06 §1). Performs no gestures. Losing the binding while Orbo mode
 * runs is a protection loss → fail closed.
 */
@AndroidEntryPoint
class GuardianAccessibilityService : AccessibilityService() {
    @Inject lateinit var controller: GuardianController

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (!controller.isActive) return
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED && event.eventType != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED) return
        val root = rootInActiveWindow ?: return
        val app = root.packageName?.toString() ?: event.packageName?.toString() ?: return
        val view = NodeInfoView(root)
        controller.onScreen(app, collectText(view), findUrl(view)) // text is not retained here
    }

    override fun onInterrupt() = controller.onProtectionLost()

    override fun onUnbind(intent: android.content.Intent?): Boolean {
        controller.onProtectionLost()
        return super.onUnbind(intent)
    }

    companion object {
        fun isEnabled(context: Context): Boolean {
            val enabled = Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES).orEmpty()
            val me = ComponentName(context, GuardianAccessibilityService::class.java).flattenToString()
            return enabled.split(':').any { it.equals(me, ignoreCase = true) || it.equals(ComponentName(context, GuardianAccessibilityService::class.java).flattenToShortString(), true) }
        }
    }
}

private class NodeInfoView(private val node: AccessibilityNodeInfo) : NodeView {
    override val text: CharSequence? get() = node.text
    override val contentDescription: CharSequence? get() = node.contentDescription
    override val className: CharSequence? get() = node.className
    override val viewIdResourceName: String? get() = node.viewIdResourceName
    override val isVisibleToUser: Boolean get() = node.isVisibleToUser
    override val childCount: Int get() = node.childCount
    override fun child(index: Int): NodeView? = node.getChild(index)?.let(::NodeInfoView)
}
