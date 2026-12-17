package com.example.taskmate
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taskmate.ui.theme.TaskMateTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
class WeeklyPlannerActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            TaskMateTheme {
                var tasks by remember {
                    mutableStateOf(emptyList<Task>())
                }

                LaunchedEffect(Unit) {
                    TaskDatabase.getDatabase(this@WeeklyPlannerActivity)
                        .taskDao()
                        .getAllTasks()
                        .collect { taskList ->
                            tasks = taskList
                        }
                }

                WeeklyPlannerScreen(
                    tasks = tasks,
                    onBackClick = {
                        finish()
                    }
                )
            }
        }
    }
}


@Composable
fun WeeklyPlannerScreen(
    tasks: List<Task>,
    onBackClick: () -> Unit
) {
    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    var selectedDay by remember { mutableIntStateOf(0) }
    val weeklyTips = listOf(
        "Prepare your goals for a fresh start tomorrow. ✨",
        "Start with your most important task and give it your full attention. 🎯",
        "Take short breaks to keep your mind fresh and focused. ☕",
        "Plan tomorrow's tasks before ending today. 📅",
        "Small progress every day leads to big achievements. 🌟",
        "Avoid distractions and focus on one task at a time. 💜",
        "Celebrate every task you complete, no matter how small! 🎉"
    )
    val dailyTip = weeklyTips[selectedDay]
    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    val weekDates = remember {
        val calendar = Calendar.getInstance()

        val difference = (calendar.get(Calendar.DAY_OF_WEEK) + 5) % 7
        calendar.add(Calendar.DAY_OF_MONTH, -difference)

        days.map {
            val date = dateFormat.format(calendar.time)
            calendar.add(Calendar.DAY_OF_MONTH, 1)
            date
        }
    }

    val selectedDate = weekDates[selectedDay]

    val dailyTasks = tasks.filter {
        it.deadline.trim() == selectedDate
    }

    Scaffold(
        containerColor = Color(0xFFF5F6FA)
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(20.dp)
        ) {

            Button(onClick = onBackClick) {
                Text("← Back",
                    color = Color(0xFF8179B8)
                    )

            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Weekly Planner 📅",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF6750A4)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Plan your week, one day at a time.",
                fontSize = 14.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Choose a day",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.DarkGray
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                days.forEachIndexed { index, day ->
                    FilterChip(
                        selected = selectedDay == index,
                        onClick = { selectedDay = index },
                        label = { Text(day) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF6750A4),
                            selectedLabelColor = Color.White,
                            containerColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = selectedDate,
                fontSize = 14.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "${days[selectedDay]}'s Plan",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6750A4)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    if (dailyTasks.isEmpty()) {
                        Text(
                            text = "No planned tasks for this day yet.",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    } else {
                        dailyTasks.forEach { task ->
                            Text(
                                text = "• ${task.title}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.DarkGray
                            )

                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFEDE7F6)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Daily Tip ✨",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6750A4)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = dailyTip,
                        fontSize = 14.sp,
                        color = Color.DarkGray
                    )
                }
            }
        }
    }
}
