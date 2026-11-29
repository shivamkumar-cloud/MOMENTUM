package com.example.momentum.domain.model

data class Habit(
    val id: Long = 0,
    val name: String,
    val description: String = "",
    /** "Daily" or "Weekly" */
    val frequency: String = "Daily",
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    /** yyyy-MM-dd string of last completion */
    val lastCompletedDate: String? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    val isCompletedToday: Boolean
        get() = lastCompletedDate != null &&
            lastCompletedDate == com.example.momentum.core.util.DateUtils.today()
}
