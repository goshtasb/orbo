package com.orbo.features.overlay.platform

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import com.orbo.R
import com.orbo.features.ask.AskApi
import com.orbo.features.overlay.state.OverlayController
import com.orbo.features.overlay.ui.FloatingBounds
import com.orbo.features.overlay.ui.OverlayRoot
import com.orbo.shared.theme.OrboTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * K2 window host: one TYPE_APPLICATION_OVERLAY window with floating Orbo (+ bubble); while a step-in shows, the
 * window grows to the full screen so the scrim and [OK] receive touches. Foreground service so Orbo mode is
 * visible at all times (Invariant 5): the notification is the approved K6 line. NOT yet verified on a device.
 */
@AndroidEntryPoint
class OrboOverlayService : Service() {
    @Inject lateinit var controller: OverlayController
    @Inject lateinit var ask: AskApi
    private val owner = OverlayLifecycleOwner()
    private var view: ComposeView? = null
    private lateinit var params: WindowManager.LayoutParams
    private val wm: WindowManager get() = getSystemService(WINDOW_SERVICE) as WindowManager

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!Settings.canDrawOverlays(this)) { stopSelf(); return START_NOT_STICKY } // fail closed: no silent overlay-less mode
        goForeground(NOTIFICATION_ID, notification(intent?.getStringExtra(EXTRA_NICKNAME).orEmpty()))
        if (view == null) addWindow(intent?.getStringExtra(EXTRA_PROFILE_ID).orEmpty(), intent?.getStringExtra(EXTRA_SESSION_ID).orEmpty())
        return START_STICKY
    }

    private fun addWindow(profileId: String, sessionId: String) {
        val density = resources.displayMetrics.density
        val metrics = wm.currentWindowMetrics.bounds
        val bounds = FloatingBounds(metrics.width() / density, metrics.height() / density)
        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply { gravity = Gravity.TOP or Gravity.START }
        val compose = ComposeView(this).apply {
            owner.attach(this)
            setContent {
                OrboTheme {
                    OverlayRoot(controller, ask, bounds, profileId, sessionId, onMove = { xDp, yDp, fullScreen ->
                        params.x = if (fullScreen) 0 else (xDp * density).toInt()
                        params.y = if (fullScreen) 0 else (yDp * density).toInt()
                        val size = if (fullScreen) WindowManager.LayoutParams.MATCH_PARENT else WindowManager.LayoutParams.WRAP_CONTENT
                        params.width = size; params.height = size
                        runCatching { wm.updateViewLayout(this, params) }
                    })
                }
            }
        }
        wm.addView(compose, params)
        view = compose
    }

    override fun onDestroy() {
        view?.let { runCatching { wm.removeView(it) } }
        view = null
        owner.destroy()
        super.onDestroy()
    }

    private fun notification(nickname: String): Notification {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(CHANNEL, getString(R.string.app_name), NotificationManager.IMPORTANCE_LOW))
        return Notification.Builder(this, CHANNEL)
            .setContentTitle(getString(R.string.k6_notice, nickname))
            .setSmallIcon(android.R.drawable.ic_lock_idle_lock) // notification icon is Round 2 (design/README.md)
            .setOngoing(true)
            .build()
    }

    private fun goForeground(id: Int, notification: Notification) {
        if (Build.VERSION.SDK_INT >= 34) startForeground(id, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        else startForeground(id, notification)
    }

    companion object {
        const val EXTRA_PROFILE_ID = "profileId"
        const val EXTRA_SESSION_ID = "sessionId"
        const val EXTRA_NICKNAME = "nickname"
        private const val CHANNEL = "orbo_mode"
        private const val NOTIFICATION_ID = 1

        fun start(context: Context, profileId: String, sessionId: String, nickname: String) {
            val intent = Intent(context, OrboOverlayService::class.java)
                .putExtra(EXTRA_PROFILE_ID, profileId).putExtra(EXTRA_SESSION_ID, sessionId).putExtra(EXTRA_NICKNAME, nickname)
            context.startForegroundService(intent)
        }

        fun stop(context: Context) = context.stopService(Intent(context, OrboOverlayService::class.java))
    }
}
