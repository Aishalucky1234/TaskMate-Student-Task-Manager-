package com.example.taskmate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taskmate.ui.theme.TaskMateTheme

private val Lavender = Color(0xFF8179B8)
private val LightBackground = Color(0xFFF8F7FC)
private val DarkPurple = Color(0xFF494267)

class NotificationSettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            TaskMateTheme {
                NotificationSettingsScreen(
                    onBackClick = { finish() }
                )
            }
        }
    }
}

@Composable
fun NotificationSettingsScreen(onBackClick: () -> Unit) {

    var notificationsEnabled by remember { mutableStateOf(true) }
    var deadlineReminders by remember { mutableStateOf(true) }
    var dailyReminder by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBackground)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {

        // Back button and title
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBackClick) {
                Text(
                    text = "←",
                    fontSize = 28.sp,
                    color = DarkPurple
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = "Settings",
                fontSize = 24.sp,
                color = DarkPurple
            )
        }

        Spacer(modifier = Modifier.height(42.dp))

        Text(
            text = "Preferences ⚙️",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = DarkPurple
        )

        Spacer(modifier = Modifier.height(30.dp))

        NotificationSettingItem(
            title = "Enable Notifications",
            checked = notificationsEnabled,
            onCheckedChange = {
                notificationsEnabled = it
            }
        )

        NotificationSettingItem(
            title = "Deadline Reminders",
            checked = deadlineReminders,
            enabled = notificationsEnabled,
            onCheckedChange = {
                deadlineReminders = it
            }
        )

        NotificationSettingItem(
            title = "Daily Reminder",
            checked = dailyReminder,
            enabled = notificationsEnabled,
            onCheckedChange = {
                dailyReminder = it
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        HorizontalDivider(
            color = Color(0xFFD8D5E2),
            thickness = 1.dp
        )

        Spacer(modifier = Modifier.height(28.dp))

        // About TaskMate
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ⓘ",
                fontSize = 30.sp,
                color = Lavender
            )

            Spacer(modifier = Modifier.width(20.dp))

            Column {
                Text(
                    text = "About TaskMate",
                    fontSize = 18.sp,
                    color = DarkPurple,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Your personal productivity assistant",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun NotificationSettingItem(
    title: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(90.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            fontSize = 17.sp,
            color = DarkPurple,
            fontWeight = FontWeight.Medium
        )

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Lavender,
                checkedTrackColor = Color(0xFFDCD7EF),
                uncheckedThumbColor = Color.Gray,
                uncheckedTrackColor = Color(0xFFE5E2EA)
            )
        )
    }
}