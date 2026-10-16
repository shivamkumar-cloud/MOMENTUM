package com.example.momentum.domain.model

data class FocusSession(
    val id: Long = 0L,
    val taskId: Long? = null,
    val startedAt: Long,
    val completedAt: Long? = null,
    val plannedMinutes: Int,
    val actualMinutes: Int = 0,
    val isCompleted: Boolean = false
)