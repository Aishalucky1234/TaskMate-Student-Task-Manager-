package com.example.taskmate.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.lifecycle.lifecycleScope
import com.example.taskmate.BuildConfig
import com.example.taskmate.TaskDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

class AIChatActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val gemini = GeminiService(BuildConfig.GEMINI_API_KEY)

        setContent {

            val messages = remember {
                mutableStateListOf<ChatMessage>()
            }

            var loading by remember {
                mutableStateOf(false)
            }

            AIChatScreen(
                messages = messages,
                isLoading = loading,

                onSendMessage = { userMessage ->

                    if (!loading && userMessage.isNotBlank()) {

                        messages.add(
                            ChatMessage(
                                message = userMessage,
                                isUser = true
                            )
                        )

                        val history = messages
                            .dropLast(1)
                            .takeLast(20)
                            .toList()

                        loading = true

                        lifecycleScope.launch {

                            try {

                                // Connect to Room Database
                                val dao = TaskDatabase
                                    .getDatabase(applicationContext)
                                    .taskDao()

                                // Retrieve all tasks
                                val tasks = dao.getAllTasks().first()

                                val today = LocalDate.now()

                                // Date format
                                val formatter =
                                    DateTimeFormatter.ofPattern("dd/MM/yyyy")

                                // Prepare task information for Gemini
                                val taskContext = buildString {

                                    appendLine("Today's date: $today")
                                    appendLine("Total tasks: ${tasks.size}")
                                    appendLine()

                                    if (tasks.isEmpty()) {
                                        appendLine("The user has no tasks.")
                                    }

                                    tasks.forEach { task ->

                                        val deadlineDate = try {
                                            LocalDate.parse(
                                                task.deadline,
                                                formatter
                                            )
                                        } catch (e: DateTimeParseException) {
                                            null
                                        }

                                        val deadlineStatus = when {

                                            task.isCompleted ->
                                                "Completed"

                                            deadlineDate == null ->
                                                "Invalid deadline format"

                                            deadlineDate.isBefore(today) ->
                                                "Overdue"

                                            deadlineDate.isEqual(today) ->
                                                "Due today"

                                            else ->
                                                "Upcoming"
                                        }

                                        appendLine("Task ID: ${task.id}")
                                        appendLine("Title: ${task.title}")
                                        appendLine("Description: ${task.description}")
                                        appendLine("Deadline: ${task.deadline}")

                                        // Priority
                                        appendLine("Priority: ${task.priority}")

                                        appendLine("Status: $deadlineStatus")
                                        appendLine()
                                    }
                                }

                                // Send task information to Gemini
                                val response = gemini.sendMessage(
                                    userMessage = userMessage,
                                    taskContext = taskContext,
                                    history = history
                                )

                                messages.add(
                                    ChatMessage(
                                        message = response,
                                        isUser = false
                                    )
                                )

                            } catch (e: Exception) {

                                messages.add(
                                    ChatMessage(
                                        message = "Something went wrong: ${e.message}",
                                        isUser = false
                                    )
                                )

                            } finally {
                                loading = false
                            }
                        }
                    }
                }
            )
        }
    }
}