package com.example.taskmate

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodes
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class NotificationSettingsUITest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun notificationSettingsScreen_isDisplayed() {
        composeRule.setContent {
            NotificationSettingsScreen(onBackClick = {})
        }

        composeRule.onNodeWithText("Settings")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Preferences ⚙️")
            .assertIsDisplayed()
    }

    @Test
    fun notificationSettings_hasReminderOptions() {
        composeRule.setContent {
            NotificationSettingsScreen(onBackClick = {})
        }

        composeRule.onNodeWithText("Deadline Reminders")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Daily Reminder")
            .assertIsDisplayed()
    }
}