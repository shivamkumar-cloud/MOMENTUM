package com.example.momentum.domain.productivity.prioritization

import com.example.momentum.domain.model.Task

object TaskPriorityEngine {

    /**
     * Calculates a priority score for a task.
     * Higher scores indicate tasks that should be considered first.
     */
    fun calculatePriorityScore(
        task: Task,
        currentTime: Long = System.currentTimeMillis()
    ): Int {

        // Completed tasks should not compete with unfinished tasks.
        if (task.isCompleted) {
            return 0
        }

        var score = when (task.priority.lowercase()) {
            "high" -> 30
            "medium" -> 20
            "low" -> 10
            else -> 20
        }

        val dueDate = task.dueDate

        if (dueDate != null) {
            val timeRemaining = dueDate - currentTime

            score += when {
                timeRemaining < 0 -> 45
                timeRemaining <= 24 * 60 * 60 * 1000L -> 35
                timeRemaining <= 3 * 24 * 60 * 60 * 1000L -> 25
                timeRemaining <= 7 * 24 * 60 * 60 * 1000L -> 10
                else -> 0
            }
        }

        return score
    }

    /**
     * Returns unfinished tasks first, ordered by priority score.
     */
    fun prioritizeTasks(
        tasks: List<Task>,
        currentTime: Long = System.currentTimeMillis()
    ): List<Task> {
        return tasks.sortedWith(
            compareBy<Task> { it.isCompleted }
                .thenByDescending {
                    calculatePriorityScore(it, currentTime)
                }
                .thenBy { it.dueDate ?: Long.MAX_VALUE }
                .thenByDescending { it.createdAt }
        )
    }
}
