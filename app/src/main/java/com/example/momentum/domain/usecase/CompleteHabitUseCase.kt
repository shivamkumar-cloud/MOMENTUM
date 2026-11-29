package com.example.momentum.domain.usecase

import com.example.momentum.domain.repository.HabitRepository

class CompleteHabitUseCase(private val repository: HabitRepository) {
    suspend operator fun invoke(id: Long) = repository.completeHabitForToday(id)
}
