package com.example.momentum.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Tracks individual completion events for tasks and habits. */
@Entity(tableName = "completions")
data class CompletionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val taskId: Long? = null,
    val habitId: Long? = null,
    val completedAt: Long = System.currentTimeMillis(),
    val durationMinutes: Int? = null,
    /** yyyy-MM-dd */
    val dateString: String
)
