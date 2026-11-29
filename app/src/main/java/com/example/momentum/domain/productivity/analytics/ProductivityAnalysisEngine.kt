package com.example.momentum.domain.productivity.analytics

import com.example.momentum.domain.model.Task

data class DailyProductivityReport(
    val totalTasks: Int,
    val completedTasks: Int,
    val completionPercentage: Int,
    val focusMinutes: Int,
    val score: Int
)

object ProductivityAnalysisEngine {

    fun generateDailyReport(
        tasks: List<Task>,
        focusMinutes: Int = 0
    ): DailyProductivityReport {
        val total = tasks.size
        val completed = tasks.count { it.isCompleted }
        val percentage = if (total > 0) (completed * 100) / total else 0

        val score = ((percentage * 0.6) + ((focusMinutes / 60.0).coerceAtMost(2.0) * 20)).toInt().coerceIn(0, 100)

        return DailyProductivityReport(
            totalTasks = total,
            completedTasks = completed,
            completionPercentage = percentage,
            focusMinutes = focusMinutes,
            score = score
        )
    }
}
