package com.example.momentum.domain.usecase

import com.example.momentum.domain.model.Task
import com.example.momentum.domain.productivity.prioritization.TaskPriorityEngine

class PrioritizeTasksUseCase {

    operator fun invoke(
        tasks: List<Task>,
        currentTime: Long = System.currentTimeMillis()
    ): List<Task> {
        return TaskPriorityEngine.prioritizeTasks(
            tasks = tasks,
            currentTime = currentTime
        )
    }
}
