package com.example.momentum.feature.focus

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.momentum.core.util.DateUtils
import com.example.momentum.data.local.database.MomentumDatabase
import com.example.momentum.data.repository.FocusRepositoryImpl
import com.example.momentum.domain.model.FocusSession
import com.example.momentum.domain.repository.FocusRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FocusViewModel(application: Application) : AndroidViewModel(application) {

    private val database = MomentumDatabase.getDatabase(application)
    private val repository: FocusRepository = FocusRepositoryImpl(database.focusSessionDao())

    val focusSessions: StateFlow<List<FocusSession>> = repository.getFocusSessions().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _plannedMinutes = MutableStateFlow(25)
    val plannedMinutes: StateFlow<Int> = _plannedMinutes.asStateFlow()

    private val _secondsRemaining = MutableStateFlow(25 * 60)
    val secondsRemaining: StateFlow<Int> = _secondsRemaining.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private var timerJob: Job? = null
    private var currentSessionId: Long? = null

    fun setPlannedMinutes(minutes: Int) {
        if (_isRunning.value) return
        _plannedMinutes.value = minutes
        _secondsRemaining.value = minutes * 60
    }

    fun startTimer() {
        if (_isRunning.value) return
        _isRunning.value = true

        if (currentSessionId == null) {
            viewModelScope.launch {
                currentSessionId = repository.startFocusSession(
                    FocusSession(
                        plannedMinutes = _plannedMinutes.value,
                        sessionDate = DateUtils.today()
                    )
                )
            }
        }

        timerJob = viewModelScope.launch {
            while (_secondsRemaining.value > 0 && _isRunning.value) {
                delay(1000L)
                _secondsRemaining.value -= 1
            }
            if (_secondsRemaining.value == 0) {
                onTimerFinished()
            }
        }
    }

    fun pauseTimer() {
        _isRunning.value = false
        timerJob?.cancel()
    }

    fun resetTimer() {
        pauseTimer()
        _secondsRemaining.value = _plannedMinutes.value * 60
        currentSessionId = null
    }

    private fun onTimerFinished() {
        _isRunning.value = false
        val id = currentSessionId ?: return
        val totalSecs = _plannedMinutes.value * 60
        val actualSecs = totalSecs - _secondsRemaining.value
        val actualMins = (actualSecs / 60).coerceAtLeast(1)

        viewModelScope.launch {
            repository.completeFocusSession(
                id = id,
                completedAt = System.currentTimeMillis(),
                actualMinutes = actualMins
            )
            currentSessionId = null
        }
    }
}
