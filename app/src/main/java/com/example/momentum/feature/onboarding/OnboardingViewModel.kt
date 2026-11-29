package com.example.momentum.feature.onboarding

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.momentum.core.data.UserPreferences

class OnboardingViewModel(application: Application) : AndroidViewModel(application) {

    private val userPreferences = UserPreferences(application)

    fun completeOnboarding() {
        userPreferences.setOnboardingDone()
    }

    fun isOnboardingDone(): Boolean {
        return userPreferences.isOnboardingDone()
    }
}
