package com.example.momentum.domain.usecase

import com.example.momentum.domain.model.ProductivityRecord
import com.example.momentum.domain.repository.ProductivityRepository
import kotlinx.coroutines.flow.Flow

class GetProductivityDataUseCase(private val repository: ProductivityRepository) {
    operator fun invoke(): Flow<List<ProductivityRecord>> = repository.getProductivityRecords()
}
