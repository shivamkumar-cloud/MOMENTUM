
package com.example.momentum.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.momentum.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    @Query(
        """
        SELECT * FROM tasks
        ORDER BY
            isCompleted ASC,
            CASE priority
                WHEN 'High' THEN 1
                WHEN 'Medium' THEN 2
                WHEN 'Low' THEN 3
                ELSE 4
            END ASC,
            CASE WHEN dueDate IS NULL THEN 1 ELSE 0 END ASC,
            dueDate ASC,
            createdAt DESC
        """
    )
    fun observeAllTasks(): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTask(task: TaskEntity): Long

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Delete
    suspend fun deleteTask(task: TaskEntity)

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    suspend fun getTaskById(id: Long): TaskEntity?

    // Check whether an occurrence already exists for this date.
    @Query(
        """
        SELECT EXISTS(
            SELECT 1 FROM tasks
            WHERE recurringTaskId = :recurringTaskId
              AND scheduledDate = :scheduledDate
        )
        """
    )
    suspend fun occurrenceExists(
        recurringTaskId: Long,
        scheduledDate: String
    ): Boolean

    // Observe tasks scheduled for a particular date.
    @Query(
        """
        SELECT * FROM tasks
        WHERE scheduledDate = :date
        ORDER BY isCompleted ASC, createdAt DESC
        """
    )
    fun observeTasksForScheduledDate(
        date: String
    ): Flow<List<TaskEntity>>

    // Insert only if an occurrence does not already exist.
    @Query(
        """
        INSERT OR IGNORE INTO tasks (
            title,
            isCompleted,
            createdAt,
            priority,
            dueDate,
            recurringTaskId,
            scheduledDate
        )
        SELECT
            :title,
            0,
            :createdAt,
            :priority,
            :dueDate,
            :recurringTaskId,
            :scheduledDate
        WHERE NOT EXISTS (
            SELECT 1 FROM tasks
            WHERE recurringTaskId = :recurringTaskId
              AND scheduledDate = :scheduledDate
        )
        """
    )
    suspend fun insertRecurringOccurrenceIfMissing(
        title: String,
        priority: String,
        dueDate: Long?,
        recurringTaskId: Long,
        scheduledDate: String,
        createdAt: Long = System.currentTimeMillis()
    )

    // Observe completion timestamps for productivity analytics.
    @Query(
        """
        SELECT completedAt FROM tasks
        WHERE isCompleted = 1
          AND completedAt IS NOT NULL
        ORDER BY completedAt DESC
        """
    )
    fun observeCompletionTimestamps(): Flow<List<Long>>

}
