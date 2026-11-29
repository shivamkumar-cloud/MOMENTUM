package com.example.momentum.feature.analytics

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.momentum.data.local.database.MomentumDatabase
import com.example.momentum.data.repository.ProductivityRepositoryImpl
import com.example.momentum.domain.model.ProductivityRecord
import com.example.momentum.domain.repository.ProductivityRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class AnalyticsViewModel(application: Application) : AndroidViewModel(application) {

    private val database = MomentumDatabase.getDatabase(application)
    private val repository: ProductivityRepository = ProductivityRepositoryImpl(
        database.completionDao(),
        database.focusSessionDao()
    )

    val records: StateFlow<List<ProductivityRecord>> = repository.getProductivityRecords().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )
}
