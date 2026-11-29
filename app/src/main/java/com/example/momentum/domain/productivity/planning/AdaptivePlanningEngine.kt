package com.example.momentum.domain.productivity.planning

import com.example.momentum.domain.model.Task
import com.example.momentum.domain.productivity.prioritization.TaskPriorityEngine

object AdaptivePlanningEngine {

    fun suggestSchedule(
        tasks: List<Task>,
        maxFocusHours: Int = 8
    ): List<Task> {
        val pending = tasks.filter { !it.isCompleted }
        return TaskPriorityEngine.prioritizeTasks(pending).take(maxFocusHours * 2)
    }
}
