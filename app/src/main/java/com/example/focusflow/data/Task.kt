package com.example.focusflow.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// Task table
@Entity(tableName = "tasks")
data class Task(
    // Primary key
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: String,
    val title: String,
    val description: String,
    val dueDate: String,
    val priority: String,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null
)