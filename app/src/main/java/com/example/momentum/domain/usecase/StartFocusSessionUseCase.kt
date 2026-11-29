package com.example.momentum.domain.usecase

import com.example.momentum.domain.model.FocusSession
import com.example.momentum.domain.repository.FocusRepository

class StartFocusSessionUseCase(private val repository: FocusRepository) {
    suspend operator fun invoke(session: FocusSession): Long = repository.startFocusSession(session)
}
