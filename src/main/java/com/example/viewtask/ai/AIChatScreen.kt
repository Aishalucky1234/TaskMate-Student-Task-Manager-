package com.example.taskmate.ai

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AIChatScreen(
    messages: List<ChatMessage>,
    isLoading: Boolean,
    onSendMessage: (String) -> Unit
) {

    var input by remember {
        mutableStateOf("")
    }

    val listState = rememberLazyListState()

    // Automatically scroll to the latest message
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "TaskMate AI Assistant",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Your personal study assistant"
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Display chat messages
        LazyColumn(
            modifier = Modifier.weight(1f),
            state = listState
        ) {

            items(messages) { message ->

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),

                    horizontalArrangement =
                        if (message.isUser)
                            Arrangement.End
                        else
                            Arrangement.Start
                ) {

                    Surface(
                        color =
                            if (message.isUser)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.surfaceVariant,

                        shape = RoundedCornerShape(16.dp)
                    ) {

                        Text(
                            text = message.message,

                            color =
                                if (message.isUser)
                                    MaterialTheme.colorScheme.onPrimary
                                else
                                    MaterialTheme.colorScheme.onSurfaceVariant,

                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        // Loading indicator
        if (isLoading) {

            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth()
            )

            Text("AI is thinking...")
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Message input
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            OutlinedTextField(
                value = input,

                onValueChange = {
                    input = it
                },

                modifier = Modifier.weight(1f),

                placeholder = {
                    Text("Ask me anything...")
                },

                enabled = !isLoading
            )

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = {

                    val message = input.trim()

                    if (message.isNotEmpty()) {
                        onSendMessage(message)
                        input = ""
                    }
                },

                enabled = input.isNotBlank() && !isLoading
            ) {
                Text("Send")
            }
        }
    }
}