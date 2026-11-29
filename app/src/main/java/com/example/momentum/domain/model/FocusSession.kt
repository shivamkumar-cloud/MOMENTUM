package com.example.momentum.domain.model

data class FocusSession(
    val id: Long = 0,
    val taskId: Long? = null,
    val startedAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null,
    val plannedMinutes: Int,
    val actualMinutes: Int = 0,
    val isCompleted: Boolean = false,
    /** Local calendar date yyyy-MM-dd */
    val sessionDate: String
)
