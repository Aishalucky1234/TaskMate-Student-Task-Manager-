package com.example.taskmate

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.taskmate.ui.theme.TaskMateTheme
import java.util.Calendar

private val Lavender = Color(0xFF8179B8)
private val LightBackground = Color(0xFFF8F7FC)
private val DarkPurple = Color(0xFF494267)

private const val PREFS_NAME = "notification_settings"
private const val CHANNEL_ID = "taskmate_reminders"
private const val DAILY_REMINDER_ID = 999999

class NotificationSettingsActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        NotificationHelper.createNotificationChannel(this)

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

    val context = LocalContext.current

    val preferences = remember {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    var notificationsEnabled by remember {
        mutableStateOf(preferences.getBoolean("notifications_enabled", true))
    }

    var deadlineReminders by remember {
        mutableStateOf(preferences.getBoolean("deadline_reminders", true))
    }

    var dailyReminder by remember {
        mutableStateOf(preferences.getBoolean("daily_reminder", false))
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationsEnabled = granted

        preferences.edit()
            .putBoolean("notifications_enabled", granted)
            .apply()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBackground)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {

        Row(verticalAlignment = Alignment.CenterVertically) {

            TextButton(onClick = onBackClick) {
                Text("←", fontSize = 28.sp, color = DarkPurple)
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
            onCheckedChange = { enabled ->

                if (enabled && Build.VERSION.SDK_INT >= 33 &&
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    permissionLauncher.launch(
                        Manifest.permission.POST_NOTIFICATIONS
                    )
                } else {
                    notificationsEnabled = enabled

                    preferences.edit()
                        .putBoolean("notifications_enabled", enabled)
                        .apply()
                }
            }
        )

        NotificationSettingItem(
            title = "Deadline Reminders",
            checked = deadlineReminders,
            enabled = notificationsEnabled,
            onCheckedChange = { enabled ->

                deadlineReminders = enabled

                preferences.edit()
                    .putBoolean("deadline_reminders", enabled)
                    .apply()
            }
        )

        NotificationSettingItem(
            title = "Daily Reminder",
            checked = dailyReminder,
            enabled = notificationsEnabled,
            onCheckedChange = { enabled ->

                dailyReminder = enabled

                preferences.edit()
                    .putBoolean("daily_reminder", enabled)
                    .apply()

                if (notificationsEnabled) {
                    if (enabled) {
                        NotificationHelper.scheduleDailyReminder(context)
                    } else {
                        NotificationHelper.cancelDailyReminder(context)
                    }
                }
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        HorizontalDivider(
            color = Color(0xFFD8D5E2),
            thickness = 1.dp
        )

        Spacer(modifier = Modifier.height(28.dp))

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

object NotificationHelper {

    fun createNotificationChannel(context: Context) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                CHANNEL_ID,
                "TaskMate Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Task deadlines and daily reminders"
            }

            val manager = context.getSystemService(
                NotificationManager::class.java
            )

            manager.createNotificationChannel(channel)
        }
    }

    fun scheduleTaskReminders(
        context: Context,
        taskId: Int,
        taskTitle: String,
        deadline: String
    ) {
        val preferences = context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        if (!preferences.getBoolean("notifications_enabled", true) ||
            !preferences.getBoolean("deadline_reminders", true)
        ) return

        val dateFormat = java.text.SimpleDateFormat(
            "dd/MM/yyyy",
            java.util.Locale.US
        ).apply {
            isLenient = false
        }

        val parsedDate = try {
            dateFormat.parse(deadline)
        } catch (_: Exception) {
            null
        } ?: return

        val deadlineCalendar = Calendar.getInstance().apply {
            add(Calendar.MINUTE, 3)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val oneDayBefore = (deadlineCalendar.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, -1)
        }

        scheduleDeadlineReminder(
            context, taskId, taskTitle, 1, oneDayBefore.timeInMillis
        )

        scheduleDeadlineReminder(
            context, taskId, taskTitle, 2, deadlineCalendar.timeInMillis
        )
    }

    fun scheduleDeadlineReminder(
        context: Context,
        taskId: Int,
        taskTitle: String,
        reminderType: Int,
        triggerTime: Long
    ) {

        if (triggerTime <= System.currentTimeMillis()) return

        val intent = Intent(
            context,
            NotificationReceiver::class.java
        ).apply {
            putExtra("taskId", taskId)
            putExtra("taskTitle", taskTitle)
            putExtra("reminderType", reminderType)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            taskId * 10 + reminderType,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = context.getSystemService(
            Context.ALARM_SERVICE
        ) as AlarmManager

        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerTime,
            pendingIntent
        )
        android.util.Log.d(
            "TaskMateNotification",
            "Alarm scheduled for: ${java.util.Date(triggerTime)}"
        )
    }

    fun cancelDeadlineReminders(context: Context, taskId: Int) {

        val alarmManager = context.getSystemService(
            Context.ALARM_SERVICE
        ) as AlarmManager

        for (type in 1..2) {

            val intent = Intent(
                context,
                NotificationReceiver::class.java
            )

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                taskId * 10 + type,
                intent,
                PendingIntent.FLAG_NO_CREATE or
                        PendingIntent.FLAG_IMMUTABLE
            )

            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
                pendingIntent.cancel()
            }
        }
    }

    fun scheduleDailyReminder(context: Context) {

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)

            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val intent = Intent(
            context,
            NotificationReceiver::class.java
        ).apply {
            putExtra("reminderType", 3)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            DAILY_REMINDER_ID,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = context.getSystemService(
            Context.ALARM_SERVICE
        ) as AlarmManager

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    fun cancelDailyReminder(context: Context) {

        val intent = Intent(
            context,
            NotificationReceiver::class.java
        )

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            DAILY_REMINDER_ID,
            intent,
            PendingIntent.FLAG_NO_CREATE or
                    PendingIntent.FLAG_IMMUTABLE
        )

        if (pendingIntent != null) {
            val alarmManager = context.getSystemService(
                Context.ALARM_SERVICE
            ) as AlarmManager

            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }
}

class NotificationReceiver : BroadcastReceiver() {

    @SuppressLint("MissingPermission")
    override fun onReceive(context: Context, intent: Intent) {
        android.util.Log.d(
            "TaskMateNotification",
            "Notification receiver triggered!"
        )
        val preferences = context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        if (!preferences.getBoolean("notifications_enabled", true)) return

        val type = intent.getIntExtra("reminderType", 0)

        if (type == 3 &&
            !preferences.getBoolean("daily_reminder", false)
        ) return

        if (type != 3 &&
            !preferences.getBoolean("deadline_reminders", true)
        ) return

        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) return

        NotificationHelper.createNotificationChannel(context)

        val title = when (type) {
            1 -> intent.getStringExtra("taskTitle") ?: "Task Reminder"
            2 -> intent.getStringExtra("taskTitle") ?: "Task Reminder"
            else -> "TaskMate Daily Reminder"
        }

        val message = when (type) {
            1 -> "Your task is due tomorrow!"
            2 -> "Your task is due today!"
            else -> "Take a moment to review your tasks and plan your day."
        }

        val notification =
            androidx.core.app.NotificationCompat.Builder(
                context,
                CHANNEL_ID
            )
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(
                    androidx.core.app.NotificationCompat.PRIORITY_HIGH
                )
                .setAutoCancel(true)
                .build()

        androidx.core.app.NotificationManagerCompat
            .from(context)
            .notify(
                intent.getIntExtra("taskId", DAILY_REMINDER_ID),
                notification
            )
    }
}