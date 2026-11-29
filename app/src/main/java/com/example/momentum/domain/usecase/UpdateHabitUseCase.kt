package com.example.momentum.domain.usecase

import com.example.momentum.domain.model.Habit
import com.example.momentum.domain.repository.HabitRepository

class UpdateHabitUseCase(private val repository: HabitRepository) {
    suspend operator fun invoke(habit: Habit) = repository.updateHabit(habit)
}
