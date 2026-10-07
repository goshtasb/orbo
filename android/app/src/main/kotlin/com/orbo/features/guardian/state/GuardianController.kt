package com.orbo.features.guardian.state

import android.content.Context
import android.provider.Settings
import android.util.Log
import com.orbo.brain.Brain
import com.orbo.features.guardian.GuardianApi
import com.orbo.features.guardian.platform.GuardianAccessibilityService
import com.orbo.features.guardian.platform.ReturnToApp
import com.orbo.features.overlay.OverlayApi
import com.orbo.features.summary.SummaryApi
import com.orbo.shared.apps.InstalledApps
import com.orbo.shared.brain.toBrainProfile
import com.orbo.shared.profile.ProfileRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

/** Owns the active [ScreenObserver]; the accessibility service feeds it, kid mode starts and stops it. */
@Singleton
class GuardianController @Inject constructor(
    @ApplicationContext private val context: Context,
    private val brain: Brain,
    private val profiles: ProfileRepository,
    private val overlay: OverlayApi,
    private val summaries: SummaryApi,
    private val installedApps: InstalledApps,
    private val returnToApp: ReturnToApp,
) : GuardianApi {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val lock = Mutex()
    @Volatile private var observer: ScreenObserver? = null
    @Volatile private var onProtectionLost: (() -> Unit)? = null
    val isActive: Boolean get() = observer != null

    override suspend fun start(profileId: String, sessionId: String, onProtectionLost: () -> Unit) {
        val profile = profiles.current().profiles.firstOrNull { it.id == profileId } ?: return
        val launcher = context.packageName // app id = the brain's launcher id (R7, BrainBindingTest)
        this.onProtectionLost = onProtectionLost
        observer = ScreenObserver(
            brain, profile.toBrainProfile(), profile.ageBand, sessionId, launcher, brain.policy.systemWindows, overlay, summaries,
            appLabel = installedApps::label, returnToApp = { pkg -> returnToApp.go(pkg) },
        )
        overlay.setStepInDoneListener { observer?.onStepInDone() }
    }

    override fun stop() {
        val current = observer ?: return
        observer = null
        overlay.setStepInDoneListener(null)
        scope.launch { lock.withLock { current.flushAppTime() } }
    }

    override fun missingProtections(context: Context): Set<String> = buildSet {
        if (!GuardianAccessibilityService.isEnabled(context)) add("accessibility")
        if (!Settings.canDrawOverlays(context)) add("overlay")
    }

    /** Called by the service for every screen change; serialized so decisions stay in event order. */
    fun onScreen(app: String, text: String, url: String?) {
        val current = observer ?: return
        val received = android.os.SystemClock.elapsedRealtime()
        scope.launch {
            lock.withLock {
                // Evidence for the 1.5 s step-in budget: app id, decision token and latency only; never screen text (Invariant 3).
                current.onScreen(app, text, url)?.let { Log.i("OrboGuardian", "decision $it app=$app in ${android.os.SystemClock.elapsedRealtime() - received} ms") }
            }
        }
    }

    /** The service was unbound or destroyed while Orbo mode runs: fail closed (S-05 §2). [reason] is a fixed token. */
    fun onProtectionLost(reason: String) {
        if (observer == null) return
        Log.i("OrboGuardian", "protection lost: $reason")
        stop()
        onProtectionLost?.invoke()
    }
}
