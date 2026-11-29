package com.example.momentum.data.repository

import com.example.momentum.data.local.dao.CompletionDao
import com.example.momentum.data.local.dao.FocusSessionDao
import com.example.momentum.data.local.mapper.toDomain
import com.example.momentum.data.local.mapper.toEntity
import com.example.momentum.domain.model.Completion
import com.example.momentum.domain.model.ProductivityRecord
import com.example.momentum.domain.repository.ProductivityRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProductivityRepositoryImpl(
    private val completionDao: CompletionDao,
    private val focusDao: FocusSessionDao
) : ProductivityRepository {

    override fun getProductivityRecords(): Flow<List<ProductivityRecord>> {
        return completionDao.observeAll().map { completions ->
            val grouped = completions.groupBy { it.dateString }
            grouped.map { (date, list) ->
                val taskCount = list.count { it.taskId != null }
                val habitCount = list.count { it.habitId != null }
                val focusMins = focusDao.getTotalFocusMinutesForDate(date) ?: 0
                val score = calculateScore(taskCount, habitCount, focusMins)
                ProductivityRecord(
                    date = date,
                    completedTasks = taskCount,
                    completedHabits = habitCount,
                    focusMinutes = focusMins,
                    momentumScore = score
                )
            }
        }
    }

    override fun getProductivityRecordsForRange(
        startDate: String,
        endDate: String
    ): Flow<List<ProductivityRecord>> {
        return getProductivityRecords().map { records ->
            records.filter { it.date in startDate..endDate }
        }
    }

    override suspend fun getProductivityRecord(date: String): ProductivityRecord? {
        val completions = completionDao.getForDate(date)
        val taskCount = completions.count { it.taskId != null }
        val habitCount = completions.count { it.habitId != null }
        val focusMins = focusDao.getTotalFocusMinutesForDate(date) ?: 0
        val score = calculateScore(taskCount, habitCount, focusMins)
        return ProductivityRecord(
            date = date,
            completedTasks = taskCount,
            completedHabits = habitCount,
            focusMinutes = focusMins,
            momentumScore = score
        )
    }

    override suspend fun saveProductivityRecord(record: ProductivityRecord) {
        // No-op as productivity record is calculated dynamically from completions & focus
    }

    override suspend fun recordCompletion(completion: Completion) {
        val dateStr = com.example.momentum.core.util.DateUtils.today()
        completionDao.insert(completion.toEntity(dateStr))
    }

    override suspend fun getCompletionsForDate(date: String): List<Completion> {
        return completionDao.getForDate(date).map { it.toDomain() }
    }

    private fun calculateScore(tasks: Int, habits: Int, focusMinutes: Int): Int {
        val taskScore = tasks * 15
        val habitScore = habits * 20
        val focusScore = (focusMinutes / 10) * 5
        return (taskScore + habitScore + focusScore).coerceAtMost(100)
    }
}
