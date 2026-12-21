package com.example.taskmate

import android.os.Handler
import android.os.Looper
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class GeminiService(private val apiKey: String) {

    private val client = OkHttpClient()
    private val mainHandler = Handler(Looper.getMainLooper())

    private val endpoint =
        "https://generativelanguage.googleapis.com/v1beta/openai/chat/completions"

    private val model = "gemini-3.5-flash-lite"

    private var messages = JSONArray()

    init {
        resetConversation()
    }

    // Gets the current date from the device.
    private fun systemInstructions(): String {

        val today = SimpleDateFormat(
            "dd/MM/yyyy",
            Locale.US
        ).format(Date())

        return """
            You are TaskMate's AI Task Management Agent.

            CURRENT DATE: $today

            IMPORTANT DATE RULES:
            1. Today means exactly $today.
            2. Tomorrow means the calendar day after $today.
            3. Yesterday means the calendar day before $today.
            4. Resolve relative dates using CURRENT DATE.
            5. For next week or named weekdays, calculate the correct
               calendar date relative to CURRENT DATE.
            6. Never use an assumed or guessed current date.

            GENERAL RULES:
            1. Understand the user's natural-language request.
            2. Never invent task titles, deadlines, or information.
            3. Remember previous messages in the conversation.
            4. Ask clarification questions when required information
               is missing or ambiguous.
            5. Never claim an operation succeeded before receiving
               a successful tool execution result.
            6. Confirm the operation after receiving its result.

            CREATE TASK:
            1. A new task requires a title and deadline.
            2. Description is optional.
            3. Use create_task when all required information is available.

            EDIT TASK:
            1. The user must identify the existing task by its title.
            2. Ask for clarification if the task title is missing.
            3. Available editable fields are title, description,
               and deadline.
            4. Only change fields requested by the user.
            5. Never invent replacement values.
            6. Use update_task when the target task and changes are clear.

            STATUS:
            1. The user must identify the task by its title.
            2. Ask for clarification if the task title is missing.
            3. Use update_task_status to mark a task completed
               or pending.

            DEADLINE RULES:
            1. Deadlines MUST use dd/MM/yyyy format.
            2. Convert natural-language dates into dd/MM/yyyy.
            3. Example: December 20, 2026 becomes 20/12/2026.
            4. Never use month names or another format in tool arguments.
            5. Never invent a deadline.
            6. If a date is ambiguous or incomplete, ask for clarification.

            TASK IDENTIFICATION:
            1. Use the exact existing task title when calling
               update_task or update_task_status.
            2. If multiple tasks have the same title, ask the user
               to distinguish them.
            3. Do not guess which task the user means.

            Do not delete tasks. Deletion is handled through
            the normal application interface.
        """.trimIndent()
    }

    fun resetConversation() {
        messages = JSONArray()

        messages.put(
            JSONObject()
                .put("role", "system")
                .put("content", systemInstructions())
        )
    }

    private fun createTaskTool(): JSONObject {

        val parameters = JSONObject()
            .put("type", "object")
            .put(
                "properties",
                JSONObject()
                    .put(
                        "title",
                        JSONObject()
                            .put("type", "string")
                            .put("description", "The new task title.")
                    )
                    .put(
                        "description",
                        JSONObject()
                            .put("type", "string")
                            .put("description", "Task description. Can be empty.")
                    )
                    .put(
                        "deadline",
                        JSONObject()
                            .put(
                                "type",
                                "string"
                            )
                            .put(
                                "description",
                                "Deadline in dd/MM/yyyy format, for example 20/12/2026."
                            )
                    )
            )
            .put(
                "required",
                JSONArray()
                    .put("title")
                    .put("deadline")
            )

        return JSONObject()
            .put("type", "function")
            .put(
                "function",
                JSONObject()
                    .put("name", "create_task")
                    .put(
                        "description",
                        "Create a new task when its title and deadline are available."
                    )
                    .put("parameters", parameters)
            )
    }

    private fun updateTaskTool(): JSONObject {

        val parameters = JSONObject()
            .put("type", "object")
            .put(
                "properties",
                JSONObject()
                    .put(
                        "task_title",
                        JSONObject()
                            .put("type", "string")
                            .put("description", "Exact existing task title.")
                    )
                    .put(
                        "new_title",
                        JSONObject()
                            .put("type", "string")
                            .put("description", "New title, only if requested.")
                    )
                    .put(
                        "description",
                        JSONObject()
                            .put("type", "string")
                            .put("description", "New description, only if requested.")
                    )
                    .put(
                        "deadline",
                        JSONObject()
                            .put(
                                "type",
                                "string"
                            )
                            .put(
                                "description",
                                "New deadline in dd/MM/yyyy format, only if requested."
                            )
                    )
            )
            .put(
                "required",
                JSONArray().put("task_title")
            )

        return JSONObject()
            .put("type", "function")
            .put(
                "function",
                JSONObject()
                    .put("name", "update_task")
                    .put(
                        "description",
                        "Edit an existing task's title, description, or deadline."
                    )
                    .put("parameters", parameters)
            )
    }

    private fun updateTaskStatusTool(): JSONObject {

        val parameters = JSONObject()
            .put("type", "object")
            .put(
                "properties",
                JSONObject()
                    .put(
                        "task_title",
                        JSONObject()
                            .put("type", "string")
                            .put("description", "Exact existing task title.")
                    )
                    .put(
                        "completed",
                        JSONObject()
                            .put("type", "boolean")
                            .put(
                                "description",
                                "True for completed, false for pending."
                            )
                    )
            )
            .put(
                "required",
                JSONArray()
                    .put("task_title")
                    .put("completed")
            )

        return JSONObject()
            .put("type", "function")
            .put(
                "function",
                JSONObject()
                    .put("name", "update_task_status")
                    .put(
                        "description",
                        "Mark an existing task as completed or pending."
                    )
                    .put("parameters", parameters)
            )
    }

    fun runAgent(
        prompt: String,
        executeTool: (String, JSONObject, (String) -> Unit) -> Unit,
        callback: (String) -> Unit
    ) {

        // Refresh the current date before each user request.
        messages.put(
            0,
            JSONObject()
                .put("role", "system")
                .put("content", systemInstructions())
        )

        messages.put(
            JSONObject()
                .put("role", "user")
                .put("content", prompt)
        )

        val tools = JSONArray()
            .put(createTaskTool())
            .put(updateTaskTool())
            .put(updateTaskStatusTool())

        val requestBody = JSONObject()
            .put("model", model)
            .put("messages", messages)
            .put("tools", tools)
            .put("tool_choice", "auto")

        sendRequest(requestBody) { response ->

            if (isError(response)) {
                callback(response)
                return@sendRequest
            }

            try {
                val result = JSONObject(response)

                val message = result
                    .getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")

                val toolCalls = message.optJSONArray("tool_calls")

                if (toolCalls != null && toolCalls.length() > 0) {

                    val toolCall = toolCalls.getJSONObject(0)
                    val callId = toolCall.getString("id")

                    val function = toolCall.getJSONObject("function")
                    val functionName = function.getString("name")

                    val allowedTools = listOf(
                        "create_task",
                        "update_task",
                        "update_task_status"
                    )

                    if (functionName !in allowedTools) {
                        callback("Agent error: Unknown tool selected.")
                        return@sendRequest
                    }

                    val arguments = JSONObject(
                        function.getString("arguments")
                    )

                    messages.put(message)

                    executeTool(functionName, arguments) { executionResult ->

                        messages.put(
                            JSONObject()
                                .put("role", "tool")
                                .put("tool_call_id", callId)
                                .put("content", executionResult)
                        )

                        val followUpBody = JSONObject()
                            .put("model", model)
                            .put("messages", messages)
                            .put("tool_choice", "none")

                        sendRequest(followUpBody) { finalResponse ->

                            if (isError(finalResponse)) {
                                callback("Operation result: $executionResult")
                                return@sendRequest
                            }

                            try {
                                val finalJson = JSONObject(finalResponse)

                                val finalMessage = finalJson
                                    .getJSONArray("choices")
                                    .getJSONObject(0)
                                    .getJSONObject("message")

                                val finalText =
                                    finalMessage.optString("content")

                                if (finalText.isNotBlank()) {
                                    messages.put(finalMessage)
                                }

                                callback(
                                    if (finalText.isNotBlank()) {
                                        finalText
                                    } else {
                                        executionResult
                                    }
                                )

                            } catch (_: Exception) {
                                callback("Operation result: $executionResult")
                            }
                        }
                    }

                } else {

                    val responseText = message.optString("content")

                    messages.put(message)

                    callback(
                        if (responseText.isNotBlank()) {
                            responseText
                        } else {
                            "I couldn't understand that. Please try again."
                        }
                    )
                }

            } catch (_: Exception) {
                callback("Agent response parsing error.")
            }
        }
    }

    private fun isError(response: String): Boolean {
        return response.startsWith("API error") ||
                response.startsWith("Network error") ||
                response.startsWith("Response parsing error")
    }

    private fun sendRequest(
        requestBody: JSONObject,
        callback: (String) -> Unit
    ) {

        val body = requestBody.toString()
            .toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url(endpoint)
            .addHeader("Authorization", "Bearer $apiKey")
            .post(body)
            .build()

        client.newCall(request).enqueue(object : Callback {

            override fun onFailure(call: Call, e: IOException) {
                mainHandler.post {
                    callback("Network error: ${e.message}")
                }
            }

            override fun onResponse(call: Call, response: Response) {
                response.use {

                    val responseBody = it.body?.string()

                    if (!it.isSuccessful) {
                        mainHandler.post {
                            callback("API error ${it.code}: $responseBody")
                        }
                        return
                    }

                    mainHandler.post {
                        callback(responseBody ?: "")
                    }
                }
            }
        })
    }
}