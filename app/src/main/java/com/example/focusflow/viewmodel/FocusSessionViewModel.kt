package com.example.focusflow.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.focusflow.data.StudySession
import com.example.focusflow.notifications.ReminderScheduler
import com.example.focusflow.repository.StudySessionRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Focus session management
class FocusSessionViewModel(
    application: Application,
    private val repository: StudySessionRepository,
    private val userId: String
) : AndroidViewModel(application) {

    // Application context
    private val context = application.applicationContext

    // Timer coroutine
    private var timerJob: Job? = null

    // Remaining duration
    private var remainingMillis = 25 * 60 * 1000L

    // Session start time
    private var sessionStartedAt: Long? = null

    // Original duration
    private var sessionStartDuration = 25 * 60 * 1000L

    // Remaining timer duration
    private val _remainingTime =
        MutableStateFlow(remainingMillis)

    val remainingTime: StateFlow<Long> = _remainingTime

    // Timer running state
    private val _isRunning =
        MutableStateFlow(false)

    val isRunning: StateFlow<Boolean> = _isRunning

    // Selected focus duration
    private val _selectedMinutes =
        MutableStateFlow(25)

    val selectedMinutes: StateFlow<Int> = _selectedMinutes

    // User session history
    val sessions: StateFlow<List<StudySession>> =
        if (userId.isNotBlank()) {
            repository.getSessions(userId).stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList()
            )
        } else {
            MutableStateFlow(emptyList())
        }

    // Update session duration
    fun setDuration(minutes: Int) {
        if (_isRunning.value) return
        if (minutes !in 1..180) return

        // Cancel previous notification
        ReminderScheduler.cancelFocusCompletion(context)
        timerJob?.cancel()
        timerJob = null

        // Update selected duration
        _selectedMinutes.value = minutes
        remainingMillis = minutes * 60 * 1000L
        sessionStartDuration = remainingMillis
        _remainingTime.value = remainingMillis

        // Reset session start
        sessionStartedAt = null
    }

    // Start focus timer
    fun startTimer() {
        if (userId.isBlank()) return
        if (_isRunning.value) return
        if (remainingMillis <= 0L) return

        // Record starting time
        if (sessionStartedAt == null) {
            sessionStartedAt = System.currentTimeMillis()
            sessionStartDuration = remainingMillis
        }
        _isRunning.value = true

        // Schedule completion notification
        ReminderScheduler.scheduleFocusCompletion(
            context = context,
            durationMillis = remainingMillis
        )
        timerJob?.cancel()

        // Run timer coroutine
        timerJob = viewModelScope.launch {
            val endTime =
                System.currentTimeMillis() + remainingMillis

            while (System.currentTimeMillis() < endTime) {
                val timeLeft =
                    endTime - System.currentTimeMillis()
                remainingMillis = timeLeft.coerceAtLeast(0L)
                _remainingTime.value = remainingMillis
                delay(250L)
            }

            // Mark timer completed
            remainingMillis = 0L
            _remainingTime.value = 0L
            _isRunning.value = false
            timerJob = null

            // Save completed session
            saveCompletedSession()
        }
    }

    // Pause focus timer
    fun pauseTimer() {
        if (!_isRunning.value) return
        timerJob?.cancel()
        timerJob = null
        _isRunning.value = false

        // Cancel completion notification
        ReminderScheduler.cancelFocusCompletion(context)
    }

    // Reset focus timer
    fun resetTimer() {
        timerJob?.cancel()
        timerJob = null

        // Cancel completion notification
        ReminderScheduler.cancelFocusCompletion(context)
        _isRunning.value = false
        remainingMillis =
            _selectedMinutes.value * 60 * 1000L
        _remainingTime.value = remainingMillis
        sessionStartedAt = null
        sessionStartDuration = remainingMillis
    }

    // Save completed session
    private fun saveCompletedSession() {
        val startedAt = sessionStartedAt ?: return
        val durationMinutes =
            (sessionStartDuration / 60000L).toInt()
        sessionStartedAt = null

        // Save session
        viewModelScope.launch {
            repository.saveSession(
                StudySession(
                    userId = userId,
                    durationMinutes = durationMinutes,
                    startedAt = startedAt,
                    endedAt = System.currentTimeMillis(),
                    status = "COMPLETED"
                )
            )
        }
    }

    // Clear ViewModel resources
    override fun onCleared() {
        super.onCleared()

        // Stop timer coroutine
        timerJob?.cancel()
    }
}

// ViewModel creation factory
class FocusSessionViewModelFactory(
    private val application: Application,
    private val repository: StudySessionRepository,
    private val userId: String
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        // Check requested ViewModel
        if (
            modelClass.isAssignableFrom(
                FocusSessionViewModel::class.java
            )
        ) {
            return FocusSessionViewModel(
                application,
                repository,
                userId
            ) as T
        }
        throw IllegalArgumentException(
            "Unknown ViewModel class"
        )
    }
}