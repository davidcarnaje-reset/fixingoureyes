package com.davidjosh.fixingoureyes

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class MainActivityTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun splashScreen_isShownInitially() {
        // Check if splash screen text is displayed
        composeTestRule.onNodeWithText("Fixing Our Eyes").assertIsDisplayed()
        composeTestRule.onNodeWithText("(Hebrews 12:2)").assertIsDisplayed()
    }

    @Test
    fun afterSplashDelay_dashboardIsShown() {
        // Wait for the splash screen delay (2500ms) transition handled by ViewModel
        waitForDashboard()
        composeTestRule.onNodeWithText("Keep your eyes on Jesus today.").assertIsDisplayed()
    }

    @Test
    fun clickingAddButton_navigatesToCreateGroupment() {
        waitForDashboard()

        // Click the FAB (Add Groupment)
        composeTestRule.onNodeWithContentDescription("Add Groupment").performClick()

        // Verify we are on the Create Groupment screen
        composeTestRule.onNodeWithText("Create New Groupment").assertIsDisplayed()
    }

    @Test
    fun testLockOverlay_isShownAndDismissed() {
        waitForDashboard()

        // Click the "Test App Lock" button
        composeTestRule.onNodeWithText("Test App Lock").performClick()

        // Verify the lock overlay is shown (checking for the Bible verse)
        composeTestRule.onNodeWithText("“Walk by the Spirit, and you will not gratify the desires of the flesh.”").assertIsDisplayed()
        
        // Click "Okay, I will close the app" to dismiss
        composeTestRule.onNodeWithText("Okay, I will close the app").performClick()

        // Verify overlay is gone and we are back on the dashboard
        composeTestRule.onNodeWithText("Keep your eyes on Jesus today.").assertIsDisplayed()
    }

    @Test
    fun testLockOverlay_dismissedByLetMeIn() {
        waitForDashboard()

        // Trigger lock overlay
        composeTestRule.onNodeWithText("Test App Lock").performClick()

        // Click "Let me in (Promise to God)"
        composeTestRule.onNodeWithText("Let me in (Promise to God)").performClick()

        // Verify overlay is dismissed
        composeTestRule.onNodeWithText("Keep your eyes on Jesus today.").assertIsDisplayed()
    }

    private fun waitForDashboard() {
        // The delay is 2500ms, so 5000ms timeout is safe
        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule.onAllNodesWithText("Keep your eyes on Jesus today.").fetchSemanticsNodes().isNotEmpty()
        }
    }
}
