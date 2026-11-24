package com.example.focusflow.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StudySessionDao {

    // Insert session
    @Insert
    suspend fun insertSession(session: StudySession)

    // Get user sessions
    @Query(
        """
        SELECT * FROM study_sessions
        WHERE userId = :userId
        ORDER BY startedAt DESC
        """
    )
    fun getSessions(userId: String): Flow<List<StudySession>>

    // Delete selected session
    @Query(
        """
        DELETE FROM study_sessions
        WHERE id = :sessionId AND userId = :userId
        """
    )
    suspend fun deleteSession(sessionId: Int, userId: String)

    // Delete all sessions
    @Query(
        """
        DELETE FROM study_sessions
        WHERE userId = :userId
        """
    )
    suspend fun deleteAllSessions(userId: String)
}