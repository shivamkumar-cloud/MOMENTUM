package com.example.momentum.domain.usecase

import com.example.momentum.domain.model.Task
import com.example.momentum.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow

class GetTasksUseCase(private val repository: TaskRepository) {
    operator fun invoke(): Flow<List<Task>> = repository.getTasks()
}
