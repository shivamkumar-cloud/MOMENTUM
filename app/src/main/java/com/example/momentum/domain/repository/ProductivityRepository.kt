package com.example.momentum.domain.repository

import com.example.momentum.domain.model.Completion
import com.example.momentum.domain.model.ProductivityRecord
import kotlinx.coroutines.flow.Flow

interface ProductivityRepository {

    fun getProductivityRecords(): Flow<List<ProductivityRecord>>

    fun getProductivityRecordsForRange(
        startDate: String,
        endDate: String
    ): Flow<List<ProductivityRecord>>

    suspend fun getProductivityRecord(
        date: String
    ): ProductivityRecord?

    suspend fun saveProductivityRecord(
        record: ProductivityRecord
    )

    suspend fun recordCompletion(
        completion: Completion
    )

    suspend fun getCompletionsForDate(
        date: String
    ): List<Completion>
}