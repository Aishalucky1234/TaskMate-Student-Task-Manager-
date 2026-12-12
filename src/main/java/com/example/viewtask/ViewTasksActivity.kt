package com.example.viewtask

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

class ViewTasksActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val taskDao = TaskDatabase
            .getDatabase(applicationContext)
            .taskDao()

        setContent {

            val tasks by taskDao.getAllTasks()
                .collectAsStateWithLifecycle(
                    initialValue = emptyList()
                )

            ViewTasksScreen(
                tasks = tasks,
                onTaskClick = { taskId ->

                    val intent = Intent(
                        this,
                        TaskDetailsActivity::class.java
                    )

                    intent.putExtra("TASK_ID", taskId)

                    startActivity(intent)
                }
            )
        }
    }
}

@Composable
fun ViewTasksScreen(
    tasks: List<Task>,
    onTaskClick: (Int) -> Unit
) {

    var selectedFilter by remember {
        mutableStateOf("All")
    }

    val today = LocalDate.now()

    val filteredTasks = when (selectedFilter) {

        "Pending" ->
            tasks.filter { !it.isCompleted }

        "Completed" ->
            tasks.filter { it.isCompleted }

        "Upcoming" ->
            tasks.filter {
                val date = parseDeadline(it.deadline)
                !it.isCompleted &&
                date != null &&
                !date.isBefore(today)
            }

        "Overdue" ->
            tasks.filter {
                val date = parseDeadline(it.deadline)
                !it.isCompleted &&
                date != null &&
                date.isBefore(today)
            }

        else -> tasks
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "My Tasks",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text("Total Tasks: ${tasks.size}")

        Text(
            "Completed: ${tasks.count { it.isCompleted }}"
        )

        Text(
            "Pending: ${tasks.count { !it.isCompleted }}"
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Filter Tasks",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {

            listOf(
                "All",
                "Pending",
                "Completed",
                "Upcoming",
                "Overdue"
            ).forEach { filter ->

                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = {
                        selectedFilter = filter
                    },
                    label = {
                        Text(filter)
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (filteredTasks.isEmpty()) {

            Text("No tasks available.")

        } else {

            LazyColumn {

                items(filteredTasks) { task ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clickable {
                                onTaskClick(task.id)
                            },
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 3.dp
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.titleLarge
                            )

                            Spacer(
                                modifier = Modifier.height(6.dp)
                            )

                            Text(task.description)

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            Text(
                                "Deadline: ${task.deadline}"
                            )

                            Text(
                                "Status: ${
                                    if (task.isCompleted)
                                        "Completed"
                                    else
                                        "Pending"
                                }",
                                color = if (task.isCompleted)
                                    Color(0xFF2E7D32)
                                else
                                    Color(0xFFE65100)
                            )

                            Text(
                                "Priority: ${task.priority}"
                            )

                            Spacer(
                                modifier = Modifier.height(4.dp)
                            )

                            Text(
                                "Tap to view details",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        }
    }
}

fun parseDeadline(deadline: String): LocalDate? {

    return try {

        LocalDate.parse(
            deadline,
            DateTimeFormatter.ISO_LOCAL_DATE
        )

    } catch (e: DateTimeParseException) {

        null
    }
}
