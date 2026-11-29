package com.example.momentum.data.local.mapper

import com.example.momentum.domain.model.ProductivityRecord

data class ProductivityRecordData(
    val dateString: String,
    val tasksCompleted: Int,
    val habitsCompleted: Int,
    val focusMinutes: Int,
    val score: Int
)

fun ProductivityRecordData.toDomain(): ProductivityRecord = ProductivityRecord(
    date = dateString,
    completedTasks = tasksCompleted,
    completedHabits = habitsCompleted,
    focusMinutes = focusMinutes,
    momentumScore = score
)
