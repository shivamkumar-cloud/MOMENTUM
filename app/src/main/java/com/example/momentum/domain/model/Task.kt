package com.example.momentum.domain.model

data class Task(
    val id: Long = 0,
    val title: String,
    val isCompleted: Boolean = false,
    val priority: String = "Medium",
    val dueDate: Long? = null,
    val scheduledDate: String? = null,
    val recurringTaskId: Long? = null,
    val completedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)
