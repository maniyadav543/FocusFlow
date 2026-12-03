package com.example.focusflow.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.focusflow.viewmodel.FocusSessionViewModel

// Session history UI model
private data class FocusSessionItem(
    val durationMinutes: Int,
    val status: String
)

// Focus session screen
@Composable
fun FocusSessionScreen(
    viewModel: FocusSessionViewModel,
    onBack: () -> Unit
) {

    // Observe timer states
    val remainingTime by viewModel.remainingTime.collectAsState()
    val isRunning by viewModel.isRunning.collectAsState()
    val selectedMinutes by viewModel.selectedMinutes.collectAsState()
    val sessions by viewModel.sessions.collectAsState()

    // Convert ViewModel sessions into UI data
    val sessionItems = sessions.map {
        FocusSessionItem(
            durationMinutes = it.durationMinutes,
            status = it.status
        )
    }

    FocusSessionScreenContent(
        remainingTime = remainingTime,
        isRunning = isRunning,
        selectedMinutes = selectedMinutes,
        sessions = sessionItems,
        onDurationChange = { viewModel.setDuration(it) },
        onStartPause = {
            if (isRunning) {
                viewModel.pauseTimer()
            } else {
                viewModel.startTimer()
            }
        },
        onReset = {
            viewModel.resetTimer()
        },
        onBack = onBack
    )
}

// Focus session UI
@Composable
private fun FocusSessionScreenContent(
    remainingTime: Long,
    isRunning: Boolean,
    selectedMinutes: Int,
    sessions: List<FocusSessionItem>,
    onDurationChange: (Int) -> Unit,
    onStartPause: () -> Unit,
    onReset: () -> Unit,
    onBack: () -> Unit
) {

    // Calculate remaining time
    val minutes = (remainingTime / 60000L).toInt()
    val seconds = ((remainingTime % 60000L) / 1000L).toInt()

    // Main screen layout
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF101B3D),
                        Color(0xFF263D73),
                        Color(0xFF514A9D)
                    )
                )
            )
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // Screen heading
        Text(
            text = "Focus Session",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(25.dp))

        // Timer display card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // Remaining time label
                Text(
                    text = "Time Remaining",
                    color = Color.Gray,
                    fontSize = 16.sp
                )

                Spacer(modifier = Modifier.height(15.dp))

                // Timer countdown
                Text(
                    text = "%02d:%02d".format(minutes, seconds),
                    fontSize = 52.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF263D73)
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Selected duration
                Text(
                    text = "Session duration: $selectedMinutes minutes",
                    color = Color.DarkGray
                )

                // Duration adjustment
                Slider(
                    value = selectedMinutes.toFloat(),
                    onValueChange = {
                        onDurationChange(it.toInt())
                    },
                    valueRange = 1f..180f,
                    steps = 178,
                    enabled = !isRunning
                )

                Spacer(modifier = Modifier.height(15.dp))

                // Timer control buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    // Start / Pause button
                    Button(
                        onClick = onStartPause,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF514A9D)
                        )
                    ) {
                        Text(
                            if (isRunning) "Pause" else "Start"
                        )
                    }

                    // Reset button
                    OutlinedButton(
                        onClick = onReset,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Reset")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(25.dp))

        // Session history heading
        Text(
            text = "Study Session History",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Display session history
        if (sessions.isEmpty()) {

            Text(
                text = "No completed study sessions yet.",
                color = Color.White
            )

        } else {

            // Show recent sessions
            sessions.take(5).forEach { session ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {

                        Text(
                            text = "${session.durationMinutes} minute study session",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF263D73)
                        )

                        Text(
                            text = session.status,
                            color = Color.Gray
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Dashboard navigation
        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White
            )
        ) {

            Text(
                text = "Back to Dashboard",
                color = Color(0xFF263D73)
            )
        }
    }
}

// Android Studio Preview
@Preview(
    showBackground = true,
    showSystemUi = true,
    name = "Focus Session Preview"
)
@Composable
fun FocusSessionScreenPreview() {

    MaterialTheme {

        FocusSessionScreenContent(
            remainingTime = 25 * 60 * 1000L,
            isRunning = false,
            selectedMinutes = 25,
            sessions = listOf(
                FocusSessionItem(
                    durationMinutes = 25,
                    status = "Completed"
                ),
                FocusSessionItem(
                    durationMinutes = 30,
                    status = "Completed"
                ),
                FocusSessionItem(
                    durationMinutes = 15,
                    status = "Completed"
                )
            ),
            onDurationChange = {},
            onStartPause = {},
            onReset = {},
            onBack = {}
        )
    }
}