package com.example.momentum.domain.usecase

import com.example.momentum.domain.model.Task
import com.example.momentum.domain.repository.TaskRepository

class AddTaskUseCase(private val repository: TaskRepository) {
    suspend operator fun invoke(task: Task): Long = repository.addTask(task)
}
