package com.example.focusflow.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.focusflow.data.Task
import com.example.focusflow.repository.TaskRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Task management
class TaskViewModel(
    private val repository: TaskRepository,
    private val userId: String
) : ViewModel() {

    // Current user tasks
    val tasks: StateFlow<List<Task>> =
        if (userId.isBlank()) {
            emptyFlow<List<Task>>().stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList()
            )
        } else {
            repository.getTasks(userId).stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList()
            )
        }

    // Add new task
    fun addTask(
        title: String,
        description: String,
        dueDate: String,
        priority: String
    ) {

        if (userId.isBlank() || title.isBlank()) return
        viewModelScope.launch {
            repository.addTask(
                Task(
                    userId = userId,
                    title = title.trim(),
                    description = description.trim(),
                    dueDate = dueDate,
                    priority = priority,
                    isCompleted = false,
                    completedAt = null
                )
            )
        }
    }

    // Update task
    fun updateTask(task: Task) {

        if (task.userId != userId || userId.isBlank()) return
        viewModelScope.launch {
            repository.updateTask(task)
        }
    }

    // Toggle completion
    fun toggleComplete(task: Task) {

        if (task.userId != userId || userId.isBlank()) return

        val newCompletionStatus = !task.isCompleted
        val updatedTask = task.copy(
            isCompleted = newCompletionStatus,
            completedAt = if (newCompletionStatus) {
                System.currentTimeMillis()
            } else {
                null
            }
        )
        viewModelScope.launch {
            repository.updateTask(updatedTask)
        }
    }

    // Delete task
    fun deleteTask(task: Task) {
        if (task.userId != userId || userId.isBlank()) return
        viewModelScope.launch {
            repository.deleteTask(task.id, userId)
        }
    }
}

// ViewModel factory
class TaskViewModelFactory(
    private val repository: TaskRepository,
    private val userId: String
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(TaskViewModel::class.java)) {

            return TaskViewModel(
                repository = repository,
                userId = userId
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}