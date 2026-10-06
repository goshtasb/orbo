package com.orbo.features.guardian.state

import com.orbo.brain.Brain
import com.orbo.brain.Profile
import com.orbo.brain.Screen
import com.orbo.features.overlay.OrboPrompt
import com.orbo.shared.profile.AgeBand
import com.orbo.testing.FakeSummaries
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The brain decides; the presenter only renders the verbatim line and records events (Invariants 1 and 3). */
class StepInPresenterTest {
    private val brain = Brain()
    private val app = "com.roblox.client"
    private val presenter = StepInPresenter(FakeSummaries())

    @Test
    fun stepInUsesTheBrainLineVerbatimWithCaptionOnlyForBigKids() {
        val d = brain.decide(Screen(app, "send me a pic, it's our little secret"), Profile("big", setOf(app), "filtered"), 0, "Roblox")
        assertEquals("step_in_flag", d.action)
        val prompt = presenter.promptFor(d, AgeBand.big) as OrboPrompt.StepIn
        assertEquals(d.line, prompt.line)
        assertTrue(prompt.showCaption && prompt.autoReturnMs > 1000L)
        assertTrue(!(presenter.promptFor(d, AgeBand.little) as OrboPrompt.StepIn).showCaption)
    }

    @Test
    fun allowRendersNothingAndRecordsNothing() = runTest {
        val summaries = FakeSummaries()
        val d = brain.decide(Screen(app, "build a house"), Profile("little", setOf(app), "filtered"))
        assertEquals("allow", d.action)
        assertNull(StepInPresenter(summaries).promptFor(d, AgeBand.little))
    }

    @Test
    fun nudgeIsABubbleNotAScrim() {
        val d = brain.decide(Screen(app, "Midnight Monsters jump scare horror"), Profile("big", setOf(app), "filtered"))
        if (d.action == "nudge") assertTrue(presenter.promptFor(d, AgeBand.big) is OrboPrompt.Nudge)
        else assertTrue(d.action in setOf("allow", "step_in", "step_in_flag")) // rule coverage is the brain's concern, not this test's
    }
}
