
package com.example.momentum.feature.settings

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.example.momentum.notification.scheduler.ReminderScheduler
class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val preferences = application.getSharedPreferences(
        "momentum_user",
        Context.MODE_PRIVATE
    )

    private val _notificationsEnabled = MutableStateFlow(
        preferences.getBoolean("notifications_enabled", true)
    )
    val notificationsEnabled: StateFlow<Boolean> =
        _notificationsEnabled.asStateFlow()

    fun updateNotificationsEnabled(enabled: Boolean) {
        preferences.edit()
            .putBoolean("notifications_enabled", enabled)
            .apply()

        _notificationsEnabled.value = enabled

        if (enabled) {
            ReminderScheduler.scheduleDailyReminders(getApplication())
        } else {
            ReminderScheduler.cancelAllReminders(getApplication())
        }
    }
}
