package com.example.momentum.domain.usecase

import com.example.momentum.domain.model.Habit
import com.example.momentum.domain.repository.HabitRepository

class AddHabitUseCase(private val repository: HabitRepository) {
    suspend operator fun invoke(habit: Habit): Long = repository.addHabit(habit)
}
