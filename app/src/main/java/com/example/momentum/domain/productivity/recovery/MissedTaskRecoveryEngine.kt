package com.example.momentum.domain.productivity.recovery

import com.example.momentum.domain.model.Task

object MissedTaskRecoveryEngine {

    fun identifyOverdueTasks(
        tasks: List<Task>,
        now: Long = System.currentTimeMillis()
    ): List<Task> {
        return tasks.filter { task ->
            !task.isCompleted && task.dueDate != null && task.dueDate < now
        }
    }
}
