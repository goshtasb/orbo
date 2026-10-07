package com.orbo.features.lock.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.orbo.features.lock.state.KidHomeUiState
import com.orbo.shared.apps.InstalledApp
import com.orbo.shared.profile.AgeBand
import com.orbo.shared.profile.KidProfile
import com.orbo.shared.theme.OrboTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
class KidHomeScreenTest {
    @get:Rule val rule = createComposeRule()

    private val apps = listOf(InstalledApp("com.example.draw", "Drawing", null), InstalledApp("com.example.read", "Reading", null))

    @Test
    fun littleKidsSeeNoLabelsButEveryIconIsLabeledForTalkBack() {
        val state = KidHomeUiState(KidProfile("sam", "Sam", AgeBand.little), apps)
        rule.setContent { OrboTheme { KidHomeScreen(state, onOpen = {}, onHold = {}) } }
        rule.onNodeWithText("Hi Sam!").assertIsDisplayed()
        rule.onNodeWithText("Drawing").assertDoesNotExist()
        rule.onNodeWithContentDescription("Open Drawing").assertIsDisplayed()
        // Floating Orbo is the overlay window's, not K1's (one Orbo everywhere)
    }

    @Test
    fun bigKidsSeeLabelsAndATapOpensTheApp() {
        var opened: InstalledApp? = null
        val state = KidHomeUiState(KidProfile("maya", "Maya", AgeBand.big), apps)
        rule.setContent { OrboTheme { KidHomeScreen(state, onOpen = { opened = it }, onHold = {}) } }
        rule.onNodeWithText("Reading").assertIsDisplayed()
        rule.onNodeWithContentDescription("Open Reading").performClick()
        assertEquals(apps[1], opened)
    }
}
