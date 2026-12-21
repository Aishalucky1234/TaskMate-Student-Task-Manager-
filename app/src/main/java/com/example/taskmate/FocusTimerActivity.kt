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
import kotlinx.coroutines.delay

private val Lavender = Color(0xFF8179B8)
private val LightLavender = Color(0xFFEAE7F5)
private val BackgroundLavender = Color(0xFFF8F7FC)
private val DarkPurple = Color(0xFF494267)

class FocusTimerActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TaskMateTheme { FocusTimerScreen(onBackClick = { finish() }) }
        }
    }
}

@Composable
fun FocusTimerScreen(onBackClick: () -> Unit) {
    var isFocusMode by remember { mutableStateOf(true) }
    var isRunning by remember { mutableStateOf(false) }
    val sessionDuration = if (isFocusMode) 25 * 60 else 10 * 60
    var remainingSeconds by remember { mutableIntStateOf(25 * 60) }

    LaunchedEffect(isRunning) {
        if (isRunning) {
            while (remainingSeconds > 0) {
                delay(1000L)
                remainingSeconds--
            }
            isRunning = false
        }
    }

    val timerText = String.format(java.util.Locale.US, "%02d:%02d", remainingSeconds / 60, remainingSeconds % 60)

    Column(
        modifier = Modifier.fillMaxSize().background(BackgroundLavender).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBackClick, contentPadding = PaddingValues(0.dp)) {
                Text("←", color = DarkPurple, fontSize = 34.sp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text("Focus Timer", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = DarkPurple)
        }
        Spacer(modifier = Modifier.height(55.dp))
        Row(
            modifier = Modifier.fillMaxWidth().background(LightLavender, RoundedCornerShape(16.dp)).padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Button(
                onClick = { isRunning = false; isFocusMode = true; remainingSeconds = 25 * 60 },
                modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isFocusMode) Lavender else LightLavender,
                    contentColor = if (isFocusMode) Color.White else DarkPurple
                ), elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
            ) { Text("Focus · 25 min", fontSize = 13.sp) }
            Button(
                onClick = { isRunning = false; isFocusMode = false; remainingSeconds = 10 * 60 },
                modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (!isFocusMode) Lavender else LightLavender,
                    contentColor = if (!isFocusMode) Color.White else DarkPurple
                ), elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
            ) { Text("Break · 10 min", fontSize = 13.sp) }
        }
        Spacer(modifier = Modifier.height(45.dp))
        Card(
            modifier = Modifier.fillMaxWidth().height(260.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = LightLavender),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    if (isFocusMode) "FOCUS SESSION" else "BREAK TIME",
                    fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, color = Lavender
                )
                Spacer(modifier = Modifier.height(22.dp))
                Text(timerText, fontSize = 64.sp, fontWeight = FontWeight.Bold, color = DarkPurple)
                if (remainingSeconds == 0) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Session completed!", color = Lavender, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(modifier = Modifier.height(35.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { if (remainingSeconds > 0) isRunning = !isRunning },
                modifier = Modifier.weight(1f).height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Lavender, contentColor = Color.White)
            ) {
                Text(
                    when { isRunning -> "Pause"; remainingSeconds == 0 -> "Completed"; remainingSeconds < sessionDuration -> "Resume"; else -> "Start" },
                    fontSize = 16.sp, fontWeight = FontWeight.SemiBold
                )
            }
            OutlinedButton(
                onClick = { isRunning = false; remainingSeconds = sessionDuration },
                modifier = Modifier.weight(1f).height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = DarkPurple)
            ) { Text("Reset", fontSize = 16.sp) }
        }
    }
}
