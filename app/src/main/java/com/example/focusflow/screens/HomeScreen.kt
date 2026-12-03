package com.example.focusflow.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.focusflow.viewmodel.AuthViewModel
import com.example.focusflow.viewmodel.DashboardUiState
import com.example.focusflow.viewmodel.DashboardViewModel

private val NavyBlue = Color(0xFF142B52)
private val RoyalBlue = Color(0xFF356AE6)
private val LightBlue = Color(0xFFF1F5FF)
private val TextGray = Color(0xFF64748B)
private val Green = Color(0xFF269B70)
private val Orange = Color(0xFFE49A27)

// Home screen
@Composable
fun HomeScreen(
    authViewModel: AuthViewModel,
    dashboardViewModel: DashboardViewModel,
    onOpenTasks: () -> Unit,
    onFocusSessionClick: () -> Unit,
    onLogout: () -> Unit
) {

    // Dashboard state
    val dashboardState =
        dashboardViewModel.dashboardState.collectAsStateWithLifecycle().value
    HomeScreenContent(
        dashboardState = dashboardState,
        onOpenTasks = onOpenTasks,
        onFocusSessionClick = onFocusSessionClick,
        onLogout = {
            authViewModel.logout()
            onLogout()
        }
    )
}

@Composable
fun HomeScreenContent(
    dashboardState: DashboardUiState = DashboardUiState(),
    onOpenTasks: () -> Unit,
    onFocusSessionClick: () -> Unit,
    onLogout: () -> Unit
) {

    // Task statistics
    val totalTasks =
        dashboardState.completedTasks + dashboardState.pendingTasks

    val completionPercentage =
        if (totalTasks > 0) {
            dashboardState.completedTasks.toFloat() / totalTasks.toFloat()
        } else {
            0f
        }

    // Study duration
    val totalHours =
        dashboardState.totalStudyMinutes / 60

    val remainingMinutes =
        dashboardState.totalStudyMinutes % 60

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        LightBlue,
                        Color.White,
                        Color(0xFFF8FAFC)
                    )
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 24.dp),

        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(20.dp))

        // Welcome message
        Text(
            text = "Welcome to FocusFlow",
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = TextGray
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Main heading
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start
        ) {

            Text(
                text = "Stay Focused.",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = NavyBlue
            )
            Text(
                text = "Achieve More.",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = RoyalBlue
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Dashboard card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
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
                    .padding(22.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "Your Productivity Starts Here",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = NavyBlue
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Organise your tasks, stay focused, and achieve your daily goals.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextGray
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Task navigation
                Button(
                    onClick = onOpenTasks,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoyalBlue
                    )
                ) {
                    Text(
                        text = "Manage My Tasks",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Focus navigation
                Button(
                    onClick = onFocusSessionClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NavyBlue
                    )
                ) {
                    Text(
                        text = "Start Focus Session",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Task overview
        SectionHeading("Task Overview")

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            StatisticCard(
                title = "Completed",
                value = dashboardState.completedTasks.toString(),
                valueColor = Green,
                modifier = Modifier.weight(1f)
            )
            StatisticCard(
                title = "Remaining",
                value = dashboardState.pendingTasks.toString(),
                valueColor = Orange,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Completion progress
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {

            Column(
                modifier = Modifier.padding(18.dp)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    Text(
                        text = "Task Completion",
                        fontWeight = FontWeight.Bold,
                        color = NavyBlue
                    )
                    Text(
                        text = "${(completionPercentage * 100).toInt()}%",
                        fontWeight = FontWeight.Bold,
                        color = RoyalBlue
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                LinearProgressIndicator(
                    progress = { completionPercentage },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp),
                    color = RoyalBlue,
                    trackColor = LightBlue
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "$totalTasks total tasks",
                    color = TextGray,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Today's tasks
        SectionHeading("Today's Tasks")

        Spacer(modifier = Modifier.height(12.dp))

        if (dashboardState.todayTasks.isEmpty()) {
            EmptyMessage("No tasks are due today.")
        } else {

            dashboardState.todayTasks.forEach { task ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 9.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(15.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = task.title,
                                fontWeight = FontWeight.Bold,
                                color = NavyBlue
                            )

                            Spacer(modifier = Modifier.height(5.dp))

                            Text(
                                text = if (task.isCompleted) {
                                    "Completed"
                                } else {
                                    "Pending"
                                },
                                color = if (task.isCompleted) Green else Orange,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Text(
                            text = task.priority,
                            color = RoyalBlue,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Upcoming deadlines
        SectionHeading("Upcoming Deadlines")

        Spacer(modifier = Modifier.height(12.dp))

        if (dashboardState.upcomingTasks.isEmpty()) {
            EmptyMessage("There are no upcoming deadlines.")
        }
        else {
            dashboardState.upcomingTasks.forEach { task ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 9.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(15.dp)
                    ) {
                        Text(
                            text = task.title,
                            fontWeight = FontWeight.Bold,
                            color = NavyBlue
                        )

                        Spacer(modifier = Modifier.height(5.dp))

                        Text(
                            text = "Deadline: ${task.dueDate}",
                            color = TextGray,
                            style = MaterialTheme.typography.bodySmall
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Priority: ${task.priority}",
                            color = RoyalBlue,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Study progress
        SectionHeading("Study Progress")

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Total Study Time",
                    color = TextGray,
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "${totalHours}h ${remainingMinutes}m",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = RoyalBlue
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = "Based on completed focus sessions",
                    color = TextGray,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Weekly analytics
        SectionHeading("Weekly Analytics")

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Text(
                    text = "Study Hours - Last 7 Days",
                    fontWeight = FontWeight.Bold,
                    color = NavyBlue
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Maximum study time
                val maxStudyMinutes = (
                        dashboardState.weeklyProgress.maxOfOrNull {
                            it.studyMinutes
                        } ?: 0
                        ).coerceAtLeast(1)

                // Daily study bars
                dashboardState.weeklyProgress.forEach { day ->

                    Column(
                        modifier = Modifier.padding(bottom = 13.dp)
                    ) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = day.day,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyBlue
                            )
                            Text(
                                text = "${day.studyMinutes / 60}h ${day.studyMinutes % 60}m",
                                color = TextGray,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        LinearProgressIndicator(
                            progress = {
                                day.studyMinutes.toFloat() /
                                        maxStudyMinutes.toFloat()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),
                            color = RoyalBlue,
                            trackColor = LightBlue
                        )
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 10.dp),
                    color = LightBlue
                )
                Text(
                    text = "Completed Tasks - Last 7 Days",
                    fontWeight = FontWeight.Bold,
                    color = NavyBlue
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Daily task counts
                dashboardState.weeklyProgress.forEach { day ->

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = day.day,
                            color = TextGray
                        )
                        Text(
                            text = "${day.completedTasks} completed",
                            color = Green,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Logout button
        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = TextGray
            )
        ) {
            Text(
                text = "Logout",
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.titleSmall
            )
        }
        Spacer(modifier = Modifier.height(30.dp))
    }
}


// Displays dashboard section headings.
@Composable
private fun SectionHeading(
    title: String
) {

    Text(
        text = title,
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = NavyBlue
    )
}


// Displays completed and remaining task statistics.
@Composable
private fun StatisticCard(
    title: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = valueColor
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = title,
                color = TextGray,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}


// Empty state message
@Composable
private fun EmptyMessage(
    message: String
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {

        Text(
            text = message,
            modifier = Modifier.padding(16.dp),
            color = TextGray,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

// Dashboard preview
@Preview(
    showBackground = true,
    showSystemUi = true,
    name = "FocusFlow Dashboard",
    widthDp = 393,
    heightDp = 852
)
@Composable
fun HomeScreenPreview() {

    MaterialTheme {

        HomeScreenContent(
            dashboardState = DashboardUiState(),
            onOpenTasks = {},
            onFocusSessionClick = {},
            onLogout = {}
        )
    }
}