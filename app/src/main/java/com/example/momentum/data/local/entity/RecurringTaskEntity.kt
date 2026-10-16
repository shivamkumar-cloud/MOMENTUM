package com.example.momentum.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recurring_tasks")
data class RecurringTaskEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val title: String,

    val priority: String = "Medium",

    // Daily recurrence rule
    val repeatType: String = "Daily",

    // Optional time for the task to be due each day
    val dueTime: String? = null,

    val isActive: Boolean = true,

    val createdAt: Long = System.currentTimeMillis()
)
