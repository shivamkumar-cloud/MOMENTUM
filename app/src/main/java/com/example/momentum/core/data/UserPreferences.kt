package com.example.momentum.core.data

import android.content.Context
import android.content.SharedPreferences
import com.example.momentum.core.util.Constants
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Single point of access for all momentum SharedPreferences.
 * Eliminates the duplicated raw-string key access across 5+ classes.
 */
class UserPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE)

    // ── Notifications ────────────────────────────────────────────────────────

    private val _notificationsEnabled = MutableStateFlow(
        prefs.getBoolean(Constants.PREF_NOTIFICATIONS_ENABLED, true)
    )
    val notificationsEnabled: StateFlow<Boolean> = _notificationsEnabled.asStateFlow()

    fun setNotificationsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(Constants.PREF_NOTIFICATIONS_ENABLED, enabled).apply()
        _notificationsEnabled.value = enabled
    }

    fun areNotificationsEnabled(): Boolean =
        prefs.getBoolean(Constants.PREF_NOTIFICATIONS_ENABLED, true)

    // ── Profile ──────────────────────────────────────────────────────────────

    fun getUserName(): String = prefs.getString(Constants.PREF_USER_NAME, "") ?: ""

    fun setUserName(name: String) {
        prefs.edit().putString(Constants.PREF_USER_NAME, name.trim()).apply()
    }

    fun getProfileImageUri(): String? = prefs.getString(Constants.PREF_PROFILE_IMAGE_URI, null)

    fun setProfileImageUri(uri: String?) {
        prefs.edit().putString(Constants.PREF_PROFILE_IMAGE_URI, uri).apply()
    }

    fun clearProfileImageUri() {
        prefs.edit().remove(Constants.PREF_PROFILE_IMAGE_URI).apply()
    }

    // ── Goals ────────────────────────────────────────────────────────────────

    fun getDailyTaskGoal(): Int = prefs.getInt(Constants.PREF_DAILY_TASK_GOAL, 5)

    fun setDailyTaskGoal(goal: Int) {
        require(goal in 1..50) { "Daily goal must be between 1 and 50" }
        prefs.edit().putInt(Constants.PREF_DAILY_TASK_GOAL, goal).apply()
    }

    // ── Onboarding ───────────────────────────────────────────────────────────

    fun isOnboardingDone(): Boolean = prefs.getBoolean(Constants.PREF_ONBOARDING_DONE, false)

    fun setOnboardingDone() {
        prefs.edit().putBoolean(Constants.PREF_ONBOARDING_DONE, true).apply()
    }

    // ── Completion notification deduplication ────────────────────────────────

    fun isCompletionNotifiedForDate(date: String): Boolean =
        prefs.getBoolean(Constants.PREF_COMPLETION_NOTIFIED_PREFIX + date, false)

    fun setCompletionNotifiedForDate(date: String, notified: Boolean) {
        prefs.edit()
            .putBoolean(Constants.PREF_COMPLETION_NOTIFIED_PREFIX + date, notified)
            .apply()
    }

    fun clearCompletionNotifiedForDate(date: String) {
        prefs.edit().remove(Constants.PREF_COMPLETION_NOTIFIED_PREFIX + date).apply()
    }
}
