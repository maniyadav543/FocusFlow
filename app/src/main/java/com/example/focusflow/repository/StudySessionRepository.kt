package com.example.focusflow.repository

import kotlinx.coroutines.flow.Flow
import com.example.focusflow.data.StudySession
import com.example.focusflow.data.StudySessionDao

// Manages study sessions
class StudySessionRepository(
    private val studySessionDao: StudySessionDao
) {

    // Fetch user sessions
    fun getSessions(userId: String): Flow<List<StudySession>> {
        return studySessionDao.getSessions(userId)
    }

    // Save study session
    suspend fun saveSession(session: StudySession) {
        studySessionDao.insertSession(session)
    }

    // Delete selected session
    suspend fun deleteSession(sessionId: Int, userId: String) {
        studySessionDao.deleteSession(sessionId, userId)
    }
}