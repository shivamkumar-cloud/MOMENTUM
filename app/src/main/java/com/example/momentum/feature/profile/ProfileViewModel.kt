package com.example.momentum.feature.profile

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import com.example.momentum.core.data.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val userPreferences = UserPreferences(application)

    private val _userName = MutableStateFlow(userPreferences.getUserName())
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _profileImageUri = MutableStateFlow<Uri?>(
        userPreferences.getProfileImageUri()?.let { Uri.parse(it) }
    )
    val profileImageUri: StateFlow<Uri?> = _profileImageUri.asStateFlow()

    private val _dailyGoal = MutableStateFlow(userPreferences.getDailyTaskGoal())
    val dailyGoal: StateFlow<Int> = _dailyGoal.asStateFlow()

    fun updateUserName(name: String) {
        userPreferences.setUserName(name)
        _userName.value = name.trim()
    }

    fun updateProfileImage(uri: Uri?) {
        userPreferences.setProfileImageUri(uri?.toString())
        _profileImageUri.value = uri
    }

    fun removeProfileImage() {
        userPreferences.clearProfileImageUri()
        _profileImageUri.value = null
    }

    fun updateDailyGoal(goal: Int) {
        if (goal in 1..50) {
            userPreferences.setDailyTaskGoal(goal)
            _dailyGoal.value = goal
        }
    }
}
