
package com.example.momentum.notification.scheduler

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.momentum.notification.receiver.ReminderReceiver
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object ReminderScheduler {

    const val KEY_REMINDER_TYPE = "reminder_type"
    const val KEY_TASK_ID = "task_id"
    const val KEY_TASK_TITLE = "task_title"
    const val KEY_REMINDER_DATE = "reminder_date"

    const val TYPE_PLANNING_5 = "planning_5"
    const val TYPE_PLANNING_10 = "planning_10"
    const val TYPE_PLANNING_16 = "planning_16"

    const val TYPE_TASK_FOLLOW_UP = "task_follow_up"

    const val TYPE_EVENING_19 = "evening_19"
    const val TYPE_EVENING_22 = "evening_22"

    private fun workManager(context: Context): WorkManager {
        return WorkManager.getInstance(context.applicationContext)
    }

    // Cancel only today's planning reminders.
    fun cancelPlanningRemindersForToday(context: Context) {
        val today = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).format(Date())

        listOf(
            TYPE_PLANNING_5,
            TYPE_PLANNING_10,
            TYPE_PLANNING_16
        ).forEach { type ->
            workManager(context).cancelUniqueWork(
                "daily_${type}_$today"
            )
        }
    }

    // Schedule daily planning and evening reminders.
    fun scheduleDailyReminders(context: Context) {
        scheduleDailyReminder(context, TYPE_PLANNING_5, 5)
        scheduleDailyReminder(context, TYPE_PLANNING_10, 10)
        scheduleDailyReminder(context, TYPE_PLANNING_16, 16)

        scheduleDailyReminder(context, TYPE_EVENING_19, 19)
        scheduleDailyReminder(context, TYPE_EVENING_22, 22)
    }

    fun scheduleDailyReminder(
        context: Context,
        reminderType: String,
        hour: Int
    ) {
        val now = Calendar.getInstance()

        val triggerTime = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)

            if (!after(now)) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val date = String.format(
            Locale.US,
            "%04d-%02d-%02d",
            triggerTime.get(Calendar.YEAR),
            triggerTime.get(Calendar.MONTH) + 1,
            triggerTime.get(Calendar.DAY_OF_MONTH)
        )

        val inputData = Data.Builder()
            .putString(KEY_REMINDER_TYPE, reminderType)
            .putString(KEY_REMINDER_DATE, date)
            .build()

        val request = OneTimeWorkRequestBuilder<ReminderReceiver>()
            .setInitialDelay(
                triggerTime.timeInMillis - now.timeInMillis,
                TimeUnit.MILLISECONDS
            )
            .setInputData(inputData)
            .addTag("daily_reminders")
            .build()

        workManager(context).enqueueUniqueWork(
            "daily_${reminderType}_$date",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    // Schedule a follow-up two hours after task creation.
    fun scheduleTaskFollowUp(
        context: Context,
        taskId: Long,
        taskTitle: String
    ) {
        val inputData = Data.Builder()
            .putString(KEY_REMINDER_TYPE, TYPE_TASK_FOLLOW_UP)
            .putLong(KEY_TASK_ID, taskId)
            .putString(KEY_TASK_TITLE, taskTitle)
            .build()

        val request = OneTimeWorkRequestBuilder<ReminderReceiver>()
            .setInitialDelay(2, TimeUnit.HOURS)
            .setInputData(inputData)
            .addTag("task_reminders")
            .build()

        workManager(context).enqueueUniqueWork(
            "task_follow_up_$taskId",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    // Cancel one task's follow-up.
    fun cancelTaskFollowUp(
        context: Context,
        taskId: Long
    ) {
        workManager(context)
            .cancelUniqueWork("task_follow_up_$taskId")
    }

    // Cancel today's evening reminders.
    fun cancelEveningRemindersForToday(context: Context) {
        val today = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).format(Date())

        listOf(
            TYPE_EVENING_19,
            TYPE_EVENING_22
        ).forEach { type ->
            workManager(context).cancelUniqueWork(
                "daily_${type}_$today"
            )
        }
    }

    // Cancel all daily reminders.
    fun cancelDailyReminders(context: Context) {
        workManager(context)
            .cancelAllWorkByTag("daily_reminders")
    }

    // Cancel all task follow-ups.
    fun cancelAllTaskFollowUps(context: Context) {
        workManager(context)
            .cancelAllWorkByTag("task_reminders")
    }

    // Cancel every Momentum reminder.
    fun cancelAllReminders(context: Context) {
        cancelDailyReminders(context)
        cancelAllTaskFollowUps(context)
    }
}
