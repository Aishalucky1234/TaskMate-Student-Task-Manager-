package com.example.taskmate

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.assertExists
import org.junit.Rule
import org.junit.Test

class WeeklyPlannerUITest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun weeklyPlannerDisplaysCorrectly() {

        composeRule.setContent {
            WeeklyPlannerScreen(
                tasks = emptyList(),
                onBackClick = {}
            )
        }

        composeRule.onNodeWithText("Weekly Planner 📅")
            .assertExists()

        composeRule.onNodeWithText("Choose a day")
            .assertExists()
    }

    @Test
    fun selectDifferentDay() {

        composeRule.setContent {
            WeeklyPlannerScreen(
                tasks = emptyList(),
                onBackClick = {}
            )
        }

        composeRule.onNodeWithText("Tue")
            .performClick()

        composeRule.onNodeWithText("Tue's Plan")
            .assertExists()
    }

    @Test
    fun emptyPlannerDisplaysMessage() {

        composeRule.setContent {
            WeeklyPlannerScreen(
                tasks = emptyList(),
                onBackClick = {}
            )
        }

        composeRule.onNodeWithText(
            "No planned tasks for this day yet."
        ).assertExists()
    }

    @Test
    fun dailyTipIsDisplayed() {

        composeRule.setContent {
            WeeklyPlannerScreen(
                tasks = emptyList(),
                onBackClick = {}
            )
        }

        composeRule.onNodeWithText("Daily Tip ✨")
            .assertExists()
    }
}