
package com.example.momentum.domain.productivity.recommendation

import com.example.momentum.domain.model.Recommendation
import com.example.momentum.domain.model.Task
import com.example.momentum.domain.productivity.prioritization.TaskPriorityEngine

object RecommendationEngine {

    fun generateRecommendations(
        tasks: List<Task>,
        currentTime: Long = System.currentTimeMillis()
    ): List<Recommendation> {

        val pendingTasks = tasks.filter { !it.isCompleted }

        val prioritizedTasks = TaskPriorityEngine.prioritizeTasks(
            tasks = pendingTasks,
            currentTime = currentTime
        )

        return prioritizedTasks.map { task ->

            val reason = when {
                task.dueDate != null && task.dueDate < currentTime ->
                    "This task is overdue and needs attention."

                task.dueDate != null &&
                        task.dueDate - currentTime <= 24 * 60 * 60 * 1000L ->
                    "This task is due within the next 24 hours."

                task.priority.equals("High", ignoreCase = true) ->
                    "This task has high priority."

                else ->
                    "This task is next in your priority order."
            }

            Recommendation(
                taskId = task.id,
                title = "What should I do now?",
                reason = reason,
                priorityScore = TaskPriorityEngine.calculatePriorityScore(
                    task = task,
                    currentTime = currentTime
                ),
                generatedAt = currentTime
            )
        }
    }
}
