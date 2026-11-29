package com.example.momentum.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.momentum.data.local.entity.FocusSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusSessionDao {

    @Query("SELECT * FROM focus_sessions ORDER BY startedAt DESC")
    fun observeAll(): Flow<List<FocusSessionEntity>>

    @Query("SELECT * FROM focus_sessions WHERE sessionDate = :date ORDER BY startedAt DESC")
    fun observeForDate(date: String): Flow<List<FocusSessionEntity>>

    @Query("SELECT * FROM focus_sessions WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): FocusSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: FocusSessionEntity): Long

    @Update
    suspend fun update(session: FocusSessionEntity)

    @Query("DELETE FROM focus_sessions WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query(
        """
        SELECT SUM(actualMinutes) FROM focus_sessions
        WHERE sessionDate = :date AND isCompleted = 1
        """
    )
    suspend fun getTotalFocusMinutesForDate(date: String): Int?

    @Query(
        """
        SELECT SUM(actualMinutes) FROM focus_sessions
        WHERE sessionDate >= :startDate AND sessionDate <= :endDate AND isCompleted = 1
        """
    )
    suspend fun getTotalFocusMinutesForRange(startDate: String, endDate: String): Int?
}
