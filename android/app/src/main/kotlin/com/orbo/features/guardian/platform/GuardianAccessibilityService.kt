package com.orbo.features.guardian.platform

import android.accessibilityservice.AccessibilityService
import android.graphics.Bitmap
import android.graphics.Rect
import android.os.Build
import android.util.Log
import android.view.Display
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

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        Log.i(TAG, "connected")
    }

    override fun onDestroy() {
        if (instance === this) instance = null
        Log.i(TAG, "destroyed")
        controller.onProtectionLost("service_destroyed")
        super.onDestroy()
    }

    /** Current window root for callers outside the event loop (debug capture tool). */
    fun currentRoot(): NodeView? = rootInActiveWindow?.let(::NodeInfoView)

    /** Screenshot of the default display (API 30+), or null. Used by the debug capture tool and later the vision model. */
    fun screenshot(callback: (Bitmap?) -> Unit) {
        if (Build.VERSION.SDK_INT < 30) return callback(null)
        takeScreenshot(Display.DEFAULT_DISPLAY, mainExecutor, object : TakeScreenshotCallback {
            override fun onSuccess(result: ScreenshotResult) {
                val hw = result.hardwareBuffer
                val bitmap = Bitmap.wrapHardwareBuffer(hw, result.colorSpace)?.copy(Bitmap.Config.ARGB_8888, true)
                hw.close()
                callback(bitmap)
            }
            override fun onFailure(errorCode: Int) = callback(null)
        })
    }

    /**
     * The system calls this to interrupt *feedback* (announcements, toasts, touch exploration), not when the service
     * stops. S10+ session 1: it fired on an ordinary app launch and ended the session. Protection loss is detected by
     * onUnbind / onDestroy and by the controller's liveness check instead.
     */
    override fun onInterrupt() { Log.i(TAG, "interrupt (ignored)") }

    override fun onUnbind(intent: android.content.Intent?): Boolean {
        Log.i(TAG, "unbind")
        controller.onProtectionLost("service_unbound")
        return super.onUnbind(intent)
    }

    companion object {
        private const val TAG = "OrboGuardian"

        /** The bound service, while connected. Null means the protection is not running. */
        @Volatile var instance: GuardianAccessibilityService? = null
            private set

        fun isEnabled(context: Context): Boolean {
            val enabled = Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES).orEmpty()
            val me = ComponentName(context, GuardianAccessibilityService::class.java).flattenToString()
            return enabled.split(':').any { it.equals(me, ignoreCase = true) || it.equals(ComponentName(context, GuardianAccessibilityService::class.java).flattenToShortString(), true) }
        }
    }
}

internal class NodeInfoView(private val node: AccessibilityNodeInfo) : NodeView {
    override val boundsInScreen: IntArray get() = Rect().also { node.getBoundsInScreen(it) }.let { intArrayOf(it.left, it.top, it.right, it.bottom) }
    override val text: CharSequence? get() = node.text
    override val contentDescription: CharSequence? get() = node.contentDescription
    override val className: CharSequence? get() = node.className
    override val viewIdResourceName: String? get() = node.viewIdResourceName
    override val isVisibleToUser: Boolean get() = node.isVisibleToUser
    override val childCount: Int get() = node.childCount
    override fun child(index: Int): NodeView? = node.getChild(index)?.let(::NodeInfoView)
}
