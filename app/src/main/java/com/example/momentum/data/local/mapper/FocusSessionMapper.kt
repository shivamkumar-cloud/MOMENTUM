package com.example.momentum.data.local.mapper

import com.example.momentum.data.local.entity.FocusSessionEntity
import com.example.momentum.domain.model.FocusSession

fun FocusSessionEntity.toDomain(): FocusSession = FocusSession(
    id = id,
    taskId = taskId,
    startedAt = startedAt,
    completedAt = completedAt,
    plannedMinutes = plannedMinutes,
    actualMinutes = actualMinutes,
    isCompleted = isCompleted,
    sessionDate = sessionDate
)

fun FocusSession.toEntity(): FocusSessionEntity = FocusSessionEntity(
    id = id,
    taskId = taskId,
    startedAt = startedAt,
    completedAt = completedAt,
    plannedMinutes = plannedMinutes,
    actualMinutes = actualMinutes,
    isCompleted = isCompleted,
    sessionDate = sessionDate
)
