package com.example.focusflow.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.focusflow.data.StudySession
import com.example.focusflow.data.Task
import com.example.focusflow.repository.StudySessionRepository
import com.example.focusflow.repository.TaskRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// Daily progress data
data class DailyStudyProgress(
    val day: String,
    val studyMinutes: Int,
    val completedTasks: Int
)

// Dashboard data state
data class DashboardUiState(
    val todayTasks: List<Task> = emptyList(),
    val upcomingTasks: List<Task> = emptyList(),
    val completedTasks: Int = 0,
    val pendingTasks: Int = 0,
    val totalStudyMinutes: Int = 0,
    val weeklyProgress: List<DailyStudyProgress> = emptyList()
)

class DashboardViewModel(
    taskRepository: TaskRepository,
    studySessionRepository: StudySessionRepository,
    private val userId: String
) : ViewModel() {

    // Date format
    private val dateFormat = SimpleDateFormat(
        "yyyy-MM-dd",
        Locale.US
    )

    // Day format
    private val dayFormat = SimpleDateFormat(
        "EEE",
        Locale.getDefault()
    )

    // Observe dashboard data
    val dashboardState: StateFlow<DashboardUiState> =
        combine(
            taskRepository.getTasks(userId),
            studySessionRepository.getSessions(userId)
        ) { tasks, sessions ->

            calculateDashboard(tasks, sessions)

        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DashboardUiState()
        )

    // Calculate dashboard
    private fun calculateDashboard(
        tasks: List<Task>,
        sessions: List<StudySession>
    ): DashboardUiState {

        val today = dateFormat.format(Date())

        // Today's tasks
        val todayTasks = tasks
            .filter { it.dueDate == today }
            .sortedBy { it.priorityOrder() }

        // Upcoming tasks
        val upcomingTasks = tasks
            .filter {
                !it.isCompleted &&
                        it.dueDate >= today &&
                        it.dueDate != today
            }
            .sortedBy { it.dueDate }
            .take(5)

        // Task counts
        val completedTasks = tasks.count { it.isCompleted }
        val pendingTasks = tasks.count { !it.isCompleted }

        // Completed sessions
        val completedSessions = sessions.filter {
            it.status.equals("COMPLETED", ignoreCase = true)
        }

        // Total study time
        val totalStudyMinutes = completedSessions.sumOf {
            it.durationMinutes
        }

        // Weekly statistics
        val weeklyProgress = createWeeklyProgress(
            tasks = tasks,
            sessions = completedSessions
        )

        return DashboardUiState(
            todayTasks = todayTasks,
            upcomingTasks = upcomingTasks,
            completedTasks = completedTasks,
            pendingTasks = pendingTasks,
            totalStudyMinutes = totalStudyMinutes,
            weeklyProgress = weeklyProgress
        )
    }

    // Generate weekly progress
    private fun createWeeklyProgress(
        tasks: List<Task>,
        sessions: List<StudySession>
    ): List<DailyStudyProgress> {

        val calendar = Calendar.getInstance()

        // Previous six days
        calendar.add(Calendar.DAY_OF_YEAR, -6)

        return (0 until 7).map {

            val currentDate = calendar.time
            val dateKey = dateFormat.format(currentDate)
            val dayLabel = dayFormat.format(currentDate)

            // Daily study time
            val dailyStudyMinutes = sessions
                .filter { session ->
                    dateFormat.format(
                        Date(session.startedAt)
                    ) == dateKey
                }
                .sumOf { it.durationMinutes }

            // Daily completed tasks
            val dailyCompletedTasks = tasks.count { task ->
                task.completedAt?.let { completedAt ->
                    dateFormat.format(Date(completedAt)) == dateKey
                } ?: false
            }

            calendar.add(Calendar.DAY_OF_YEAR, 1)

            DailyStudyProgress(
                day = dayLabel,
                studyMinutes = dailyStudyMinutes,
                completedTasks = dailyCompletedTasks
            )
        }
    }

    // Sort by priority
    private fun Task.priorityOrder(): Int {
        return when (priority.lowercase()) {
            "high" -> 1
            "medium" -> 2
            "low" -> 3
            else -> 4
        }
    }

    // ViewModel factory
    class Factory(
        private val taskRepository: TaskRepository,
        private val studySessionRepository: StudySessionRepository,
        private val userId: String
    ) : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(
            modelClass: Class<T>
        ): T {
            if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
                return DashboardViewModel(
                    taskRepository = taskRepository,
                    studySessionRepository = studySessionRepository,
                    userId = userId
                ) as T
            }
            throw IllegalArgumentException(
                "Unknown ViewModel class"
            )
        }
    }
}