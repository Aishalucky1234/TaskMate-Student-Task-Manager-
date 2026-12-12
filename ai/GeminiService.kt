package com.example.viewtask.ai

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

    private val systemPrompt = """
        You are TaskMate AI Assistant.

        Help students manage their tasks,
        organize study schedules and improve productivity.

        Give clear and helpful answers.
        Never invent task information.
    """.trimIndent()

    suspend fun sendMessage(
        userMessage: String,
        taskContext: String,
        history: List<ChatMessage>
    ): String = withContext(Dispatchers.IO) {

        try {

            val contents = JSONArray()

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

            val currentParts = JSONArray()

            currentParts.put(
                JSONObject().put(
                    "text",
                    """
                    Tasks:
                    $taskContext

                    User question:
                    $userMessage
                    """.trimIndent()
                )
            )

            contents.put(
                JSONObject()
                    .put("role", "user")
                    .put("parts", currentParts)
            )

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

            val request = Request.Builder()
                .url(
                    "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent"
                )
                .addHeader("x-goog-api-key", apiKey)
                .post(body)
                .build()

            client.newCall(request).execute().use { response ->

                val result = response.body?.string()

                if (!response.isSuccessful) {
                    return@withContext "API Error: ${response.code}"
                }

                val json = JSONObject(result ?: "{}")

                json.getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")
            }

        } catch (e: Exception) {

            "Error: ${e.message}"
        }
    }
}