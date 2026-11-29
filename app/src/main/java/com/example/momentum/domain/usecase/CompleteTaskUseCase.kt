package com.example.momentum.domain.usecase

import com.example.momentum.domain.repository.TaskRepository

class CompleteTaskUseCase(private val repository: TaskRepository) {
    suspend operator fun invoke(id: Long, completedAt: Long = System.currentTimeMillis()) {
        repository.completeTask(id, completedAt)
    }
}
