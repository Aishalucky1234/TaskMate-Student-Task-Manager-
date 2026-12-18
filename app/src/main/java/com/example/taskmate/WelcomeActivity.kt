
package com.example.taskmate

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taskmate.ui.theme.TaskMateTheme

private val Lavender = Color(0xFF8179B8)
private val LightLavender = Color(0xFFF7F5FC)
private val DarkPurple = Color(0xFF494267)
private val SoftText = Color(0xFF77738A)

class WelcomeActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            TaskMateTheme {
                WelcomeScreen {
                    val intent = Intent(this, MainActivity::class.java)
                    startActivity(intent)
                }
            }
        }
    }
}

@Composable
fun WelcomeScreen(onGetStartedClick: () -> Unit) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        LightLavender,
                        Color.White,
                        Color(0xFFF0F3FF),
                        Color(0xFFF8F5FF),
                    )
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {

        // App name
        // App name at the top
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(Lavender, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "✓",
                    color = Color.White,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "✓",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier
                    .background(
                        Color(0xFF5865D8),
                        CircleShape
                    )
                    .padding(10.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = "TaskMate",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF3949AB)
            )
        }

        Spacer(modifier = Modifier.height(38.dp))
        Spacer(modifier = Modifier.height(35.dp))

        // Small task preview
        // Task checklist illustration
        WelcomeIllustration()

        Spacer(modifier = Modifier.height(38.dp))
        Spacer(modifier = Modifier.height(35.dp))

        // Welcome message
        Text(
            text = "Your goals,\nbeautifully organized.",
            fontWeight = FontWeight.Bold,
            color = Color(0xFF303F9F),
            textAlign = TextAlign.Center,
            lineHeight = 38.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Organize your tasks, plan your week, " +
                    "and make time for what matters.",
            fontSize = 15.sp,
            color = Color(0xFF777D96),
            textAlign = TextAlign.Center,
            lineHeight = 25.sp
        )

        Spacer(modifier = Modifier.height(36.dp))
        Spacer(modifier = Modifier.height(35.dp))

        // Get Started button
        Button(
            onClick = onGetStartedClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF5865D8)
            )
        ) {
            Text(
                text = "Get Started →",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "One task at a time. One step closer.",
            fontSize = 13.sp,
            color = Color(0xFF9299B0)
        )

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
fun WelcomeIllustration() {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .size(260.dp)
            .background(
                color = Color(0xFFECE8F7),
                shape = RoundedCornerShape(28.dp)
            )
            .padding(18.dp),
        contentAlignment = Alignment.Center
    ) {


        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 8.dp
            )
        ) {


            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                Text(
                    text = "MY DAILY TASKS",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF5865D8)
                )
            }



            Spacer(modifier = Modifier.height(18.dp))

            WelcomeTaskRow(
                task = "Complete assignments",
                done = true
            )

            Spacer(modifier = Modifier.height(15.dp))

            WelcomeTaskRow(
                task = "Review lecture notes",
                done = false
            )

            Spacer(modifier = Modifier.height(20.dp))

// Progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .background(
                        color = Color(0xFFE8EAF6),
                        shape = RoundedCornerShape(10.dp)
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.65f)
                        .fillMaxHeight()
                        .background(
                            color = Color(0xFF6574E8),
                            shape = RoundedCornerShape(10.dp)
                        )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Your progress is looking good!",
                fontSize = 11.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun WelcomeTaskRow(
    task: String,
    done: Boolean
) {

    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text = if (done) "✓" else "○",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = if (done) Color(0xFF27AE80)
            else Color(0xFF9AA2B8)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = task,
            fontSize = 13.sp,
            color = Color(0xFF41465C)
        )
    }
}
