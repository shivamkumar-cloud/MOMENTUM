package com.example.momentum.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.momentum.data.local.entity.CompletionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CompletionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(completion: CompletionEntity): Long

    @Query("SELECT * FROM completions WHERE dateString = :date ORDER BY completedAt DESC")
    suspend fun getForDate(date: String): List<CompletionEntity>

    @Query("SELECT * FROM completions ORDER BY completedAt DESC")
    fun observeAll(): Flow<List<CompletionEntity>>

    @Query("SELECT COUNT(*) FROM completions WHERE dateString = :date")
    suspend fun getCountForDate(date: String): Int

    @Query("DELETE FROM completions WHERE taskId = :taskId")
    suspend fun deleteByTaskId(taskId: Long)
}
