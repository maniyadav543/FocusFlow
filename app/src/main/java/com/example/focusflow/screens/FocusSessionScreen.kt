package com.example.focusflow.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.focusflow.viewmodel.FocusSessionViewModel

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
                        viewModel.setDuration(it.toInt())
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

                    // Start pause button
                    Button(
                        onClick = {
                            if (isRunning) {
                                viewModel.pauseTimer()
                            } else {
                                viewModel.startTimer()
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF514A9D)
                        )
                    ) {
                        Text(
                            if (isRunning) "Pause" else "Start"
                        )
                    }

                    // Reset timer button
                    OutlinedButton(
                        onClick = {
                            viewModel.resetTimer()
                        },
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

            // Empty history message
            Text(
                text = "No completed study sessions yet.",
                color = Color.White
            )

        } else {

            // Show recent sessions
            sessions.take(5).forEach { session ->

                // Session details card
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

                        // Session duration
                        Text(
                            text = "${session.durationMinutes} minute study session",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF263D73)
                        )

                        // Session completion status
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