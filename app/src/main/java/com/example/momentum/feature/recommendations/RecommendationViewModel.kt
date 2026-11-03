
package com.example.momentum.feature.recommendation

import androidx.lifecycle.ViewModel
import com.example.momentum.domain.model.Recommendation
import com.example.momentum.domain.model.Task
import com.example.momentum.domain.productivity.recommendation.RecommendationEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class RecommendationViewModel : ViewModel() {

    private val _recommendations =
        MutableStateFlow<List<Recommendation>>(emptyList())

    val recommendations: StateFlow<List<Recommendation>> =
        _recommendations.asStateFlow()

    fun updateTasks(tasks: List<Task>) {
        _recommendations.value =
            RecommendationEngine.generateRecommendations(tasks)
    }
}
