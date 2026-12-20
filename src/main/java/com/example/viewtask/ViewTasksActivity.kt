package com.example.taskmate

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ViewTasksActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val taskDao = TaskDatabase
            .getDatabase(applicationContext)
            .taskDao()

        setContent {

            var selectedFilter by remember {
                mutableStateOf("All")
            }

            val tasks by taskDao.getAllTasks()
                .collectAsStateWithLifecycle(initialValue = emptyList())

            val filteredTasks = when (selectedFilter) {

                "Pending" -> tasks.filter { !it.isCompleted }

                "Completed" -> tasks.filter { it.isCompleted }

                "Upcoming" -> tasks.filter {
                    !it.isCompleted && isUpcoming(it.deadline)
                }

                "Overdue" -> tasks.filter {
                    !it.isCompleted && isOverdue(it.deadline)
                }

                else -> tasks
            }

            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                text = "My Tasks",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    )
                }
            ) { padding ->

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp)
                ) {

                    Text(
                        text = "Total Tasks: ${tasks.size}",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {

                        listOf(
                            "All",
                            "Pending",
                            "Completed"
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

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {

                        listOf(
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

                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No tasks found.")
                        }

                    } else {

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {

                            items(
                                items = filteredTasks,
                                key = { it.id }
                            ) { task ->

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {

                                            val intent = Intent(
                                                this@ViewTasksActivity,
                                                TaskDetailsActivity::class.java
                                            )

                                            intent.putExtra(
                                                "TASK_ID",
                                                task.id
                                            )

                                            startActivity(intent)
                                        }
                                ) {

                                    Column(
                                        modifier = Modifier.padding(16.dp)
                                    ) {

                                        Text(
                                            text = task.title,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Spacer(
                                            modifier = Modifier.height(8.dp)
                                        )

                                        Text(
                                            text = "Description: ${task.description}"
                                        )

                                        Text(
                                            text = "Deadline: ${task.deadline}"
                                        )

                                        // Priority
                                        Spacer(
                                            modifier = Modifier.height(8.dp)
                                        )

                                        val priorityColor = when (
                                            task.priority.lowercase()
                                        ) {
                                            "high" -> Color(0xFFD32F2F)
                                            "medium" -> Color(0xFFFF9800)
                                            "low" -> Color(0xFF388E3C)
                                            else -> Color.Gray
                                        }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {

                                            Text(
                                                text = "Priority: ",
                                                fontWeight = FontWeight.Medium
                                            )

                                            Surface(
                                                color = priorityColor,
                                                shape = MaterialTheme.shapes.small
                                            ) {

                                                Text(
                                                    text = task.priority,
                                                    color = Color.White,
                                                    modifier = Modifier.padding(
                                                        horizontal = 12.dp,
                                                        vertical = 5.dp
                                                    ),
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }

                                        Spacer(
                                            modifier = Modifier.height(8.dp)
                                        )

                                        Text(
                                            text = if (task.isCompleted)
                                                "Status: Completed"
                                            else
                                                "Status: Pending"
                                        )

                                        Spacer(
                                            modifier = Modifier.height(8.dp)
                                        )

                                        Row(
                                            verticalAlignment =
                                                Alignment.CenterVertically
                                        ) {

                                            Checkbox(
                                                checked = task.isCompleted,
                                                onCheckedChange = { checked ->

                                                    lifecycleScope.launch {
                                                        withContext(Dispatchers.IO) {
                                                            taskDao.updateTaskStatus(
                                                                task.id,
                                                                checked
                                                            )
                                                        }
                                                    }
                                                }
                                            )

                                            Text("Completed")

                                            Spacer(
                                                modifier = Modifier.weight(1f)
                                            )

                                            TextButton(
                                                onClick = {

                                                    lifecycleScope.launch {
                                                        withContext(Dispatchers.IO) {
                                                            taskDao.deleteTask(task)
                                                        }
                                                    }
                                                }
                                            ) {
                                                Text(
                                                    text = "Delete",
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

fun isUpcoming(deadline: String): Boolean {

    return try {
        val format = SimpleDateFormat(
            "dd/MM/yyyy",
            Locale.getDefault()
        )

        val date = format.parse(deadline) ?: return false

        date.after(Date())

    } catch (e: Exception) {
        false
    }
}

fun isOverdue(deadline: String): Boolean {

    return try {
        val format = SimpleDateFormat(
            "dd/MM/yyyy",
            Locale.getDefault()
        )

        val date = format.parse(deadline) ?: return false

        date.before(Date())

    } catch (e: Exception) {
        false
    }
}