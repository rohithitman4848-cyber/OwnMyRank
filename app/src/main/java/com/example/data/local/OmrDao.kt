package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface OmrDao {
    @Query("SELECT * FROM omr_attempts ORDER BY completedAtMillis DESC")
    fun observeAttempts(): Flow<List<OmrAttemptEntity>>

    @Query("SELECT * FROM omr_attempts WHERE id = :id LIMIT 1")
    suspend fun getAttemptById(id: Long): OmrAttemptEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: OmrAttemptEntity): Long

    @Query("UPDATE omr_attempts SET aiInsightJson = :insightJson WHERE id = :attemptId")
    suspend fun updateAttemptInsight(attemptId: Long, insightJson: String)

    @Query("DELETE FROM omr_attempts WHERE id = :id")
    suspend fun deleteAttempt(id: Long)

    @Query("SELECT * FROM active_session WHERE id = 1 LIMIT 1")
    fun observeActiveSession(): Flow<ActiveSessionEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveActiveSession(session: ActiveSessionEntity)

    @Query("DELETE FROM active_session WHERE id = 1")
    suspend fun clearActiveSession()
}
