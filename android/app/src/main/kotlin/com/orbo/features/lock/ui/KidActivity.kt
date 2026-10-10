package com.orbo.features.lock.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import android.util.Log
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.orbo.features.ask.AskApi
import com.orbo.features.guardian.GuardianApi
import com.orbo.features.handoff.HandoffApi
import com.orbo.features.lock.LockApi
import com.orbo.features.lock.platform.LockController
import com.orbo.features.lock.state.KidHomeViewModel
import com.orbo.features.lock.state.KidModeState
import com.orbo.features.overlay.OverlayApi
import com.orbo.shared.theme.OrboTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Kid mode host: immersive (no status bar, no settings). K1 with floating Orbo: tap → K3 (ask), hold 2 s → X1
 * (handoff). Launcher role and pinning come with SP2; until then opening an app leaves this screen.
 * FragmentActivity because X1 uses the system BiometricPrompt.
 */
@AndroidEntryPoint
class KidActivity : FragmentActivity() {
    @Inject lateinit var ask: AskApi
    @Inject lateinit var handoff: HandoffApi
    @Inject lateinit var overlay: OverlayApi
    @Inject lateinit var guardian: GuardianApi
    @Inject lateinit var lock: LockController
    @Inject lateinit var lockApi: com.orbo.features.lock.LockApi
    @Inject lateinit var kidMode: KidModeState
    @Inject lateinit var installedApps: com.orbo.shared.apps.InstalledApps
    @Inject lateinit var kidDevice: com.orbo.features.kiddevice.KidDeviceApi
    /** Amendment 003: the kid's own device runs always-on; the HOME role plus the guardian's block screen are the lock, not pinning. */
    private val kidDeviceMode: Boolean get() = intent.getBooleanExtra(com.orbo.features.kiddevice.EXTRA_KID_DEVICE, false)
    private var sessionId: String = ""
    private val viewModel: KidHomeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        // Draw under the camera cutout too; otherwise hidden bars leave a black band at the top (S10+ session 1).
        if (android.os.Build.VERSION.SDK_INT >= 30) window.attributes = window.attributes.apply { layoutInDisplayCutoutMode = android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES }
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        // Back never leaves kid mode (lock-escape row 3); the parent leaves through X1.
        onBackPressedDispatcher.addCallback(this) { Log.i("OrboLock", "back consumed") }
        val profileId = intent.getStringExtra(EXTRA_PROFILE_ID) ?: return finish()
        sessionId = intent.getStringExtra(EXTRA_SESSION_ID) ?: return finish()
        viewModel.load(profileId)
        kidMode.start(profileId, sessionId, intent.getStringExtra(EXTRA_NICKNAME).orEmpty())
        // K2 over other apps: tap → K3 here, hold → X1 through this activity (the unlock prompt needs one).
        overlay.start(
            this, profileId, sessionId, intent.getStringExtra(EXTRA_NICKNAME).orEmpty(),
            onTap = { lifecycleScope.launch { ask.ask(profileId, sessionId) } },
            onHoldComplete = {
                Log.i("OrboExit", "source: overlay hold")
                // Carry the session extras: if this activity is gone, the new instance must still reach the unlock (S10+ session 1).
                startActivity(lockApi.kidModeIntent(this, profileId, sessionId, intent.getStringExtra(EXTRA_NICKNAME).orEmpty()).putExtra(EXTRA_EXIT, true).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP))
            },
        )
        // M3 guardian: every screen change of an approved app goes through the brain. Lost protection → parent unlock.
        lifecycleScope.launch { guardian.start(profileId, sessionId, onProtectionLost = { runOnUiThread { Log.i("OrboExit", "source: protection lost"); requestExit() } }) }
        if (intent.getBooleanExtra(EXTRA_EXIT, false)) requestExit()
        setContent {
            OrboTheme {
                val state by viewModel.state.collectAsState()
                KidHomeScreen(state, onOpen = { app -> viewModel.launchIntent(app)?.let { Log.i("OrboLock", "open ${app.packageName} in pinned task"); startActivity(it) } }, onHold = viewModel::holdToHear)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (kidMode.active != null) protect()
    }

    /** SP2: DND + screen pinning, and the unpin watchdog for the whole session, also while an approved app is in front. */
    private fun protect() {
        if (kidDeviceMode) return
        lock.engage(this)
        lock.watchUnpin { reason ->
            Log.i("OrboExit", "source: unexpected unpin ($reason)")
            if (lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED)) requestExit()
            else startActivity(intent.putExtra(EXTRA_EXIT, true).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)) // an approved app is in front: come back first
        }
    }

    override fun onDestroy() {
        if (isFinishing) lock.stopWatching()
        super.onDestroy()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.getBooleanExtra(EXTRA_EXIT, false)) requestExit()
        // K4 "returns": the guardian sends the approved app here so it reopens inside the pinned task (LockApi.returnToKidTask).
        intent.getStringExtra(EXTRA_OPEN_APP)?.let { pkg ->
            installedApps.launchIntentInCallerTask(pkg)?.let { Log.i("OrboLock", "return to $pkg in pinned task"); startActivity(it) }
        }
    }

    /** X1: on success the exit flow ends the session, opens P9 and finishes this activity; the overlay stops here. */
    private fun requestExit() {
        if (kidDeviceMode) {
            // PIN, then the parent panel; the day session keeps running and Home still returns to K1.
            lifecycleScope.launch {
                if (kidDevice.confirmParentPin(this@KidActivity, getString(com.orbo.R.string.kd_pin_prompt_title), getString(com.orbo.R.string.kd_pin_enter))) {
                    Log.i("OrboExit", "kid device: parent panel")
                    startActivity(Intent(this@KidActivity, Class.forName("com.orbo.MainActivity")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP))
                }
            }
            return
        }
        lifecycleScope.launch {
            lock.release(this@KidActivity) // unpin first so the system unlock prompt is reachable
            if (handoff.requestExit(this@KidActivity, sessionId)) { guardian.stop(); overlay.stop(this@KidActivity); kidMode.end() }
            else if (kidMode.active != null) protect() // cancelled: the kid stays locked, watchdog re-armed
        }
    }

    companion object {
        const val EXTRA_PROFILE_ID = "profileId"
        const val EXTRA_SESSION_ID = "sessionId"
        const val EXTRA_NICKNAME = "nickname"
        const val EXTRA_EXIT = "exit"
        const val EXTRA_OPEN_APP = "openApp"
    }
}

