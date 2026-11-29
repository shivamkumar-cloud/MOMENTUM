package com.example.momentum.data.local.mapper

import com.example.momentum.data.local.entity.HabitEntity
import com.example.momentum.domain.model.Habit

fun HabitEntity.toDomain(): Habit = Habit(
    id = id,
    name = name,
    description = description,
    frequency = frequency,
    currentStreak = currentStreak,
    bestStreak = bestStreak,
    lastCompletedDate = lastCompletedDate,
    createdAt = createdAt
)

fun Habit.toEntity(): HabitEntity = HabitEntity(
    id = id,
    name = name,
    description = description,
    frequency = frequency,
    currentStreak = currentStreak,
    bestStreak = bestStreak,
    lastCompletedDate = lastCompletedDate,
    createdAt = createdAt
)
