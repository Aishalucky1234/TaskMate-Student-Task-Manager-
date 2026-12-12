
package com.example.viewtask.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.example.viewtask.BuildConfig

class AIChatActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Connect Gemini API
        val gemini = GeminiService(
            BuildConfig.GEMINI_API_KEY
        )

        setContent {

            // Store conversation messages
            val messages = remember {
                mutableStateListOf<ChatMessage>()
            }

            // Loading state
            var loading by remember {
                mutableStateOf(false)
            }

            AIChatScreen(
                messages = messages,
                isLoading = loading,

                onSendMessage = { userMessage ->

                    if (!loading) {

                        // Add user message
                        messages.add(
                            ChatMessage(
                                message = userMessage,
                                isUser = true
                            )
                        )

                        // Save previous conversation
                        val history = messages
                            .dropLast(1)
                            .toList()

                        loading = true

                        lifecycleScope.launch {

                            try {

                                // Send message to Gemini
                                val response = gemini.sendMessage(
                                    userMessage = userMessage,

                                    taskContext = """
                                        TaskMate task information
                                        will be connected to Room Database.
                                    """.trimIndent(),

                                    history = history
                                )

                                // Add AI response
                                messages.add(
                                    ChatMessage(
                                        message = response,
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