package com.example.momentum.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.momentum.data.local.database.MomentumDatabase
import com.example.momentum.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.example.momentum.data.local.entity.RecurringTaskEntity
import com.example.momentum.data.local.RecurringTaskGenerator

class TaskViewModel(application: Application) :
    AndroidViewModel(application) {

    private val taskDao =
        MomentumDatabase.getDatabase(application).taskDao()
    private val recurringTaskDao =
        MomentumDatabase.getDatabase(application).recurringTaskDao()

    val tasks: StateFlow<List<TaskEntity>> =
        taskDao.observeAllTasks().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addTask(
        title: String,
        priority: String = "Medium",
        dueDate: Long? = null
    ) {
        val cleanTitle = title.trim()

        if (cleanTitle.isBlank()) return

        val validPriority = when (priority) {
            "High", "Medium", "Low" -> priority
            else -> "Medium"
        }

        viewModelScope.launch {
            taskDao.insertTask(
                TaskEntity(
                    title = cleanTitle,
                    priority = validPriority,
                    dueDate = dueDate
                )
            )
        }
    }

    fun toggleTask(task: TaskEntity) {
        viewModelScope.launch {
            taskDao.updateTask(
                task.copy(
                    isCompleted = !task.isCompleted
                )
            )
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            taskDao.deleteTask(task)
        }
    }


    fun addRecurringTask(
        title: String,
        priority: String = "Medium",
        repeatType: String = "Daily",
        dueTime: String? = null
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isBlank()) return

        val validPriority = when (priority) {
            "High", "Medium", "Low" -> priority
            else -> "Medium"
        }

        // The generator currently supports daily recurrence only.
        if (repeatType != "Daily") return

        viewModelScope.launch {
            // First, save the recurring rule.
            recurringTaskDao.insertRecurringTask(
                RecurringTaskEntity(
                    title = cleanTitle,
                    priority = validPriority,
                    repeatType = repeatType,
                    dueTime = dueTime
                )
            )

            // Then generate today's occurrence immediately.
            val generator = RecurringTaskGenerator(
                taskDao = taskDao,
                recurringTaskDao = recurringTaskDao
            )

            generator.generateDailyOccurrences()
        }
    }
}