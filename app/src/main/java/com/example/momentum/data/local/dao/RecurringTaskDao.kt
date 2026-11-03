
package com.example.momentum.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.momentum.data.local.entity.RecurringTaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecurringTaskDao {

    // Observe all recurring rules, including paused rules.
    @Query(
        """
        SELECT * FROM recurring_tasks
        ORDER BY createdAt DESC
        """
    )
    fun observeAllRecurringTasks(): Flow<List<RecurringTaskEntity>>

    // Observe only active recurring rules.
    @Query(
        """
        SELECT * FROM recurring_tasks
        WHERE isActive = 1
        ORDER BY createdAt DESC
        """
    )
    fun observeActiveRecurringTasks(): Flow<List<RecurringTaskEntity>>

    // Retrieve active rules for daily task generation.
    @Query(
        """
        SELECT * FROM recurring_tasks
        WHERE isActive = 1
        ORDER BY createdAt ASC
        """
    )
    suspend fun getActiveRecurringTasksOnce(): List<RecurringTaskEntity>

    // Retrieve a recurring rule by ID.
    @Query(
        "SELECT * FROM recurring_tasks WHERE id = :id LIMIT 1"
    )
    suspend fun getRecurringTaskById(
        id: Long
    ): RecurringTaskEntity?

    // Insert a new recurring rule.
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRecurringTask(
        task: RecurringTaskEntity
    ): Long

    // Update an existing recurring rule.
    @Update
    suspend fun updateRecurringTask(
        task: RecurringTaskEntity
    )

    // Pause a recurring rule.
    @Query(
        "UPDATE recurring_tasks SET isActive = 0 WHERE id = :id"
    )
    suspend fun deactivateRecurringTask(
        id: Long
    )

    // Resume a paused recurring rule.
    @Query(
        "UPDATE recurring_tasks SET isActive = 1 WHERE id = :id"
    )
    suspend fun activateRecurringTask(
        id: Long
    )

    // Permanently delete a recurring rule.
    @Query(
        "DELETE FROM recurring_tasks WHERE id = :id"
    )
    suspend fun deleteRecurringTask(
        id: Long
    )
}
