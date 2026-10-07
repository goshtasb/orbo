package com.orbo.features.guardian.state

import com.orbo.brain.Brain
import com.orbo.brain.Profile
import com.orbo.brain.Screen
import com.orbo.brain.Session
import com.orbo.features.overlay.OrboPrompt
import com.orbo.features.overlay.OverlayApi
import com.orbo.features.summary.SummaryApi
import com.orbo.shared.profile.AgeBand

/**
 * Guardian core (flows.md F2): one call per screen change. The brain decides; this records events-only and
 * tells the overlay what to show. Screen text lives only in the [Screen] passed in and is dropped when this
 * method returns (Invariant 3). Rule-layer only until SP1 wires a `Detector`.
 */
class ScreenObserver(
    private val brain: Brain,
    private val profile: Profile,
    private val band: AgeBand,
    private val sessionId: String,
    private val launcherPackage: String,
    private val systemWindows: Set<String> = emptySet(),
    private val overlay: OverlayApi,
    private val summaries: SummaryApi,
    private val appLabel: (String) -> String,
    private val returnToApp: (String?) -> Unit,
    private val now: () -> Long = System::currentTimeMillis,
) {
    private val session = Session()
    private val presenter = StepInPresenter(summaries)
    private var lastApprovedApp: String? = null
    private var currentApp: String? = null
    private var currentAppSince = 0L
    private var lastKey: Int? = null
    private var stepInShowing = false

    /** Package of the last approved app the kid used (where a step-in returns to). */
    val returnTarget: String? get() = lastApprovedApp

    /** Returns a fixed token `action/category` for the decision taken, or null when the screen was skipped (log evidence only). */
    suspend fun onScreen(app: String, text: String, url: String?): String? {
        if (app == launcherPackage) return null // Orbo's own windows (K1, overlay) are never scored
        if (app in systemWindows) return null // pinning dialog, shades, permission prompts: not apps (policy data `system_windows`)
        if (stepInShowing) return null // the scrim is up; the next decision happens on the returned-to screen
        val key = app.hashCode() * 31 + text.hashCode() + (url?.hashCode() ?: 0)
        if (key == lastKey) return null // identical content: no new decision (TYPE_WINDOW_CONTENT_CHANGED storms)
        lastKey = key
        trackAppTime(app)
        val screen = Screen(app, text, url)
        val decision = brain.decide(screen, profile, session.eventIndex, appLabel(lastApprovedApp ?: app))
        session.record(screen, decision) // counts and categories only
        val token = decision.action + "/" + (decision.category ?: "-")
        if (decision.action == "allow") { lastApprovedApp = app; return token }
        presenter.record(sessionId, decision, app)
        when (val prompt = presenter.promptFor(decision, band)) {
            is OrboPrompt.StepIn -> {
                stepInShowing = true
                overlay.present(prompt)
            }
            is OrboPrompt.Nudge -> overlay.present(prompt)
            null -> Unit
        }
        return token
    }

    /** Called by the overlay when the step-in ended ([OK] or auto-return): back to the last approved app. */
    fun onStepInDone() {
        stepInShowing = false
        lastKey = null
        returnToApp(lastApprovedApp)
    }

    /** Flushes the current app's time (session end, app switch). */
    suspend fun flushAppTime() {
        val app = currentApp ?: return
        val spent = now() - currentAppSince
        if (spent > 0) summaries.addAppTime(sessionId, app, spent)
        currentAppSince = now()
    }

    private suspend fun trackAppTime(app: String) {
        if (app == currentApp) return
        flushAppTime()
        currentApp = app
        currentAppSince = now()
    }
}
