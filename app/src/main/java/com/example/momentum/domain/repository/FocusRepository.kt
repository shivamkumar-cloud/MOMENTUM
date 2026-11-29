package com.example.momentum.domain.repository

import com.example.momentum.domain.model.FocusSession
import kotlinx.coroutines.flow.Flow

interface FocusRepository {
    fun getFocusSessions(): Flow<List<FocusSession>>
    fun getFocusSessionsForDate(date: String): Flow<List<FocusSession>>
    suspend fun getFocusSessionById(id: Long): FocusSession?
    suspend fun startFocusSession(session: FocusSession): Long
    suspend fun completeFocusSession(id: Long, completedAt: Long, actualMinutes: Int)
    suspend fun deleteFocusSession(id: Long)
    suspend fun getTotalFocusMinutesForDate(date: String): Int
}
