package com.example.taskmate
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taskmate.ui.theme.TaskMateTheme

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
    var taskReminders by remember { mutableStateOf(true) }
    var dailyReminder by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.Start
    ) {

        TextButton(onClick = onBackClick) {
            Text("← Back")
        }

        Spacer(modifier = Modifier.height(15.dp))

        Text(
            text = "Manage your reminders 🔔",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Choose how TaskMate reminds you to stay on track.",
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(25.dp))

        NotificationSettingItem(
            title = "Enable Notifications",
            description = "Turn all reminders on or off",
            checked = notificationsEnabled,
            onCheckedChange = {
                notificationsEnabled = it
            }
        )

        HorizontalDivider()

        NotificationSettingItem(
            title = "Deadline Reminders",
            description = "Get notified when a deadline is approaching",
            checked = deadlineReminders,
            enabled = notificationsEnabled,
            onCheckedChange = {
                deadlineReminders = it
            }
        )

        HorizontalDivider()

        NotificationSettingItem(
            title = "Task Reminders",
            description = "Receive reminders about pending tasks",
            checked = taskReminders,
            enabled = notificationsEnabled,
            onCheckedChange = {
                taskReminders = it
            }
        )

        HorizontalDivider()

        NotificationSettingItem(
            title = "Daily Reminder",
            description = "Get a daily reminder to review your tasks",
            checked = dailyReminder,
            enabled = notificationsEnabled,
            onCheckedChange = {
                dailyReminder = it
            }
        )

        Spacer(modifier = Modifier.height(25.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Reminder Time ⏰",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Preferred daily reminder time: 09:00 AM",
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "💡 Stay organized and never miss an important task!",
            fontSize = 14.sp
        )
    }
}

@Composable
fun NotificationSettingItem(
    title: String,
    description: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = description,
                fontSize = 12.sp
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled
        )
    }
}
