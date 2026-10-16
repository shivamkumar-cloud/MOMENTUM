package com.example.momentum.domain.model

data class ProductivityRecord(
    val id: Long = 0L,
    val date: String,
    val completedTasks: Int = 0,
    val completedHabits: Int = 0,
    val focusMinutes: Int = 0,
    val momentumScore: Int = 0
)