package com.example.momentum.data.repository

import com.example.momentum.core.util.DateUtils
import com.example.momentum.data.local.dao.HabitDao
import com.example.momentum.data.local.mapper.toDomain
import com.example.momentum.data.local.mapper.toEntity
import com.example.momentum.domain.model.Habit
import com.example.momentum.domain.repository.HabitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HabitRepositoryImpl(private val habitDao: HabitDao) : HabitRepository {

    override fun getHabits(): Flow<List<Habit>> =
        habitDao.observeAllHabits().map { list -> list.map { it.toDomain() } }

    override suspend fun getHabitById(id: Long): Habit? =
        habitDao.getHabitById(id)?.toDomain()

    override suspend fun addHabit(habit: Habit): Long =
        habitDao.insertHabit(habit.toEntity().copy(id = 0))

    override suspend fun updateHabit(habit: Habit) =
        habitDao.updateHabit(habit.toEntity())

    override suspend fun deleteHabit(id: Long) =
        habitDao.deleteHabitById(id)

    override suspend fun completeHabitForToday(id: Long) {
        val habit = habitDao.getHabitById(id) ?: return
        val today = DateUtils.today()
        if (habit.lastCompletedDate == today) return // already done

        val yesterday = DateUtils.timestampToDateString(
            DateUtils.previousDayMillis(DateUtils.todayStartMillis())
        )

        val newStreak = if (habit.lastCompletedDate == yesterday) {
            habit.currentStreak + 1
        } else {
            1
        }
        val newBest = maxOf(habit.bestStreak, newStreak)

        habitDao.updateHabitCompletion(
            id = id,
            date = today,
            currentStreak = newStreak,
            bestStreak = newBest
        )
    }

    override suspend fun undoHabitCompletion(id: Long) {
        val habit = habitDao.getHabitById(id) ?: return
        val today = DateUtils.today()
        if (habit.lastCompletedDate != today) return

        val yesterday = DateUtils.timestampToDateString(
            DateUtils.previousDayMillis(DateUtils.todayStartMillis())
        )

        // Calculate what yesterday's streak would have been
        val previousStreak = if (habit.currentStreak > 1) habit.currentStreak - 1 else 0

        habitDao.updateHabit(
            habit.copy(
                lastCompletedDate = if (previousStreak > 0) yesterday else null,
                currentStreak = previousStreak
            )
        )
    }
}
