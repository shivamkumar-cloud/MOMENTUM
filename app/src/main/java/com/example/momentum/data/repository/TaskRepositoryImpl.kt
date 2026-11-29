package com.example.momentum.data.repository

import com.example.momentum.data.local.dao.TaskDao
import com.example.momentum.data.local.entity.TaskEntity
import com.example.momentum.data.local.mapper.toDomain
import com.example.momentum.data.local.mapper.toEntity
import com.example.momentum.domain.model.Task
import com.example.momentum.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TaskRepositoryImpl(private val taskDao: TaskDao) : TaskRepository {

    override fun getTasks(): Flow<List<Task>> =
        taskDao.observeAllTasks().map { list -> list.map { it.toDomain() } }

    override fun getTasksForDate(date: String): Flow<List<Task>> =
        taskDao.observeTasksForScheduledDate(date).map { list -> list.map { it.toDomain() } }

    override suspend fun getTaskById(id: Long): Task? =
        taskDao.getTaskById(id)?.toDomain()

    override suspend fun addTask(task: Task): Long =
        taskDao.insertTask(task.toEntity().copy(id = 0))

    override suspend fun updateTask(task: Task) =
        taskDao.updateTask(task.toEntity())

    override suspend fun deleteTask(task: Task) =
        taskDao.deleteTask(task.toEntity())

    override suspend fun completeTask(id: Long, completedAt: Long) {
        val entity = taskDao.getTaskById(id) ?: return
        taskDao.updateTask(entity.copy(isCompleted = true, completedAt = completedAt))
    }

    override suspend fun reopenTask(id: Long) {
        val entity = taskDao.getTaskById(id) ?: return
        taskDao.updateTask(entity.copy(isCompleted = false, completedAt = null))
    }
}
