package com.example.momentum.domain.model

data class Completion(
    val id: Long = 0L,
    val taskId: Long? = null,
    val habitId: Long? = null,
    val completedAt: Long = System.currentTimeMillis(),
    val durationMinutes: Int? = null
)