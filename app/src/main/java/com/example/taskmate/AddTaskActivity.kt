package com.example.taskmate

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddTaskActivity : AppCompatActivity() {

    private lateinit var geminiService: GeminiService

    private fun isValidDeadline(deadline: String): Boolean {

        val dateFormat = SimpleDateFormat(
            "dd/MM/yyyy",
            Locale.US
        ).apply {
            isLenient = false
        }

        val position = ParsePosition(0)
        val parsedDate = dateFormat.parse(deadline, position)

        return parsedDate != null &&
                position.index == deadline.length &&
                dateFormat.format(parsedDate) == deadline
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_task)

        geminiService = GeminiService(BuildConfig.GEMINI_API_KEY)

        val titleInput = findViewById<EditText>(R.id.etTaskTitle)
        val descriptionInput = findViewById<EditText>(R.id.etDescription)
        val deadlineInput = findViewById<EditText>(R.id.etDeadline)

        val aiPromptInput = findViewById<EditText>(R.id.etAiPrompt)
        val aiButton = findViewById<Button>(R.id.btnCreateWithAI)
        val aiResponseText = findViewById<TextView>(R.id.tvAiResponse)

        val saveButton = findViewById<Button>(R.id.btnSaveTask)
        val cancelButton = findViewById<Button>(R.id.btnCancel)

        val database = TaskDatabase.getDatabase(this)

        // Open calendar when deadline field is tapped.
        deadlineInput.setOnClickListener {

            val calendar = Calendar.getInstance()

            DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->

                    val selectedDate = String.format(
                        Locale.US,
                        "%02d/%02d/%04d",
                        dayOfMonth,
                        month + 1,
                        year
                    )

                    deadlineInput.setText(selectedDate)
                    deadlineInput.error = null
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        // AI Agent: Create, Edit, and Change Task Status.
        aiButton.setOnClickListener {

            val prompt = aiPromptInput.text.toString().trim()

            if (prompt.isEmpty()) {
                aiPromptInput.error = "Please describe what you want to do."
                return@setOnClickListener
            }

            if (BuildConfig.GEMINI_API_KEY.isBlank()) {
                Toast.makeText(
                    this,
                    "Gemini API key is missing.",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            aiButton.isEnabled = false
            aiButton.text = "Agent working..."

            var taskChanged = false

            geminiService.runAgent(
                prompt = prompt,

                executeTool = { functionName, arguments, toolCallback ->

                    when (functionName) {

                        // CREATE TASK
                        "create_task" -> {

                            val title = arguments.optString("title").trim()
                            val description =
                                arguments.optString("description").trim()
                            val deadline =
                                arguments.optString("deadline").trim()

                            if (title.isBlank()) {

                                toolCallback(
                                    JSONObject()
                                        .put("success", false)
                                        .put("message", "A task title is required.")
                                        .toString()
                                )

                            } else if (!isValidDeadline(deadline)) {

                                toolCallback(
                                    JSONObject()
                                        .put("success", false)
                                        .put(
                                            "message",
                                            "Invalid deadline. Use a real date in dd/MM/yyyy format."
                                        )
                                        .toString()
                                )

                            } else {

                                lifecycleScope.launch {

                                    try {
                                        // Save task and get its database ID.
                                        val newTaskId = withContext(Dispatchers.IO) {
                                            database.taskDao().insertTask(
                                                Task(
                                                    title = title,
                                                    description = description,
                                                    deadline = deadline
                                                )
                                            )
                                        }

                                        // Schedule deadline notifications.
                                        NotificationHelper.scheduleTaskReminders(
                                            this@AddTaskActivity,
                                            newTaskId.toInt(),
                                            title,
                                            deadline
                                        )

                                        taskChanged = true

                                        toolCallback(
                                            JSONObject()
                                                .put("success", true)
                                                .put(
                                                    "message",
                                                    "Task '$title' was successfully created."
                                                )
                                                .toString()
                                        )

                                    } catch (e: Exception) {

                                        toolCallback(
                                            JSONObject()
                                                .put("success", false)
                                                .put(
                                                    "message",
                                                    "Database error: ${e.message}"
                                                )
                                                .toString()
                                        )
                                    }
                                }
                            }
                        }

                        // EDIT TASK
                        "update_task" -> {

                            val taskTitle =
                                arguments.optString("task_title").trim()

                            val hasNewTitle = arguments.has("new_title")
                            val hasDescription = arguments.has("description")
                            val hasDeadline = arguments.has("deadline")

                            if (taskTitle.isBlank()) {

                                toolCallback(
                                    JSONObject()
                                        .put("success", false)
                                        .put("message", "Please provide the existing task title.")
                                        .toString()
                                )

                            } else if (!hasNewTitle &&
                                !hasDescription &&
                                !hasDeadline
                            ) {

                                toolCallback(
                                    JSONObject()
                                        .put("success", false)
                                        .put("message", "No changes were provided.")
                                        .toString()
                                )

                            } else {

                                lifecycleScope.launch {

                                    try {

                                        val matchingTasks = withContext(Dispatchers.IO) {
                                            database.taskDao()
                                                .getTasksByTitle(taskTitle)
                                        }

                                        if (matchingTasks.isEmpty()) {

                                            toolCallback(
                                                JSONObject()
                                                    .put("success", false)
                                                    .put(
                                                        "message",
                                                        "No task was found with the title '$taskTitle'."
                                                    )
                                                    .toString()
                                            )

                                        } else if (matchingTasks.size > 1) {

                                            toolCallback(
                                                JSONObject()
                                                    .put("success", false)
                                                    .put(
                                                        "message",
                                                        "Multiple tasks have this title. Ask the user to identify the correct task."
                                                    )
                                                    .toString()
                                            )

                                        } else {

                                            val existingTask = matchingTasks.first()

                                            val newTitle = if (hasNewTitle) {
                                                arguments.optString("new_title").trim()
                                            } else {
                                                existingTask.title
                                            }

                                            val newDescription = if (hasDescription) {
                                                arguments.optString("description")
                                            } else {
                                                existingTask.description
                                            }

                                            val newDeadline = if (hasDeadline) {
                                                arguments.optString("deadline").trim()
                                            } else {
                                                existingTask.deadline
                                            }

                                            if (hasNewTitle && newTitle.isBlank()) {

                                                toolCallback(
                                                    JSONObject()
                                                        .put("success", false)
                                                        .put("message", "The new title cannot be empty.")
                                                        .toString()
                                                )

                                            } else if (hasDeadline &&
                                                !isValidDeadline(newDeadline)
                                            ) {

                                                toolCallback(
                                                    JSONObject()
                                                        .put("success", false)
                                                        .put(
                                                            "message",
                                                            "Invalid deadline. Use dd/MM/yyyy format."
                                                        )
                                                        .toString()
                                                )

                                            } else {

                                                withContext(Dispatchers.IO) {
                                                    database.taskDao().updateTask(
                                                        existingTask.copy(
                                                            title = newTitle,
                                                            description = newDescription,
                                                            deadline = newDeadline
                                                        )
                                                    )
                                                }

                                                // Replace old reminders with updated reminders.
                                                NotificationHelper.cancelDeadlineReminders(
                                                    this@AddTaskActivity,
                                                    existingTask.id
                                                )

                                                if (!existingTask.isCompleted) {
                                                    NotificationHelper.scheduleTaskReminders(
                                                        this@AddTaskActivity,
                                                        existingTask.id,
                                                        newTitle,
                                                        newDeadline
                                                    )
                                                }

                                                taskChanged = true

                                                toolCallback(
                                                    JSONObject()
                                                        .put("success", true)
                                                        .put(
                                                            "message",
                                                            "Task '$taskTitle' was successfully updated."
                                                        )
                                                        .toString()
                                                )
                                            }
                                        }

                                    } catch (e: Exception) {

                                        toolCallback(
                                            JSONObject()
                                                .put("success", false)
                                                .put(
                                                    "message",
                                                    "Database error: ${e.message}"
                                                )
                                                .toString()
                                        )
                                    }
                                }
                            }
                        }

                        // CHANGE PENDING / COMPLETED STATUS
                        "update_task_status" -> {

                            val taskTitle =
                                arguments.optString("task_title").trim()

                            if (taskTitle.isBlank() || !arguments.has("completed")) {

                                toolCallback(
                                    JSONObject()
                                        .put("success", false)
                                        .put(
                                            "message",
                                            "A task title and requested status are required."
                                        )
                                        .toString()
                                )

                            } else {

                                val completed =
                                    arguments.optBoolean("completed")

                                lifecycleScope.launch {

                                    try {

                                        val matchingTasks = withContext(Dispatchers.IO) {
                                            database.taskDao()
                                                .getTasksByTitle(taskTitle)
                                        }

                                        if (matchingTasks.isEmpty()) {

                                            toolCallback(
                                                JSONObject()
                                                    .put("success", false)
                                                    .put(
                                                        "message",
                                                        "No task was found with the title '$taskTitle'."
                                                    )
                                                    .toString()
                                            )

                                        } else if (matchingTasks.size > 1) {

                                            toolCallback(
                                                JSONObject()
                                                    .put("success", false)
                                                    .put(
                                                        "message",
                                                        "Multiple tasks have this title. Ask the user to identify the correct task."
                                                    )
                                                    .toString()
                                            )

                                        } else {

                                            val task = matchingTasks.first()

                                            withContext(Dispatchers.IO) {
                                                database.taskDao().updateTaskStatus(
                                                    task.id,
                                                    completed
                                                )
                                            }

                                            // Cancel reminders when completed.
                                            // Restore reminders when moved back to pending.
                                            if (completed) {
                                                NotificationHelper.cancelDeadlineReminders(
                                                    this@AddTaskActivity,
                                                    task.id
                                                )
                                            } else {
                                                NotificationHelper.scheduleTaskReminders(
                                                    this@AddTaskActivity,
                                                    task.id,
                                                    task.title,
                                                    task.deadline
                                                )
                                            }

                                            taskChanged = true

                                            toolCallback(
                                                JSONObject()
                                                    .put("success", true)
                                                    .put(
                                                        "message",
                                                        if (completed) {
                                                            "Task '${task.title}' was marked as completed."
                                                        } else {
                                                            "Task '${task.title}' was moved back to pending."
                                                        }
                                                    )
                                                    .toString()
                                            )
                                        }

                                    } catch (e: Exception) {

                                        toolCallback(
                                            JSONObject()
                                                .put("success", false)
                                                .put(
                                                    "message",
                                                    "Database error: ${e.message}"
                                                )
                                                .toString()
                                        )
                                    }
                                }
                            }
                        }

                        else -> {
                            toolCallback(
                                JSONObject()
                                    .put("success", false)
                                    .put("message", "Unknown operation.")
                                    .toString()
                            )
                        }
                    }
                },

                callback = { response ->

                    // Re-enable the AI button.
                    aiButton.isEnabled = true
                    aiButton.text = "✨ Generate with AI"

                    // Display the response in the persistent response area.
                    aiResponseText.text = response
                    aiResponseText.visibility = View.VISIBLE

                    // A completed database operation starts a fresh conversation.
                    if (taskChanged) {
                        geminiService.resetConversation()
                    }

                    // Keep the conversation history for clarification questions.
                    // Clear the input after normal replies, but preserve it on API/network errors.
                    val requestFailed =
                        response.startsWith("API error") ||
                                response.startsWith("Network error") ||
                                response.startsWith("Response parsing error") ||
                                response.startsWith("Agent response parsing error")

                    if (!requestFailed || taskChanged) {
                        aiPromptInput.text.clear()
                    }
                }
            )
        }

        // Manual task saving.
        saveButton.setOnClickListener {

            val title = titleInput.text.toString().trim()
            val description = descriptionInput.text.toString().trim()
            val deadline = deadlineInput.text.toString().trim()

            if (title.isEmpty()) {

                titleInput.error = "Please enter a task title."

            } else if (deadline.isEmpty()) {

                deadlineInput.error = "Please select a deadline."

            } else if (!isValidDeadline(deadline)) {

                deadlineInput.error = "Please select a valid deadline."

            } else {

                lifecycleScope.launch {

                    try {
                        // Save task and retrieve its database ID.
                        val newTaskId = withContext(Dispatchers.IO) {
                            database.taskDao().insertTask(
                                Task(
                                    title = title,
                                    description = description,
                                    deadline = deadline
                                )
                            )
                        }

                        // Schedule deadline notifications.
                        NotificationHelper.scheduleTaskReminders(
                            this@AddTaskActivity,
                            newTaskId.toInt(),
                            title,
                            deadline
                        )

                        Toast.makeText(
                            this@AddTaskActivity,
                            "Task saved successfully!",
                            Toast.LENGTH_SHORT
                        ).show()

                        finish()

                    } catch (e: Exception) {

                        Toast.makeText(
                            this@AddTaskActivity,
                            "Error saving task: ${e.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }

        // Cancel.
        cancelButton.setOnClickListener {
            geminiService.resetConversation()
            finish()
        }
    }
}