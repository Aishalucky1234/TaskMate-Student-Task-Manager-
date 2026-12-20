package com.example.taskmate.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

class GeminiService(
    private val apiKey: String
) {

    private val client = OkHttpClient()

    private val model = "gemini-2.5-flash"

    // Instructions for the AI assistant
    private val systemPrompt = """
        You are TaskMate AI Assistant.

        Help students manage their tasks,
        organize study schedules and improve productivity.

        Give clear and helpful answers.

        Use the provided task information
        when answering questions about tasks.

        Consider task priority and deadlines
        when recommending which task to complete first.

        Priority levels:
        - High: Very important tasks that need attention first.
        - Medium: Tasks with normal importance.
        - Low: Tasks with lower importance.

        Generally, recommend High priority tasks before Medium
        and Low priority tasks.

        However, also consider deadlines.
        A task with an approaching deadline may need attention
        even if its priority is Medium or Low.

        When the user asks about urgent tasks,
        consider both priority and deadline.

        Never invent task information.
        Only use the task information provided by the app.
    """.trimIndent()

    suspend fun sendMessage(
        userMessage: String,
        taskContext: String,
        history: List<ChatMessage>
    ): String = withContext(Dispatchers.IO) {

        try {

            val contents = JSONArray()

            // Add previous conversation history
            history.forEach { message ->

                val parts = JSONArray()

                parts.put(
                    JSONObject().put("text", message.message)
                )

                contents.put(
                    JSONObject()
                        .put(
                            "role",
                            if (message.isUser) "user" else "model"
                        )
                        .put("parts", parts)
                )
            }

            // Add current user message and task information
            val currentParts = JSONArray()

            currentParts.put(
                JSONObject().put(
                    "text",
                    """
                    Task Information:
                    $taskContext

                    User Question:
                    $userMessage
                    """.trimIndent()
                )
            )

            contents.put(
                JSONObject()
                    .put("role", "user")
                    .put("parts", currentParts)
            )

            // Prepare request JSON
            val requestJson = JSONObject()

            requestJson.put(
                "system_instruction",
                JSONObject().put(
                    "parts",
                    JSONArray().put(
                        JSONObject().put("text", systemPrompt)
                    )
                )
            )

            requestJson.put("contents", contents)

            val body = requestJson.toString()
                .toRequestBody(
                    "application/json".toMediaType()
                )

            // Create API request
            val request = Request.Builder()
                .url(
                    "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent"
                )
                .addHeader("x-goog-api-key", apiKey)
                .post(body)
                .build()

            // Execute request
            client.newCall(request).execute().use { response ->

                val result = response.body?.string()

                if (!response.isSuccessful) {
                    return@withContext "API Error: ${response.code} - ${response.message}"
                }

                val json = JSONObject(result ?: "{}")

                // Extract Gemini response
                val candidates = json.optJSONArray("candidates")

                if (candidates == null || candidates.length() == 0) {
                    return@withContext "Gemini did not return a response."
                }

                val content = candidates
                    .getJSONObject(0)
                    .optJSONObject("content")

                val parts = content?.optJSONArray("parts")

                if (parts == null || parts.length() == 0) {
                    return@withContext "No response text was found."
                }

                parts.getJSONObject(0).optString(
                    "text",
                    "No response available."
                )
            }

        } catch (e: Exception) {

            "Error: ${e.message ?: "Unknown error"}"
        }
    }
}