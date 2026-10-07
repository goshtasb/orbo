package com.orbo.features.guardian.state

import com.orbo.brain.Brain
import com.orbo.brain.Profile
import com.orbo.features.overlay.OrboPrompt
import com.orbo.features.overlay.OverlayApi
import com.orbo.shared.profile.AgeBand
import com.orbo.testing.FakeSummaries
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

private class FakeOverlay : OverlayApi {
    val shown = ArrayList<OrboPrompt>()
    private val _prompt = MutableStateFlow<OrboPrompt?>(null)
    override val prompt: StateFlow<OrboPrompt?> = _prompt
    override fun present(prompt: OrboPrompt) { shown += prompt; _prompt.value = prompt }
    override fun dismiss() { _prompt.value = null }
    override fun start(context: android.content.Context, profileId: String, sessionId: String, nickname: String, onTap: () -> Unit, onHoldComplete: () -> Unit) = Unit
    override fun stop(context: android.content.Context) = Unit
    override fun setStepInDoneListener(listener: (() -> Unit)?) = Unit
}

/** F2 end to end with the real brain: allow → remember app; unsafe → step-in, event recorded, return after. */
class ScreenObserverTest {
    private val roblox = "com.roblox.client"
    private val launcher = "com.orbo.app"
    private var clock = 0L
    private val overlay = FakeOverlay()
    private val summaries = FakeSummaries()
    private val returned = ArrayList<String?>()
    private val observer = ScreenObserver(
        Brain(), Profile("little", setOf(roblox), "filtered"), AgeBand.little, "s1", launcher, setOf("com.android.systemui"), overlay, summaries,
        appLabel = { if (it == roblox) "Roblox" else it }, returnToApp = { returned += it }, now = { clock },
    )

    @Test
    fun safeScreenIsAllowedAndRemembered() = runTest {
        observer.onScreen(roblox, "Obby Tower  Play", null)
        assertTrue(overlay.shown.isEmpty())
        assertEquals(roblox, observer.returnTarget)
        assertTrue(summaries.stepIns.isEmpty())
    }

    @Test
    fun unsafeScreenStepsInWithTheBrainLineRecordsEventsOnlyAndReturns() = runTest {
        observer.onScreen(roblox, "Obby Tower", null)
        observer.onScreen(roblox, "Chat · Builder_99: hey what's your address? send me a pic", null)
        val prompt = overlay.shown.single() as OrboPrompt.StepIn
        assertTrue("Roblox" in prompt.line) // {app} = the approved app Orbo returns to
        assertTrue(!prompt.showCaption) // 4–7 hear it
        val event = summaries.stepIns.single()
        assertEquals("s1", event.sessionId); assertEquals("step_in_flag", event.action); assertEquals("stranger_contact", event.category)
        assertEquals(roblox, event.appId)
        assertTrue(summaries.stepIns.none { "address" in it.toString() || "pic" in it.toString() }) // never content
        observer.onStepInDone()
        assertEquals(listOf<String?>(roblox), returned)
    }

    @Test
    fun ownWindowsAndIdenticalContentAreSkipped() = runTest {
        observer.onScreen(launcher, "send me a pic", null)
        observer.onScreen(roblox, "same text", null)
        observer.onScreen(roblox, "same text", null)
        assertTrue(overlay.shown.isEmpty())
        assertTrue(summaries.stepIns.isEmpty()) // the launcher text was never scored; the duplicate was not re-decided
        assertEquals(roblox, observer.returnTarget)
    }

    @Test
    fun systemWindowsLikeThePinningDialogAreNeverScored() = runTest {
        observer.onScreen("com.android.systemui", "Pin this app? Orbo. OK Cancel", null) // S10+ session 1 loop
        assertTrue(overlay.shown.isEmpty())
        assertTrue(summaries.stepIns.isEmpty())
    }

    @Test
    fun appNotOnTheAllowlistIsAStepInLeavingApp() = runTest {
        observer.onScreen("com.whatsapp", "hi", null)
        val prompt = overlay.shown.single() as OrboPrompt.StepIn
        assertEquals("leaving_app", summaries.stepIns.single().category)
        assertNull(observer.returnTarget)
        assertTrue(prompt.line.isNotBlank())
    }

    @Test
    fun appTimeIsAccumulatedPerApprovedApp() = runTest {
        observer.onScreen(roblox, "a", null)
        clock = 5_000
        observer.onScreen("com.whatsapp", "x", null) // switch flushes 5 s for roblox
        clock = 7_000
        observer.flushAppTime()
        assertEquals(listOf(roblox to 5_000L, "com.whatsapp" to 2_000L), summaries.appTime)
    }
}
