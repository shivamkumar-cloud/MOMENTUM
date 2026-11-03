
package com.example.momentum.notification.receiver

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.momentum.data.local.database.MomentumDatabase
import com.example.momentum.data.local.entity.TaskEntity
import com.example.momentum.notification.manager.MomentumNotificationManager
import com.example.momentum.notification.scheduler.ReminderScheduler
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReminderReceiver(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    private val preferences = applicationContext.getSharedPreferences(
        "momentum_user",
        Context.MODE_PRIVATE
    )

    override suspend fun doWork(): Result {

        if (!preferences.getBoolean("notifications_enabled", true)) {
            return Result.success()
        }

        val reminderType = inputData.getString(
            ReminderScheduler.KEY_REMINDER_TYPE
        ) ?: return Result.failure()

        val today = getTodayDate()

        // Prevent delayed daily reminders from being sent on the wrong date.
        if (reminderType != ReminderScheduler.TYPE_TASK_FOLLOW_UP) {
            val scheduledDate = inputData.getString(
                ReminderScheduler.KEY_REMINDER_DATE
            ) ?: return Result.failure()

            if (scheduledDate != today) {
                return Result.success()
            }
        }

        val database = MomentumDatabase.getDatabase(applicationContext)
        val taskDao = database.taskDao()

        val allTasks = taskDao.observeAllTasks().first()

        val todayTasks = allTasks.filter { task ->
            getTaskDate(task) == today
        }

        when (reminderType) {

            // Two-hour task follow-up.
            ReminderScheduler.TYPE_TASK_FOLLOW_UP -> {

                val taskId = inputData.getLong(
                    ReminderScheduler.KEY_TASK_ID,
                    -1L
                )

                val task = allTasks.find { it.id == taskId }

                if (task != null && !task.isCompleted) {

                    val title = inputData.getString(
                        ReminderScheduler.KEY_TASK_TITLE
                    ) ?: task.title

                    MomentumNotificationManager.showNotification(
                        applicationContext,
                        "Your goal is waiting! 🚀",
                        "You added \"$title\" a little while ago. Take the first step now—even a little progress is better than putting it off.",
                        taskId.toInt()
                    )
                }
            }

            // Morning and afternoon planning reminders.
            ReminderScheduler.TYPE_PLANNING_5,
            ReminderScheduler.TYPE_PLANNING_10,
            ReminderScheduler.TYPE_PLANNING_16 -> {

                if (todayTasks.isEmpty()) {

                    val message = when (reminderType) {

                        ReminderScheduler.TYPE_PLANNING_5 ->
                            "Good morning! ☀️ A fresh day means a fresh opportunity. Take a moment to plan what matters most today. Your progress starts with one small decision."

                        ReminderScheduler.TYPE_PLANNING_10 ->
                            "Your day is already underway! 🌱 Have you decided what deserves your attention today? Add a task and give your goals a clear direction."

                        else ->
                            "There's still time to plan your day! ⏳ Choose one meaningful task to focus on. A small step today can make a real difference."
                    }

                    MomentumNotificationManager.showNotification(
                        applicationContext,
                        "Make today count",
                        message,
                        getNotificationId(reminderType, today)
                    )

                } else {
                    cancelRemainingPlanningReminders(today)
                }

                // Schedule the next daily reminder cycle.
                if (reminderType == ReminderScheduler.TYPE_PLANNING_5) {
                    ReminderScheduler.scheduleDailyReminders(
                        applicationContext
                    )
                }
            }

            // Evening reminders.
            ReminderScheduler.TYPE_EVENING_19,
            ReminderScheduler.TYPE_EVENING_22 -> {

                val pendingTasks = todayTasks.filter {
                    !it.isCompleted
                }

                if (pendingTasks.isNotEmpty()) {

                    val message = if (
                        reminderType == ReminderScheduler.TYPE_EVENING_19
                    ) {
                        "The day isn't over yet! 🌇 You still have ${pendingTasks.size} task(s) waiting. Choose your most important one and give it your attention. You can still finish strong."
                    } else {
                        "Before you call it a day, take a look at what's left. Don't worry about doing everything perfectly. Decide what deserves your attention and prepare for a stronger tomorrow."
                    }

                    MomentumNotificationManager.showNotification(
                        applicationContext,
                        "A little more progress?",
                        message,
                        getNotificationId(reminderType, today)
                    )
                }
            }

            else -> return Result.failure()
        }

        return Result.success()
    }

    private fun getTodayDate(): String {
        return SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).format(Date())
    }

    private fun getTaskDate(task: TaskEntity): String {
        return task.scheduledDate ?: SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).format(Date(task.createdAt))
    }

    private fun getNotificationId(
        type: String,
        date: String
    ): Int {
        return 1000 + (type + date).hashCode()
            .and(0x7FFFFFFF) % 100000
    }

    private fun cancelRemainingPlanningReminders(today: String) {

        val workManager = WorkManager.getInstance(applicationContext)

        listOf(
            ReminderScheduler.TYPE_PLANNING_10,
            ReminderScheduler.TYPE_PLANNING_16
        ).forEach { type ->
            workManager.cancelUniqueWork(
                "daily_${type}_$today"
            )
        }
    }
}
