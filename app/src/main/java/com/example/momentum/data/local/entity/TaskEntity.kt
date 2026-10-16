package com.example.momentum.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

@Entity(tableName = "tasks")
data class TaskEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val title: String,

    val isCompleted: Boolean = false,

    val createdAt: Long = System.currentTimeMillis(),

    val priority: String = "Medium",

    val dueDate: Long? = null
)
@ColumnInfo(defaultValue = "'Medium'")
val priority: String = "Medium"

val dueDate: Long? = null
