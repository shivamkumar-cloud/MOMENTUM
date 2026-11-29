package com.example.momentum.feature.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.momentum.data.local.database.MomentumDatabase
import com.example.momentum.data.local.entity.RecurringTaskEntity
import com.example.momentum.data.local.entity.TaskEntity
import com.example.momentum.data.repository.TaskRepositoryImpl
import com.example.momentum.domain.model.Task
import com.example.momentum.domain.repository.TaskRepository
import com.example.momentum.domain.usecase.PrioritizeTasksUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val database = MomentumDatabase.getDatabase(application)
    private val taskDao = database.taskDao()
    private val recurringTaskDao = database.recurringTaskDao()
    private val taskRepository: TaskRepository = TaskRepositoryImpl(taskDao)
    private val prioritizeUseCase = PrioritizeTasksUseCase()

    val tasks: StateFlow<List<TaskEntity>> = taskDao.observeAllTasks().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val recurringTasks: StateFlow<List<RecurringTaskEntity>> = recurringTaskDao.observeAllRecurringTasks().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val prioritizedTasks: StateFlow<List<TaskEntity>> = tasks.map { list ->
        val domainTasks = list.map { entity ->
            Task(
                id = entity.id,
                title = entity.title,
                isCompleted = entity.isCompleted,
                priority = entity.priority,
                dueDate = entity.dueDate,
                scheduledDate = entity.scheduledDate,
                createdAt = entity.createdAt
            )
        }
        val priorityOrder = prioritizeUseCase(domainTasks).map { it.id }.withIndex().associate { it.value to it.index }
        list.sortedBy { priorityOrder[it.id] ?: Int.MAX_VALUE }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun toggleTask(task: TaskEntity) {
        viewModelScope.launch {
            val updated = task.copy(
                isCompleted = !task.isCompleted,
                completedAt = if (!task.isCompleted) System.currentTimeMillis() else null
            )
            taskDao.updateTask(updated)
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            taskDao.deleteTask(task)
        }
    }

    fun addTask(title: String, priority: String, dueDate: Long?) {
        if (title.isBlank()) return
        viewModelScope.launch {
            taskDao.insertTask(
                TaskEntity(
                    title = title.trim(),
                    priority = priority,
                    dueDate = dueDate,
                    scheduledDate = com.example.momentum.core.util.DateUtils.today()
                )
            )
        }
    }
}
