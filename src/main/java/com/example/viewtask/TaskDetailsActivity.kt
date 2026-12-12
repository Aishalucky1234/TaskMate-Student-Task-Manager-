package com.example.viewtask

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class TaskDetailsActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val taskId = intent.getIntExtra("TASK_ID", -1)

        lifecycleScope.launch {

            val task = TaskDatabase
                .getDatabase(applicationContext)
                .taskDao()
                .getTaskById(taskId)

            setContent {

                MaterialTheme {

                    Scaffold { padding ->

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(padding)
                                .verticalScroll(
                                    rememberScrollState()
                                )
                                .padding(20.dp)
                        ) {

                            Text(
                                text = "Task Details",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(
                                modifier = Modifier.height(24.dp)
                            )

                            if (task != null) {

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    elevation = CardDefaults
                                        .cardElevation(4.dp)
                                ) {

                                    Column(
                                        modifier = Modifier.padding(20.dp)
                                    ) {

                                        Text(
                                            text = task.title,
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

                                        DetailItem(
                                            "Description",
                                            task.description
                                        )

                                        DetailItem(
                                            "Deadline",
                                            task.deadline
                                        )

                                        DetailItem(
                                            "Priority",
                                            task.priority
                                        )

                                        DetailItem(
                                            "Status",
                                            if (task.isCompleted)
                                                "Completed"
                                            else
                                                "Pending"
                                        )

                                        Spacer(
                                            modifier = Modifier.height(12.dp)
                                        )

                                        val statusColor =
                                            if (task.isCompleted)
                                                Color(0xFF2E7D32)
                                            else
                                                Color(0xFFE65100)

                                        Surface(
                                            color = statusColor,
                                            shape = MaterialTheme
                                                .shapes.medium
                                        ) {

                                            Text(
                                                text = if (task.isCompleted)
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

                            } else {

                                Text(
                                    text = "Task not found.",
                                    color = Color.Red
                                )
                            }

                            Spacer(
                                modifier = Modifier.height(24.dp)
                            )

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

        Spacer(
            modifier = Modifier.height(4.dp)
        )

        Text(
            text = value,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
