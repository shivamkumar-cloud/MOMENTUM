package com.example.momentum.domain.usecase

import com.example.momentum.domain.model.FocusSession
import com.example.momentum.domain.repository.FocusRepository
import kotlinx.coroutines.flow.Flow

class GetFocusSessionsUseCase(private val repository: FocusRepository) {
    operator fun invoke(): Flow<List<FocusSession>> = repository.getFocusSessions()
}
