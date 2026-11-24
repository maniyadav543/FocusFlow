package com.example.focusflow.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// Study session entity
@Entity(tableName = "study_sessions")
data class StudySession(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: String,
    val durationMinutes: Int,
    val startedAt: Long,
    val endedAt: Long? = null,
    val status: String = "COMPLETED"
)