package com.orbo.features.summary.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.orbo.features.summary.SessionRecord
import com.orbo.features.summary.StepInEvent
import com.orbo.features.summary.state.SummaryUiState
import com.orbo.shared.theme.OrboTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
class SummaryScreenTest {
    @get:Rule val rule = createComposeRule()

    private val now = System.currentTimeMillis()
    private val serious = StepInEvent("e1", now - 20 * 60_000L, "step_in_flag", "stranger_contact", "com.roblox.client")
    private val nudge = StepInEvent("e2", now - 5 * 60_000L, "nudge", "scary", "com.yt.kids")
    private fun state(vararg events: StepInEvent, feedback: String? = null) = SummaryUiState(
        SessionRecord("s1", "maya", now - 38 * 60_000L, now, emptyMap(), "1.1.2", "parent_exit",
            events.map { if (it.id == "e2") it.copy(feedback = feedback) else it }),
        "Maya",
    )

    @Test
    fun seriousEventsShowTheBadgeAndNoFeedbackButtons() {
        rule.setContent { OrboTheme { SummaryScreen(state(serious), { "Roblox" }, {}, { _, _ -> }) } }
        rule.onNodeWithText("Maya's session").assertIsDisplayed()
        rule.onNodeWithText("Someone asking for private info").assertIsDisplayed()
        rule.onNodeWithText("Serious").assertIsDisplayed()
        rule.onNodeWithText("That was fine").assertDoesNotExist()
    }

    @Test
    fun softEventsTakeFeedbackAndShowUndoAfterwards() {
        var got: Pair<String, String?>? = null
        rule.setContent { OrboTheme { SummaryScreen(state(nudge), { "YouTube Kids" }, {}, { id, f -> got = id to f }) } }
        rule.onNodeWithText("Scary stuff").assertIsDisplayed()
        rule.onNodeWithText("Nudge · Maya stayed in the app").assertIsDisplayed()
        rule.onNodeWithText("That was fine").performClick()
        assertEquals("e2" to "fine", got)
    }

    @Test
    fun feedbackGivenCollapsesToMarkedWithUndo() {
        rule.setContent { OrboTheme { SummaryScreen(state(nudge, feedback = "fine"), { "YouTube Kids" }, {}, { _, _ -> }) } }
        rule.onNodeWithText("Marked as fine").assertIsDisplayed()
        rule.onNodeWithText("Undo").assertIsDisplayed()
    }

    @Test
    fun emptySessionSaysSo() {
        rule.setContent { OrboTheme { SummaryScreen(state(), { it }, {}, { _, _ -> }) } }
        rule.onNodeWithText("No step-ins this session.").assertIsDisplayed()
        rule.onNodeWithText("Summaries show what happened, never what was said.").assertIsDisplayed()
    }
}
