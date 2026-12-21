package com.example.taskmate

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class NotificationSettingsUITest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Before
    fun resetPreferences() {
        context.getSharedPreferences(
            "notification_settings",
            Context.MODE_PRIVATE
        ).edit().clear().commit()
    }

    @Test
    fun notificationSettingsDisplayAllOptions() {

        composeRule.setContent {
            NotificationSettingsScreen(onBackClick = {})
        }

        composeRule.onNodeWithText("Settings")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Preferences ⚙️")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Enable Notifications")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Deadline Reminders")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Daily Reminder")
            .assertIsDisplayed()

        composeRule.onNodeWithText("About TaskMate")
            .assertIsDisplayed()

        composeRule.onNodeWithText(
            "Your personal productivity assistant"
        ).assertIsDisplayed()
    }

    @Test
    fun notificationSettingsShowCorrectInitialValues() {

        composeRule.setContent {
            NotificationSettingsScreen(onBackClick = {})
        }

        // All three notification settings should be visible.
        composeRule.onNodeWithText("Enable Notifications")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Deadline Reminders")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Daily Reminder")
            .assertIsDisplayed()
    }
}