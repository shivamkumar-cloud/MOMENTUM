package com.example.momentum.data.local.mapper

import com.example.momentum.data.local.entity.TaskEntity
import com.example.momentum.domain.model.Task

fun TaskEntity.toDomain(): Task = Task(
    id = id,
    title = title,
    isCompleted = isCompleted,
    priority = priority,
    dueDate = dueDate,
    scheduledDate = scheduledDate,
    recurringTaskId = recurringTaskId,
    completedAt = completedAt,
    createdAt = createdAt
)

fun Task.toEntity(): TaskEntity = TaskEntity(
    id = id,
    title = title,
    isCompleted = isCompleted,
    priority = priority,
    dueDate = dueDate,
    scheduledDate = scheduledDate,
    recurringTaskId = recurringTaskId,
    completedAt = completedAt,
    createdAt = createdAt
)
