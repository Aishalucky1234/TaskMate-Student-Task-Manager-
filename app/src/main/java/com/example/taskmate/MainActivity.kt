
package com.example.taskmate

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taskmate.ui.theme.TaskMateTheme
import androidx.compose.ui.graphics.Brush

// ------------------------------------
// TASKMATE COLOR PALETTE
// ------------------------------------

private val Purple = Color(0xFF8179B8)
private val LightPurple = Color(0xFFA69DCE)
private val DarkPurple = Color(0xFF42405F)

private val BackgroundColor = Color(0xFFF7F5FC)
private val CardPurple = Color(0xFFF0EBF8)
private val SoftPurple = Color(0xFFE5DCF2)

// Teddy bear colors
private val BearWhite = Color(0xFFFFFCFF)
private val BearOutline = Color(0xFF8B78B3)
private val BearSideShade = Color(0xFFD1C4E3)
private val BearDeepShade = Color(0xFFB7A5D2)
private val PinkCheeks = Color(0xFFF5C9D7)
private val BearMuzzle = Color(0xFFFFF3F8)


// ------------------------------------
// MAIN ACTIVITY
// ------------------------------------

import android.content.Intent
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val taskDao = TaskDatabase
            .getDatabase(applicationContext)
            .taskDao()

        setContent {
            TaskMateHomeScreen(
                onBackClick = {
                    val intent = Intent(this, WelcomeActivity::class.java)
                    startActivity(intent)
                    finish()
                }
            )
            TaskMateTheme {

                val tasks by taskDao.getAllTasks()
                    .collectAsState(initial = emptyList())

                TaskMateHomeScreen(
                    tasks = tasks,

                    onBackClick = {
                        finish()
                    },

                    onAddTaskClick = {
                        startActivity(
                            Intent(
                                this@MainActivity,
                                AddTaskActivity::class.java
                            )
                        )
                    },

                    onViewTasksClick = {
                        startActivity(
                            Intent(
                                this@MainActivity,
                                ViewTasksActivity::class.java
                            )
                        )
                    },

                    onPlannerClick = {
                        startActivity(
                            Intent(
                                this@MainActivity,
                                WeeklyPlannerActivity::class.java
                            )
                        )
                    },

                    onFocusClick = {
                        startActivity(
                            Intent(
                                this@MainActivity,
                                FocusTimerActivity::class.java
                            )
                        )
                    },

                    onSettingsClick = {
                        startActivity(
                            Intent(
                                this@MainActivity,
                                NotificationSettingsActivity::class.java
                            )
                        )
                    }
                )
            }
        }
    }
}


// ------------------------------------
// HOME SCREEN
// ------------------------------------

