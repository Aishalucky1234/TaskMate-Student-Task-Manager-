package com.example.taskmate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taskmate.ui.theme.TaskMateTheme

private val Lavender = Color(0xFF8179B8)
private val LightLavender = Color(0xFFEAE7F5)
private val BackgroundLavender = Color(0xFFF8F7FC)
private val DarkPurple = Color(0xFF494267)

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
            .background(BackgroundLavender)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = onBackClick,
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(
                    text = "←",
                    color = DarkPurple,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Normal
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = "Focus Timer",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = DarkPurple
            )
        }

        Spacer(modifier = Modifier.height(55.dp))

        // Focus and Break selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    LightLavender,
                    RoundedCornerShape(16.dp)
                )
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Button(
                onClick = {
                    isFocusMode = true
                    isRunning = false
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isFocusMode) Lavender else LightLavender,
                    contentColor = if (isFocusMode) Color.White else DarkPurple
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp
                )
            ) {
                Text("Focus · 25 min", fontSize = 13.sp)
            }

            Button(
                onClick = {
                    isFocusMode = false
                    isRunning = false
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (!isFocusMode) Lavender else LightLavender,
                    contentColor = if (!isFocusMode) Color.White else DarkPurple
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp
                )
            ) {
                Text("Break · 10 min", fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(45.dp))

        // Timer card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = LightLavender
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 3.dp
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (isFocusMode) "FOCUS SESSION" else "BREAK TIME",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = Lavender
                )

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = timerText,
                    fontSize = 64.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkPurple
                )
            }
        }

        Spacer(modifier = Modifier.height(35.dp))

        // Start/Pause and Reset
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    isRunning = !isRunning
                },
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Lavender,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = if (isRunning) "Pause" else "Start",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            OutlinedButton(
                onClick = {
                    isRunning = false
                },
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = DarkPurple
                )
            ) {
                Text("Reset", fontSize = 16.sp)
            }
        }
    }
}