package com.example.taskmate

import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Locale

class TaskAgentExecutor(
    private val taskDao: TaskDao
) {

    private fun validDeadline(value: String): Boolean {
        return try {
            val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            formatter.isLenient = false
            val date = formatter.parse(value)
            date != null && formatter.format(date) == value
        } catch (e: Exception) {
            false
        }
    }

    suspend fun execute(
        operation: String,
        args: JSONObject
    ): JSONObject {
        return try {
            when (operation) {
                "create_task" -> createTask(args)
                "update_task" -> updateTask(args)
                "update_task_status" -> updateTaskStatus(args)
                else -> result(false, "Unknown operation.")
            }
        } catch (e: Exception) {
            result(false, "Database error: ${e.message}")
        }
    }

    private suspend fun createTask(args: JSONObject): JSONObject {
        val title = args.optString("title").trim()
        val description = args.optString("description").trim()
        val deadline = args.optString("deadline").trim()

        if (title.isBlank()) {
            return result(false, "A task title is required.")
        }

        if (!validDeadline(deadline)) {
            return result(false, "Invalid deadline. Use a real date in dd/MM/yyyy format.")
        }

        taskDao.insertTask(
            Task(
                title = title,
                description = description,
                deadline = deadline
            )
        )

        return result(true, "Task '$title' was successfully created.")
    }

    private suspend fun updateTask(args: JSONObject): JSONObject {
        val taskTitle = args.optString("task_title").trim()

        val hasNewTitle = args.has("new_title")
        val hasDescription = args.has("description")
        val hasDeadline = args.has("deadline")

        if (taskTitle.isBlank()) {
            return result(false, "Please provide the existing task title.")
        }

        if (!hasNewTitle && !hasDescription && !hasDeadline) {
            return result(false, "No changes were provided.")
        }

        val matches = taskDao.getTasksByTitle(taskTitle)

        if (matches.isEmpty()) {
            return result(false, "No task was found with the title '$taskTitle'.")
        }

        if (matches.size > 1) {
            return result(false, "Multiple tasks have this title. Identify the correct task.")
        }

        val existing = matches.first()

        val newTitle = if (hasNewTitle) {
            args.optString("new_title").trim()
        } else existing.title

        val newDescription = if (hasDescription) {
            args.optString("description")
        } else existing.description

        val newDeadline = if (hasDeadline) {
            args.optString("deadline").trim()
        } else existing.deadline

        if (hasNewTitle && newTitle.isBlank()) {
            return result(false, "The new title cannot be empty.")
        }

        if (hasDeadline && !validDeadline(newDeadline)) {
            return result(false, "Invalid deadline. Use dd/MM/yyyy format.")
        }

        taskDao.updateTask(
            existing.copy(
                title = newTitle,
                description = newDescription,
                deadline = newDeadline
            )
        )

        return result(true, "Task '$taskTitle' was successfully updated.")
    }

    private suspend fun updateTaskStatus(args: JSONObject): JSONObject {
        val taskTitle = args.optString("task_title").trim()

        if (taskTitle.isBlank() || !args.has("completed")) {
            return result(false, "A task title and requested status are required.")
        }

        val matches = taskDao.getTasksByTitle(taskTitle)

        if (matches.isEmpty()) {
            return result(false, "No task was found with the title '$taskTitle'.")
        }

        if (matches.size > 1) {
            return result(false, "Multiple tasks have this title. Identify the correct task.")
        }

        val task = matches.first()
        val completed = args.getBoolean("completed")

        taskDao.updateTaskStatus(task.id, completed)

        return result(
            true,
            if (completed) {
                "Task '${task.title}' was marked as completed."
            } else {
                "Task '${task.title}' was moved back to pending."
            }
        )
    }

    private fun result(success: Boolean, message: String): JSONObject {
        return JSONObject()
            .put("success", success)
            .put("message", message)
    }
}