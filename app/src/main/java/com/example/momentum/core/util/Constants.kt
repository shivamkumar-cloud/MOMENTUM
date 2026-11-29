package com.example.momentum.core.util

object Constants {
    // SharedPreferences file name
    const val PREFS_NAME = "momentum_user"

    // Preferences keys
    const val PREF_NOTIFICATIONS_ENABLED = "notifications_enabled"
    const val PREF_USER_NAME = "user_name"
    const val PREF_PROFILE_IMAGE_URI = "profile_image_uri"
    const val PREF_DAILY_TASK_GOAL = "daily_task_goal"
    const val PREF_ONBOARDING_DONE = "onboarding_complete"
    const val PREF_COMPLETION_NOTIFIED_PREFIX = "completion_notified_"

    // Task priorities
    const val PRIORITY_HIGH = "High"
    const val PRIORITY_MEDIUM = "Medium"
    const val PRIORITY_LOW = "Low"
    val VALID_PRIORITIES = listOf(PRIORITY_HIGH, PRIORITY_MEDIUM, PRIORITY_LOW)

    // Recurrence types
    const val REPEAT_DAILY = "Daily"
    const val REPEAT_WEEKLY = "Weekly"

    // Notification IDs
    const val NOTIFICATION_ID_COMPLETION = 3000
    const val NOTIFICATION_ID_NEXT_TASK = 3001

    // App version
    const val APP_VERSION = "1.1.0"
}
