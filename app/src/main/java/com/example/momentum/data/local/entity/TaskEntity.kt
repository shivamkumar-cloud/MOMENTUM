
package com.example.momentum.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tasks",
    indices = [
        Index(
            value = ["recurringTaskId", "scheduledDate"],
            unique = true
        )
    ]
)
data class TaskEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val title: String,

    val isCompleted: Boolean = false,

    // Stores the exact time when the task was completed.
    // Null means the task is currently incomplete
    // or its historical completion time is unknown.
    val completedAt: Long? = null,

    val createdAt: Long = System.currentTimeMillis(),

    val priority: String = "Medium",

    val dueDate: Long? = null,

    // Links this occurrence to its recurring task rule.
    // Null means this is a regular, one-time task.
    val recurringTaskId: Long? = null,

    // The calendar day this occurrence belongs to,
    // formatted as yyyy-MM-dd.
    val scheduledDate: String? = null
)
