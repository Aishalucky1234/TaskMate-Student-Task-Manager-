
package com.example.taskmate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taskmate.ui.theme.TaskMateTheme

class FocusTimerActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            TaskMateTheme {
                FocusTimerScreen(
                    onBackClick = { finish() }
                )
            }
        }
    }
}

@Composable
fun FocusTimerScreen(onBackClick: () -> Unit) {

    var isFocusMode by remember { mutableStateOf(true) }
    var isRunning by remember { mutableStateOf(false) }

    val timerText = if (isFocusMode) "25:00" else "10:00"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // Back button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start
        ) {
            TextButton(onClick = onBackClick) {
                Text("← Back")
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        // Subtitle
        Text(
            text = "One task at a time. You've got this!",
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(30.dp))

        // Focus and Break buttons
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isFocusMode) {
                Button(onClick = {}) {
                    Text("Focus · 25 min")
                }
            } else {
                OutlinedButton(
                    onClick = {
                        isFocusMode = true
                        isRunning = false
                    }
                ) {
                    Text("Focus · 25 min")
                }
            }

            if (!isFocusMode) {
                Button(onClick = {}) {
                    Text("Break · 10 min")
                }
            } else {
                OutlinedButton(
                    onClick = {
                        isFocusMode = false
                        isRunning = false
                    }
                ) {
                    Text("Break · 10 min")
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        // Timer card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (isFocusMode) "FOCUS SESSION" else "BREAK TIME",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(15.dp))

                Text(
                    text = timerText,
                    fontSize = 58.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = if (isRunning) "Timer started" else "Ready when you are"
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        // Start and Reset buttons
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    isRunning = !isRunning
                }
            ) {
                Text(if (isRunning) "Pause" else "Start")
            }

            OutlinedButton(
                onClick = {
                    isRunning = false
                }
            ) {
                Text("Reset")
            }
        }

        Spacer(modifier = Modifier.height(25.dp))

        Text(
            text = "💡 Tip: Remove distractions and focus on one task.",
            fontSize = 14.sp
        )
    }
}
