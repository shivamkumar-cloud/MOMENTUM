package com.example.momentum.domain.model

data class Habit(
    val id: Long = 0L,
    val name: String,
    val description: String = "",
    val frequency: String = "Daily",
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val isCompletedToday: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)