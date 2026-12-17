
package com.example.taskmate

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taskmate.ui.theme.TaskMateTheme
import kotlinx.coroutines.launch

private val Purple = Color(0xFF8179B8)
private val LightPurple = Color(0xFFA69DCE)
private val DarkPurple = Color(0xFF42465A)
private val ScreenBackground = Color(0xFFF5F6FA)

private enum class TaskFilter(val label: String) {
    ALL("All"),
    PENDING("Pending"),
    COMPLETED("Completed")
}

class ViewTasksActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val taskDao = TaskDatabase
            .getDatabase(applicationContext)
            .taskDao()

        setContent {
            TaskMateTheme {

                val tasks by taskDao.getAllTasks()
                    .collectAsState(initial = emptyList())

                val scope = rememberCoroutineScope()

                ViewTasksScreen(
                    tasks = tasks,

                    onBackClick = {
                        finish()
                    },

                    onAddTaskClick = {
                        startActivity(
                            Intent(
                                this@ViewTasksActivity,
                                AddTaskActivity::class.java
                            )
                        )
                    },

                    onEditClick = { task ->
                        val intent = Intent(
                            this@ViewTasksActivity,
                            EditTaskActivity::class.java
                        ).apply {
                            putExtra("TASK_ID", task.id)
                        }
                        startActivity(intent)
                    },

                    onDeleteClick = { task ->
                        scope.launch {
                            taskDao.deleteTask(task)
                            Toast.makeText(
                                this@ViewTasksActivity,
                                "Task deleted successfully!",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },

                    onCompletionChanged = { task, isCompleted ->
                        scope.launch {
                            taskDao.updateTaskStatus(
                                task.id,
                                isCompleted
                            )
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun ViewTasksScreen(
    tasks: List<Task>,
    onBackClick: () -> Unit,
    onAddTaskClick: () -> Unit,
    onEditClick: (Task) -> Unit,
    onDeleteClick: (Task) -> Unit,
    onCompletionChanged: (Task, Boolean) -> Unit
) {

    var selectedFilter by remember {
        mutableStateOf(TaskFilter.ALL)
    }

    var taskToDelete by remember {
        mutableStateOf<Task?>(null)
    }

    val visibleTasks = when (selectedFilter) {
        TaskFilter.ALL -> tasks
        TaskFilter.PENDING -> tasks.filter { !it.isCompleted }
        TaskFilter.COMPLETED -> tasks.filter { it.isCompleted }
    }

    Scaffold(
        containerColor = ScreenBackground
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(20.dp)
        ) {

            // Back button
            Button(
                onClick = onBackClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Purple
                ),
                shape = RoundedCornerShape(30.dp)
            ) {
                Text("← Back to Dashboard")
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "My Tasks",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = DarkPurple
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Manage your daily tasks and stay organized.",
                color = Color.Gray,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Task filters
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TaskFilter.values().forEach { filter ->

                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = {
                            selectedFilter = filter
                        },
                        label = {
                            Text(filter.label)
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DarkPurple,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White,
                            labelColor = DarkPurple
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tasks list
            if (visibleTasks.isEmpty()) {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = when {
                            tasks.isEmpty() ->
                                "No tasks yet. Add your first task!"

                            selectedFilter == TaskFilter.PENDING ->
                                "You have no pending tasks. Great job!"

                            selectedFilter == TaskFilter.COMPLETED ->
                                "No completed tasks yet."

                            else -> "No tasks to show."
                        },
                        modifier = Modifier.padding(20.dp),
                        color = Color.Gray
                    )
                }

            } else {

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    items(
                        items = visibleTasks,
                        key = { it.id }
                    ) { task ->

                        TaskManagementCard(
                            task = task,

                            onCompletionChanged = { checked ->
                                onCompletionChanged(task, checked)
                            },

                            onEditClick = {
                                onEditClick(task)
                            },

                            onDeleteClick = {
                                taskToDelete = task
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Add task button
            Button(
                onClick = onAddTaskClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LightPurple
                ),
                shape = RoundedCornerShape(30.dp)
            ) {
                Text(
                    text = "+ Add Task",
                    fontSize = 17.sp
                )
            }
        }
    }

    // Delete confirmation
    taskToDelete?.let { task ->

        AlertDialog(
            onDismissRequest = {
                taskToDelete = null
            },

            title = {
                Text("Delete Task")
            },

            text = {
                Text("Are you sure you want to delete '${task.title}'?")
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteClick(task)
                        taskToDelete = null
                    }
                ) {
                    Text(
                        "Delete",
                        color = Color.Red
                    )
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        taskToDelete = null
                    }
                ) {
                    Text(
                        "Cancel",
                        color = Purple
                    )
                }
            }
        )
    }
}

@Composable
fun TaskManagementCard(
    task: Task,
    onCompletionChanged: (Boolean) -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Checkbox(
                    checked = task.isCompleted,
                    onCheckedChange = onCompletionChanged,
                    colors = CheckboxDefaults.colors(
                        checkedColor = Purple,
                        uncheckedColor = DarkPurple
                    )
                )

                Spacer(modifier = Modifier.width(8.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = task.title,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkPurple,
                        textDecoration = if (task.isCompleted) {
                            TextDecoration.LineThrough
                        } else {
                            TextDecoration.None
                        }
                    )

                    if (task.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = task.description,
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Deadline: ${task.deadline}",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                }

                Text(
                    text = if (task.isCompleted) "Done" else "Pending",
                    color = if (task.isCompleted) {
                        Color(0xFF2E7D32)
                    } else {
                        Color(0xFFEF6C00)
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Edit and Delete buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                Button(
                    onClick = onEditClick,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Purple
                    ),
                    shape = RoundedCornerShape(25.dp)
                ) {
                    Text("Edit")
                }

                OutlinedButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFFD9534F)
                    ),
                    shape = RoundedCornerShape(25.dp)
                ) {
                    Text("Delete")
                }
            }
        }
    }
}
