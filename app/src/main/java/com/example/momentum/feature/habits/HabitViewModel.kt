package com.example.momentum.feature.habits

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.momentum.data.local.database.MomentumDatabase
import com.example.momentum.data.repository.HabitRepositoryImpl
import com.example.momentum.domain.model.Habit
import com.example.momentum.domain.repository.HabitRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HabitViewModel(application: Application) : AndroidViewModel(application) {

    private val database = MomentumDatabase.getDatabase(application)
    private val repository: HabitRepository = HabitRepositoryImpl(database.habitDao())

    val habits: StateFlow<List<Habit>> = repository.getHabits().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun addHabit(name: String, description: String = "", frequency: String = "Daily") {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addHabit(
                Habit(
                    name = name.trim(),
                    description = description.trim(),
                    frequency = frequency
                )
            )
        }
    }

    fun completeHabit(id: Long) {
        viewModelScope.launch {
            repository.completeHabitForToday(id)
        }
    }

    fun undoHabit(id: Long) {
        viewModelScope.launch {
            repository.undoHabitCompletion(id)
        }
    }

    fun deleteHabit(id: Long) {
        viewModelScope.launch {
            repository.deleteHabit(id)
        }
    }
}
