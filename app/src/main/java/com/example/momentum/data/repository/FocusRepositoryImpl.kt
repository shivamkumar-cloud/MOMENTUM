package com.example.momentum.data.repository

import com.example.momentum.data.local.dao.FocusSessionDao
import com.example.momentum.data.local.mapper.toDomain
import com.example.momentum.data.local.mapper.toEntity
import com.example.momentum.domain.model.FocusSession
import com.example.momentum.domain.repository.FocusRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FocusRepositoryImpl(private val dao: FocusSessionDao) : FocusRepository {

    override fun getFocusSessions(): Flow<List<FocusSession>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun getFocusSessionsForDate(date: String): Flow<List<FocusSession>> =
        dao.observeForDate(date).map { list -> list.map { it.toDomain() } }

    override suspend fun getFocusSessionById(id: Long): FocusSession? =
        dao.getById(id)?.toDomain()

    override suspend fun startFocusSession(session: FocusSession): Long =
        dao.insert(session.toEntity().copy(id = 0))

    override suspend fun completeFocusSession(
        id: Long,
        completedAt: Long,
        actualMinutes: Int
    ) {
        val entity = dao.getById(id) ?: return
        dao.update(
            entity.copy(
                completedAt = completedAt,
                actualMinutes = actualMinutes,
                isCompleted = true
            )
        )
    }

    override suspend fun deleteFocusSession(id: Long) =
        dao.deleteById(id)

    override suspend fun getTotalFocusMinutesForDate(date: String): Int =
        dao.getTotalFocusMinutesForDate(date) ?: 0
}
