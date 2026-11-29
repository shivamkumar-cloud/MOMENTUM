package com.example.momentum.feature.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.momentum.core.common.Result
import com.example.momentum.core.common.UiState
import com.example.momentum.core.data.UserPreferences
import com.example.momentum.data.repository.AuthRepositoryImpl
import com.example.momentum.domain.repository.AuthRepository
import com.example.momentum.domain.repository.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val userPreferences = UserPreferences(application)
    val authRepository: AuthRepository = AuthRepositoryImpl(application, userPreferences)

    val currentUser: StateFlow<User?> = authRepository.currentUserFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    private val _authState = MutableStateFlow<UiState<User>>(UiState.Idle)
    val authState: StateFlow<UiState<User>> = _authState.asStateFlow()

    private val _resetPasswordState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val resetPasswordState: StateFlow<UiState<Unit>> = _resetPasswordState.asStateFlow()

    fun login(email: String, pass: String) {
        viewModelScope.launch {
            _authState.value = UiState.Loading
            when (val result = authRepository.login(email, pass)) {
                is Result.Success -> _authState.value = UiState.Success(result.data)
                is Result.Error -> _authState.value = UiState.Error(result.message)
                is Result.Loading -> _authState.value = UiState.Loading
            }
        }
    }

    fun signUp(name: String, email: String, pass: String) {
        viewModelScope.launch {
            _authState.value = UiState.Loading
            when (val result = authRepository.signUp(name, email, pass)) {
                is Result.Success -> _authState.value = UiState.Success(result.data)
                is Result.Error -> _authState.value = UiState.Error(result.message)
                is Result.Loading -> _authState.value = UiState.Loading
            }
        }
    }

    fun sendPasswordReset(email: String) {
        viewModelScope.launch {
            _resetPasswordState.value = UiState.Loading
            when (val result = authRepository.sendPasswordResetEmail(email)) {
                is Result.Success -> _resetPasswordState.value = UiState.Success(Unit)
                is Result.Error -> _resetPasswordState.value = UiState.Error(result.message)
                is Result.Loading -> _resetPasswordState.value = UiState.Loading
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _authState.value = UiState.Idle
        }
    }

    fun resetState() {
        _authState.value = UiState.Idle
        _resetPasswordState.value = UiState.Idle
    }
}
