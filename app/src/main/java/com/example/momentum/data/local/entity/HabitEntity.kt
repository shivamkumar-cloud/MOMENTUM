package com.example.momentum.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val description: String = "",
    /** "Daily" or "Weekly" */
    val frequency: String = "Daily",
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    /** Date string yyyy-MM-dd when habit was last completed. */
    val lastCompletedDate: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
