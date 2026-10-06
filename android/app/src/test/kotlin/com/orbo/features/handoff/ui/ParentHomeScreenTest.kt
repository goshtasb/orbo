package com.orbo.features.handoff.ui

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.orbo.features.handoff.state.KidCardState
import com.orbo.features.handoff.state.ParentHomeUiState
import com.orbo.features.handoff.state.ParentTab
import com.orbo.features.summary.SessionRecord
import com.orbo.features.summary.StepInEvent
import com.orbo.shared.profile.AgeBand
import com.orbo.shared.profile.KidProfile
import com.orbo.shared.theme.OrboTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
class ParentHomeScreenTest {
    @get:Rule val rule = createComposeRule()

    private val now = System.currentTimeMillis()
    private val sam = KidProfile("sam", "Sam", AgeBand.little)
    private val maya = KidProfile("maya", "Maya", AgeBand.big)
    private val mayaSession = SessionRecord(
        "s1", "maya", now - 38 * 60_000L, now, mapOf("com.roblox.client" to 7 * 60_000L), "1.1.2", "parent_exit",
        listOf(StepInEvent("e1", now - 20 * 60_000L, "step_in_flag", "stranger_contact", "com.roblox.client")),
    )
    private val state = ParentHomeUiState(listOf(KidCardState(sam, null), KidCardState(maya, mayaSession)))

    @Test
    fun showsAHandOffButtonPerKidAndASeriousBadgeWithWords() {
        rule.setContent { OrboTheme { ParentHomeScreen(state, {}, {}, {}, {}) } }
        rule.onNodeWithText("Hand to Sam").assertIsDisplayed()
        rule.onNode(hasScrollAction()).performScrollToNode(hasText("Hand to Maya")) // second card is below the fold
        rule.onNodeWithText("Hand to Maya").assertIsDisplayed()
        rule.onNodeWithText("1 serious").assertIsDisplayed() // flag + word, never color alone
        rule.onNode(hasScrollAction()).performScrollToNode(hasText("Hand off from Quick Settings"))
        rule.onNodeWithText("Hand off from Quick Settings").assertIsDisplayed()
    }

    @Test
    fun handToTapReportsThatKid() {
        var handed: KidProfile? = null
        rule.setContent { OrboTheme { ParentHomeScreen(state, {}, { handed = it.profile }, {}, {}) } }
        rule.onNodeWithText("Hand to Sam").performClick()
        assertEquals(sam, handed)
    }

    @Test
    fun summariesTabListsOnlyKidsWithASession() {
        rule.setContent { OrboTheme { ParentHomeScreen(state.copy(tab = ParentTab.Summaries), {}, {}, {}, {}) } }
        rule.onAllNodesWithText("Summaries").assertCountEquals(2) // app bar title and the tab label
        rule.onNodeWithText("Maya").assertIsDisplayed()
        rule.onNodeWithText("Hand to Sam").assertDoesNotExist()
    }
}