class LockApiImpl @Inject constructor(private val lock: LockController, private val kidMode: KidModeState) : LockApi {
    override fun missingProtections(): Set<String> = lock.missing()

    override fun isHomeRoleHeld(): Boolean = lock.isHomeRoleHeld()
    override fun requestHomeRoleIntent(): Intent = lock.requestHomeRoleIntent()

    override fun returnToKidTask(context: Context, openPackage: String?) {
        val active = kidMode.active ?: return
        runCatching { context.startActivity(returnIntent(context, active, openPackage)) }
    }

    companion object {
        /** singleTask KidActivity + CLEAR_TOP: the offending app above it in the pinned task is finished, then K1 reopens [openPackage] same-task. */
        fun returnIntent(context: Context, active: KidModeState.Active, openPackage: String?): Intent =
            Intent(context, KidActivity::class.java)
                .putExtra(KidActivity.EXTRA_PROFILE_ID, active.profileId)
                .putExtra(KidActivity.EXTRA_SESSION_ID, active.sessionId)
                .putExtra(KidActivity.EXTRA_NICKNAME, active.nickname)
                .putExtra(KidActivity.EXTRA_OPEN_APP, openPackage)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
    }

    override fun kidModeIntent(context: Context, profileId: String, sessionId: String, nickname: String): Intent =
        Intent(context, KidActivity::class.java)
            .putExtra(KidActivity.EXTRA_PROFILE_ID, profileId)
            .putExtra(KidActivity.EXTRA_SESSION_ID, sessionId)
            .putExtra(KidActivity.EXTRA_NICKNAME, nickname)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK) // kid mode is the task root; no parent screen beneath it
}
