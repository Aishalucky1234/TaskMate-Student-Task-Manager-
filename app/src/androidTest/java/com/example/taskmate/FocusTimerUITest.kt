package com.example.taskmate

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.assertExists
import org.junit.Rule
import org.junit.Test

class FocusTimerUITest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun focusTimerDisplaysCorrectly() {

        composeRule.setContent {
            FocusTimerScreen(onBackClick = {})
        }

        composeRule.onNodeWithText("Focus Timer")
            .assertExists()

        composeRule.onNodeWithText("25:00")
            .assertExists()

        composeRule.onNodeWithText("FOCUS SESSION")
            .assertExists()
    }

    @Test
    fun startButtonChangesToPause() {

        composeRule.setContent {
            FocusTimerScreen(onBackClick = {})
        }

        composeRule.onNodeWithText("Start")
            .performClick()

        composeRule.onNodeWithText("Pause")
            .assertExists()
    }

    @Test
    fun pauseButtonChangesToStart() {

        composeRule.setContent {
            FocusTimerScreen(onBackClick = {})
        }

        composeRule.onNodeWithText("Start")
            .performClick()

        composeRule.onNodeWithText("Pause")
            .performClick()

        composeRule.onNodeWithText("Start")
            .assertExists()
    }

    @Test
    fun breakModeDisplaysCorrectly() {

        composeRule.setContent {
            FocusTimerScreen(onBackClick = {})
        }

        composeRule.onNodeWithText("Break · 10 min")
            .performClick()

        composeRule.onNodeWithText("BREAK TIME")
            .assertExists()

        composeRule.onNodeWithText("10:00")
            .assertExists()
    }

    @Test
    fun resetButtonStopsTimer() {

        composeRule.setContent {
            FocusTimerScreen(onBackClick = {})
        }

        composeRule.onNodeWithText("Start")
            .performClick()

        composeRule.onNodeWithText("Reset")
            .performClick()

        composeRule.onNodeWithText("Start")
            .assertExists()
    }
}