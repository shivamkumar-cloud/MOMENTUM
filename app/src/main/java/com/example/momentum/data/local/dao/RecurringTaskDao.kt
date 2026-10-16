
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

    // Observe all active recurring-task rules.
    @Query(
        """
        SELECT * FROM recurring_tasks
        WHERE isActive = 1
        ORDER BY createdAt DESC
        """
    )
    fun observeActiveRecurringTasks(): Flow<List<RecurringTaskEntity>>

    // Retrieve active recurring rules for daily generation.
    @Query(
        """
        SELECT * FROM recurring_tasks
        WHERE isActive = 1
        ORDER BY createdAt ASC
        """
    )
    suspend fun getActiveRecurringTasksOnce(): List<RecurringTaskEntity>

    // Observe a particular recurring rule.
    @Query(
        "SELECT * FROM recurring_tasks WHERE id = :id LIMIT 1"
    )
    suspend fun getRecurringTaskById(
        id: Long
    ): RecurringTaskEntity?

    // Save a new recurring-task rule.
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRecurringTask(
        task: RecurringTaskEntity
    ): Long

    // Update an existing recurring-task rule.
    @Update
    suspend fun updateRecurringTask(
        task: RecurringTaskEntity
    )

    // Stop future occurrences without deleting the rule.
    @Query(
        "UPDATE recurring_tasks SET isActive = 0 WHERE id = :id"
    )
    suspend fun deactivateRecurringTask(
        id: Long
    )
}
