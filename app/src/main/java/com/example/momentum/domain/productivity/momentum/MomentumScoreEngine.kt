package com.example.momentum.domain.productivity.momentum

object MomentumScoreEngine {

    fun calculateDailyScore(
        tasksCompleted: Int,
        totalTasks: Int,
        habitsCompleted: Int,
        focusMinutes: Int,
        currentStreak: Int
    ): Int {
        if (totalTasks == 0 && habitsCompleted == 0 && focusMinutes == 0) return 0

        val taskComponent = if (totalTasks > 0) (tasksCompleted.toDouble() / totalTasks) * 40 else 0.0
        val habitComponent = (habitsCompleted * 10).coerceAtMost(30).toDouble()
        val focusComponent = (focusMinutes / 15 * 5).coerceAtMost(20).toDouble()
        val streakBonus = (currentStreak * 2).coerceAtMost(10).toDouble()

        return (taskComponent + habitComponent + focusComponent + streakBonus).toInt().coerceIn(0, 100)
    }
}
