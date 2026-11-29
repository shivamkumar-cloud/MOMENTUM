package com.example.momentum.domain.usecase

import com.example.momentum.domain.model.Habit
import com.example.momentum.domain.repository.HabitRepository
import kotlinx.coroutines.flow.Flow

class GetHabitsUseCase(private val repository: HabitRepository) {
    operator fun invoke(): Flow<List<Habit>> = repository.getHabits()
}
