package com.example.taskmate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TaskDetailsActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val taskId = intent.getIntExtra("TASK_ID", -1)

        setContent {

            MaterialTheme {

                var task by remember {
                    mutableStateOf<Task?>(null)
                }

                var isLoading by remember {
                    mutableStateOf(true)
                }

                var errorMessage by remember {
                    mutableStateOf<String?>(null)
                }

                LaunchedEffect(taskId) {

                    if (taskId == -1) {
                        errorMessage = "Invalid Task ID"
                        isLoading = false
                    } else {
                        try {
                            task = withContext(Dispatchers.IO) {
                                TaskDatabase
                                    .getDatabase(applicationContext)
                                    .taskDao()
                                    .getTaskById(taskId)
                            }

                            if (task == null) {
                                errorMessage = "Task not found."
                            }

                        } catch (e: Exception) {
                            errorMessage = "Unable to load task."
                        } finally {
                            isLoading = false
                        }
                    }
                }

                Scaffold { padding ->

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp)
                    ) {

                        Text(
                            text = "Task Details",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        when {

                            isLoading -> {

                                CircularProgressIndicator()
                            }

                            errorMessage != null -> {

                                Text(
                                    text = errorMessage!!,
                                    color = Color.Red
                                )
                            }

                            task != null -> {

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    elevation = CardDefaults.cardElevation(4.dp)
                                ) {

                                    Column(
                                        modifier = Modifier.padding(20.dp)
                                    ) {

                                        // Task Title
                                        Text(
                                            text = task!!.title,
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Spacer(
                                            modifier = Modifier.height(20.dp)
                                        )

                                        HorizontalDivider()

                                        Spacer(
                                            modifier = Modifier.height(16.dp)
                                        )

                                        // Description
                                        DetailItem(
                                            "Description",
                                            task!!.description
                                        )

                                        // Deadline
                                        DetailItem(
                                            "Deadline",
                                            task!!.deadline
                                        )

                                        // Priority
                                        Text(
                                            text = "Priority",
                                            fontSize = 14.sp,
                                            color = Color.Gray,
                                            fontWeight = FontWeight.Medium
                                        )

                                        Spacer(
                                            modifier = Modifier.height(6.dp)
                                        )

                                        val priorityColor = when (
                                            task!!.priority.lowercase()
                                        ) {
                                            "high" -> Color(0xFFD32F2F)
                                            "medium" -> Color(0xFFFF9800)
                                            "low" -> Color(0xFF388E3C)
                                            else -> Color.Gray
                                        }

                                        Surface(
                                            color = priorityColor,
                                            shape = MaterialTheme.shapes.medium
                                        ) {

                                            Text(
                                                text = task!!.priority,
                                                color = Color.White,
                                                modifier = Modifier.padding(
                                                    horizontal = 16.dp,
                                                    vertical = 8.dp
                                                ),
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Spacer(
                                            modifier = Modifier.height(16.dp)
                                        )

                                        // Completion Status
                                        DetailItem(
                                            "Status",
                                            if (task!!.isCompleted)
                                                "Completed"
                                            else
                                                "Pending"
                                        )

                                        val statusColor =
                                            if (task!!.isCompleted)
                                                Color(0xFF2E7D32)
                                            else
                                                Color(0xFFE65100)

                                        Surface(
                                            color = statusColor,
                                            shape = MaterialTheme.shapes.medium
                                        ) {

                                            Text(
                                                text = if (task!!.isCompleted)
                                                    "Task Completed"
                                                else
                                                    "Task Pending",

                                                color = Color.White,

                                                modifier = Modifier.padding(
                                                    horizontal = 16.dp,
                                                    vertical = 10.dp
                                                ),

                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = { finish() },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Back to Tasks")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DetailItem(
    label: String,
    value: String
) {

    Column(
        modifier = Modifier.padding(bottom = 16.dp)
    ) {

        Text(
            text = label,
            fontSize = 14.sp,
            color = Color.Gray,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = value,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}