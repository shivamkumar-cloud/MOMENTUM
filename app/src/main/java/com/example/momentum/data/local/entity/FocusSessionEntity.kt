package com.example.momentum.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    /** Optional linked task id. */
    val taskId: Long? = null,
    val startedAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null,
    val plannedMinutes: Int,
    val actualMinutes: Int = 0,
    val isCompleted: Boolean = false,
    /** Date string yyyy-MM-dd for the session's local calendar day. */
    val sessionDate: String
)