@Composable
fun TaskMateHomeScreen(
    tasks: List<Task>,
    onBackClick: () -> Unit,
    onAddTaskClick: () -> Unit,
    onViewTasksClick: () -> Unit,
    onPlannerClick: () -> Unit,
    onFocusClick: () -> Unit,
    onSettingsClick: () -> Unit
) {

    val totalTasks = tasks.size
    val completedTasks = tasks.count { it.isCompleted }
    val pendingTasks = totalTasks - completedTasks

    val progress = if (totalTasks == 0) {
        0f
    } else {
        completedTasks.toFloat() / totalTasks
    }

fun TaskMateHomeScreen(onBackClick: () -> Unit) {
    Scaffold(
        containerColor = BackgroundColor,
        modifier = Modifier.fillMaxSize()
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
        ) {

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {

                Spacer(modifier = Modifier.height(12.dp))

                // Back button
                Button(
                    onClick = onBackClick,
                    shape = RoundedCornerShape(30.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Purple
                    )
                ) {
                    Text("← Back", fontSize = 15.sp)
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Welcome heading
                Text(
                    text = "A Fresh Start, A Brighter Day ☀️",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Purple
                )

                Spacer(modifier = Modifier.height(7.dp))
            Button(
                onClick = onBackClick
            ) {
                Text(text = "← Back")
            }
            Text(
                text = "TaskMate",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = Color(color =(0xFF6750A4))
            )

                Text(
                    text = "Small steps today, big achievements tomorrow.",
                    fontSize = 14.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Statistics
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    SummaryCard(
                        title = "Total",
                        count = totalTasks.toString(),
                        color = Color(0xFF594B91),
                        modifier = Modifier.weight(1f)
                    )

                    SummaryCard(
                        title = "Pending",
                        count = pendingTasks.toString(),
                        color = Color(0xFFEF8B32),
                        modifier = Modifier.weight(1f)
                    )

                    SummaryCard(
                        title = "Done",
                        count = completedTasks.toString(),
                        color = Color(0xFF38834A),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Productivity card
                ProductivityCard(
                    totalTasks = totalTasks,
                    completedTasks = completedTasks,
                    progress = progress
                )

                Spacer(modifier = Modifier.height(24.dp))

                // My Tasks
                Text(
                    text = "My Tasks  ♡",
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkPurple
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onViewTasksClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                    shape = RoundedCornerShape(30.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Purple
                    )
                ) {
                    Text(
                        text = "♡  View All Tasks  →",
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Add Task
                Button(
                    onClick = onAddTaskClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                    shape = RoundedCornerShape(30.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LightPurple
                    )
                ) {
                    Text(
                        text = "+ Add Task",
                        fontSize = 17.sp
                    )
                }

                Spacer(modifier = Modifier.height(15.dp))

                // Sleeping teddy bear
                SleepingBearDecoration(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(155.dp)
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = "One task at a time. One step closer.",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    fontSize = 13.sp,
                    color = Purple
                )

                Spacer(modifier = Modifier.height(18.dp))
            }

            // Bottom navigation
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        CardPurple,
                        RoundedCornerShape(
                            topStart = 22.dp,
                            topEnd = 22.dp
                        )
                    )
                    .padding(vertical = 15.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {

                NavigationItem(
                    icon = {
                        Icon(
                            Icons.Default.Home,
                            contentDescription = "Home",
                            tint = Purple
                        )
                    },
                    label = "Home",
                    onClick = {}
                )

                NavigationItem(
                    icon = {
                        Icon(
                            Icons.Default.DateRange,
                            contentDescription = "Planner",
                            tint = Purple
                        )
                    },
                    label = "Planner",
                    onClick = onPlannerClick
                )

                NavigationItem(
                    icon = {
                        Icon(
                            Icons.Default.Timer,
                            contentDescription = "Focus",
                            tint = Purple
                        )
                    },
                    label = "Focus",
                    onClick = onFocusClick
                )

                NavigationItem(
                    icon = {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = Purple
                        )
                    },
                    label = "Settings",
                    onClick = onSettingsClick
                )
            }
        }
    }
}


// ------------------------------------
// PRODUCTIVITY CARD
// ------------------------------------

@Composable
fun ProductivityCard(
    totalTasks: Int,
    completedTasks: Int,
    progress: Float
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(25.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardPurple
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {

        Column(
            modifier = Modifier.padding(18.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Your Productivity Journey",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkPurple
                )

                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = SoftPurple
                ) {
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        modifier = Modifier.padding(
                            horizontal = 13.dp,
                            vertical = 9.dp
                        ),
                        color = Purple,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Every completed task brings you closer to your goals!",
                fontSize = 13.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(16.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(9.dp),
                color = Purple,
                trackColor = SoftPurple
            )

            Spacer(modifier = Modifier.height(13.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = "$completedTasks tasks completed out of $totalTasks",
                        fontSize = 13.sp,
                        color = DarkPurple
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        shape = RoundedCornerShape(25.dp),
                        color = SoftPurple
                    ) {

                        Text(
                            text = when {
                                totalTasks == 0 ->
                                    "♡ Start your journey!"

                                completedTasks == totalTasks ->
                                    "Amazing! All tasks done!"

                                completedTasks > 0 ->
                                    "Great progress! Keep going!"

                                else ->
                                    "One step at a time!"
                            },
                            modifier = Modifier.padding(
                                horizontal = 10.dp,
                                vertical = 9.dp
                            ),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = DarkPurple
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Sitting teddy bear with shaded sides
                SittingTeddyBear(
                    modifier = Modifier.size(120.dp)
                )
            }
        }
    }
}


// ------------------------------------
// SITTING TEDDY BEAR
// ------------------------------------

@Composable
fun SittingTeddyBear(
    modifier: Modifier = Modifier
) {

    Canvas(modifier = modifier) {

        val w = size.width
        val h = size.height

        fun p(x: Float, y: Float) =
            Offset(w * x, h * y)

        // Body outer outline
        drawOval(
            color = BearOutline,
            topLeft = p(0.20f, 0.47f),
            size = Size(w * 0.60f, h * 0.47f)
        )

        // Darker side shading
        drawOval(
            color = BearSideShade,
            topLeft = p(0.24f, 0.49f),
            size = Size(w * 0.52f, h * 0.43f)
        )

        // Main white body
        drawOval(
            color = BearWhite,
            topLeft = p(0.29f, 0.50f),
            size = Size(w * 0.42f, h * 0.40f)
        )

        // Feet outlines
        drawCircle(
            color = BearOutline,
            radius = w * 0.15f,
            center = p(0.30f, 0.87f)
        )

        drawCircle(
            color = BearSideShade,
            radius = w * 0.125f,
            center = p(0.30f, 0.86f)
        )

        drawCircle(
            color = BearWhite,
            radius = w * 0.105f,
            center = p(0.30f, 0.85f)
        )

        drawCircle(
            color = BearOutline,
            radius = w * 0.15f,
            center = p(0.70f, 0.87f)
        )

        drawCircle(
            color = BearSideShade,
            radius = w * 0.125f,
            center = p(0.70f, 0.86f)
        )

        drawCircle(
            color = BearWhite,
            radius = w * 0.105f,
            center = p(0.70f, 0.85f)
        )

        // Ears
        drawCircle(
            BearOutline,
            w * 0.16f,
            p(0.28f, 0.22f)
        )

        drawCircle(
            BearSideShade,
            w * 0.125f,
            p(0.28f, 0.22f)
        )

        drawCircle(
            BearWhite,
            w * 0.095f,
            p(0.28f, 0.22f)
        )

        drawCircle(
            BearOutline,
            w * 0.16f,
            p(0.72f, 0.22f)
        )

        drawCircle(
            BearSideShade,
            w * 0.125f,
            p(0.72f, 0.22f)
        )

        drawCircle(
            BearWhite,
            w * 0.095f,
            p(0.72f, 0.22f)
        )

        // Head outline and shading
        drawCircle(
            BearOutline,
            w * 0.345f,
            p(0.50f, 0.39f)
        )

        drawCircle(
            BearSideShade,
            w * 0.315f,
            p(0.50f, 0.39f)
        )

        drawCircle(
            BearWhite,
            w * 0.285f,
            p(0.50f, 0.38f)
        )

        // Muzzle
        drawOval(
            color = BearMuzzle,
            topLeft = p(0.39f, 0.40f),
            size = Size(w * 0.22f, h * 0.16f)
        )

        // Eyes
        drawCircle(
            DarkPurple,
            w * 0.019f,
            p(0.40f, 0.37f)
        )

        drawCircle(
            DarkPurple,
            w * 0.019f,
            p(0.60f, 0.37f)
        )

        // Pink cheeks
        drawCircle(
            PinkCheeks,
            w * 0.052f,
            p(0.34f, 0.45f)
        )

        drawCircle(
            PinkCheeks,
            w * 0.052f,
            p(0.66f, 0.45f)
        )

        // Nose
        drawCircle(
            BearOutline,
            w * 0.025f,
            p(0.50f, 0.43f)
        )

        // Smile
        drawLine(
            BearOutline,
            p(0.50f, 0.45f),
            p(0.50f, 0.48f),
            strokeWidth = w * 0.012f,
            cap = StrokeCap.Round
        )

        drawLine(
            BearOutline,
            p(0.50f, 0.48f),
            p(0.46f, 0.49f),
            strokeWidth = w * 0.012f,
            cap = StrokeCap.Round
        )

        drawLine(
            BearOutline,
            p(0.50f, 0.48f),
            p(0.54f, 0.49f),
            strokeWidth = w * 0.012f,
            cap = StrokeCap.Round
        )

        // Purple heart
        val heart = Path().apply {
            moveTo(w * 0.50f, h * 0.78f)

            cubicTo(
                w * 0.38f, h * 0.68f,
                w * 0.31f, h * 0.60f,
                w * 0.40f, h * 0.57f
            )

            cubicTo(
                w * 0.46f, h * 0.55f,
                w * 0.50f, h * 0.62f,
                w * 0.50f, h * 0.62f
            )

            cubicTo(
                w * 0.55f, h * 0.55f,
                w * 0.67f, h * 0.55f,
                w * 0.63f, h * 0.65f
            )

            cubicTo(
                w * 0.61f, h * 0.70f,
                w * 0.55f, h * 0.75f,
                w * 0.50f, h * 0.78f
            )

            close()
        }

        drawPath(
            path = heart,
            color = Purple
        )

        // Arms / paws
        drawCircle(
            BearOutline,
            w * 0.12f,
            p(0.34f, 0.66f)
        )

        drawCircle(
            BearWhite,
            w * 0.095f,
            p(0.34f, 0.65f)
        )

        drawCircle(
            BearOutline,
            w * 0.12f,
            p(0.66f, 0.66f)
        )

        drawCircle(
            BearWhite,
            w * 0.095f,
            p(0.66f, 0.65f)
        )
    }
}


// ------------------------------------
// SLEEPING TEDDY BEAR
// ------------------------------------



@Composable
fun SleepingBearDecoration(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {

        val side = minOf(size.width, size.height)
        val left = (size.width - side) / 2f
        val top = (size.height - side) / 2f

        fun p(x: Float, y: Float) =
            Offset(left + side * x, top + side * y)

        // Main heart shape
        val heart = Path().apply {
            moveTo(p(0.50f, 0.73f).x, p(0.50f, 0.73f).y)

            cubicTo(
                p(0.39f, 0.62f).x, p(0.39f, 0.62f).y,
                p(0.18f, 0.45f).x, p(0.18f, 0.45f).y,
                p(0.29f, 0.32f).x, p(0.29f, 0.32f).y
            )

            cubicTo(
                p(0.39f, 0.19f).x, p(0.39f, 0.19f).y,
                p(0.49f, 0.32f).x, p(0.49f, 0.32f).y,
                p(0.50f, 0.43f).x, p(0.50f, 0.43f).y
            )

            cubicTo(
                p(0.53f, 0.30f).x, p(0.53f, 0.30f).y,
                p(0.65f, 0.19f).x, p(0.65f, 0.19f).y,
                p(0.73f, 0.32f).x, p(0.73f, 0.32f).y
            )

            cubicTo(
                p(0.83f, 0.46f).x, p(0.83f, 0.46f).y,
                p(0.63f, 0.63f).x, p(0.63f, 0.63f).y,
                p(0.50f, 0.73f).x, p(0.50f, 0.73f).y
            )

            close()
        }

        // Soft shadow behind the heart
        drawPath(
            path = heart,
            color = BearDeepShade,
            style = Stroke(
                width = side * 0.045f,
                cap = StrokeCap.Round,
                join = androidx.compose.ui.graphics.StrokeJoin.Round
            )
        )

        // Soft lavender filling
        drawPath(
            path = heart,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFF8F3FF),
                    Color(0xFFE5D8F5),
                    Color(0xFFC8B6E5)
                ),
                start = p(0.25f, 0.20f),
                end = p(0.75f, 0.80f)
            )
        )

        // Thick dark-purple outline
        drawPath(
            path = heart,
            color = BearOutline,
            style = Stroke(
                width = side * 0.024f,
                cap = StrokeCap.Round,
                join = androidx.compose.ui.graphics.StrokeJoin.Round
            )
        )

        // Reflection on the left side
        val reflection = Path().apply {
            moveTo(p(0.30f, 0.34f).x, p(0.30f, 0.34f).y)

            cubicTo(
                p(0.26f, 0.39f).x, p(0.26f, 0.39f).y,
                p(0.29f, 0.45f).x, p(0.29f, 0.45f).y,
                p(0.34f, 0.49f).x, p(0.34f, 0.49f).y
            )
        }

        drawPath(
            path = reflection,
            color = Color.White,
            style = Stroke(
                width = side * 0.025f,
                cap = StrokeCap.Round
            )
        )

        // Small glossy highlight
        drawCircle(
            color = Color.White.copy(alpha = 0.85f),
            radius = side * 0.018f,
            center = p(0.37f, 0.29f)
        )

        drawCircle(
            color = Color.White.copy(alpha = 0.65f),
            radius = side * 0.010f,
            center = p(0.41f, 0.27f)
        )

        // Decorative curved line underneath
        val flourish = Path().apply {
            moveTo(p(0.13f, 0.73f).x, p(0.13f, 0.73f).y)

            cubicTo(
                p(0.28f, 0.89f).x, p(0.28f, 0.89f).y,
                p(0.42f, 0.86f).x, p(0.42f, 0.86f).y,
                p(0.50f, 0.73f).x, p(0.50f, 0.73f).y
            )

            cubicTo(
                p(0.58f, 0.86f).x, p(0.58f, 0.86f).y,
                p(0.72f, 0.89f).x, p(0.72f, 0.89f).y,
                p(0.87f, 0.73f).x, p(0.87f, 0.73f).y
            )
        }

        // Shadow under flourish
        drawPath(
            path = flourish,
            color = BearDeepShade,
            style = Stroke(
                width = side * 0.040f,
                cap = StrokeCap.Round
            )
        )

        // Thick lavender flourish
        drawPath(
            path = flourish,
            color = BearOutline,
            style = Stroke(
                width = side * 0.023f,
                cap = StrokeCap.Round
            )
        )

        // Tiny shine on the flourish
        drawLine(
            color = Color.White.copy(alpha = 0.8f),
            start = p(0.22f, 0.78f),
            end = p(0.31f, 0.83f),
            strokeWidth = side * 0.008f,
            cap = StrokeCap.Round
        )

        // Decorative sparkles
        drawLine(
            color = BearDeepShade,
            start = p(0.79f, 0.13f),
            end = p(0.85f, 0.07f),
            strokeWidth = side * 0.025f,
            cap = StrokeCap.Round
        )

        drawLine(
            color = BearDeepShade,
            start = p(0.76f, 0.09f),
            end = p(0.87f, 0.18f),
            strokeWidth = side * 0.025f,
            cap = StrokeCap.Round
        )

        drawCircle(
            color = LightPurple,
            radius = side * 0.018f,
            center = p(0.88f, 0.34f)
        )
    }
}




// ------------------------------------
// STATISTICS CARD
// ------------------------------------

@Composable
fun SummaryCard(
    title: String,
    count: String,
    color: Color,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    vertical = 18.dp,
                    horizontal = 8.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = count,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = title,
                fontSize = 13.sp,
                color = Color.Gray
            )
        }
    }
}


// ------------------------------------
// BOTTOM NAVIGATION
// ------------------------------------

@Composable
fun RowScope.NavigationItem(
    icon: @Composable () -> Unit,
    label: String,
    onClick: () -> Unit
) {

    Column(
        modifier = Modifier
            .weight(1f)
            .clickable {
                onClick()
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        icon()

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = label,
            color = Purple,
            fontSize = 13.sp
        )
    }
}
@Composable
fun SummaryCard(
    title: String,
    count: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )

            Text(
                text = title,
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}