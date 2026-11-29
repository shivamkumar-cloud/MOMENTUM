package com.example.momentum.data.local.mapper

import com.example.momentum.data.local.entity.CompletionEntity
import com.example.momentum.domain.model.Completion

fun CompletionEntity.toDomain(): Completion = Completion(
    id = id,
    taskId = taskId,
    habitId = habitId,
    completedAt = completedAt,
    durationMinutes = durationMinutes
)

fun Completion.toEntity(dateString: String): CompletionEntity = CompletionEntity(
    id = id,
    taskId = taskId,
    habitId = habitId,
    completedAt = completedAt,
    durationMinutes = durationMinutes,
    dateString = dateString
)
