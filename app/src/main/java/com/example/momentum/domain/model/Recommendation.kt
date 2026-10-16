package com.example.momentum.domain.model

data class Recommendation(
    val id: Long = 0L,
    val taskId: Long? = null,
    val title: String,
    val reason: String,
    val priorityScore: Int = 0,
    val generatedAt: Long = System.currentTimeMillis()
)