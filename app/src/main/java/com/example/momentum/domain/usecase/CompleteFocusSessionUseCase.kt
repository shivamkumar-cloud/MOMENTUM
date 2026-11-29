package com.example.momentum.domain.usecase

import com.example.momentum.domain.repository.FocusRepository

class CompleteFocusSessionUseCase(private val repository: FocusRepository) {
    suspend operator fun invoke(id: Long, completedAt: Long = System.currentTimeMillis(), actualMinutes: Int) {
        repository.completeFocusSession(id, completedAt, actualMinutes)
    }
}
