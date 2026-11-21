
package com.example.momentum.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.momentum.data.local.database.MomentumDatabase
import com.example.momentum.data.local.entity.RecurringTaskEntity
import com.example.momentum.data.local.entity.TaskEntity
import com.example.momentum.data.local.RecurringTaskGenerator
import com.example.momentum.domain.model.Task
import com.example.momentum.domain.usecase.PrioritizeTasksUseCase
import com.example.momentum.notification.manager.MomentumNotificationManager
import com.example.momentum.notification.scheduler.ReminderScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// ---------------------------------------------------------
// ANALYTICS DATA MODELS
// ---------------------------------------------------------

data class WeeklyActivity(
    val date: String,
    val dayLabel: String,
    val completedCount: Int,
    val isToday: Boolean
)

data class StreakStats(
    val currentStreak: Int,
    val bestStreak: Int
)

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    // ---------------------------------------------------------
    // DATABASE AND DEPENDENCIES
    // ---------------------------------------------------------

    private val database = MomentumDatabase.getDatabase(application)

    private val taskDao = database.taskDao()
    private val recurringTaskDao = database.recurringTaskDao()

    private val prioritizeTasksUseCase = PrioritizeTasksUseCase()

    private val preferences = application.getSharedPreferences(
        "momentum_user",
        Context.MODE_PRIVATE
    )

    private val appContext: Application
        get() = getApplication()

    // ---------------------------------------------------------
    // TASK STATE
    // ---------------------------------------------------------

    val tasks: StateFlow<List<TaskEntity>> =
        taskDao.observeAllTasks().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Prioritized tasks.
    val prioritizedTasks: StateFlow<List<TaskEntity>> =
        tasks.map { taskEntities ->

            val domainTasks = taskEntities.map { entity ->
                Task(
                    id = entity.id,
                    title = entity.title,
                    isCompleted = entity.isCompleted,
                    priority = entity.priority,
                    dueDate = entity.dueDate,
                    scheduledDate = entity.scheduledDate,
                    createdAt = entity.createdAt
                )
            }

            val priorityOrder = prioritizeTasksUseCase(domainTasks)
                .map { it.id }
                .withIndex()
                .associate { it.value to it.index }

            taskEntities.sortedBy { entity ->
                priorityOrder[entity.id] ?: Int.MAX_VALUE
            }

        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // ---------------------------------------------------------
    // GENERAL TASK STATISTICS
    // ---------------------------------------------------------

    val completedTaskCount: StateFlow<Int> =
        tasks.map { taskList ->
            taskList.count { it.isCompleted }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    val totalTaskCount: StateFlow<Int> =
        tasks.map { taskList ->
            taskList.size
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    val completionPercent: StateFlow<Int> =
        tasks.map { taskList ->

            if (taskList.isEmpty()) {
                0
            } else {
                (
                        taskList.count { it.isCompleted } * 100 /
                                taskList.size
                        )
            }

        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    // ---------------------------------------------------------
    // COMPLETION TIMESTAMPS
    // ---------------------------------------------------------

    // Actual completion timestamps from Room.
    val completionTimestamps: StateFlow<List<Long>> =
        taskDao.observeCompletionTimestamps().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // ---------------------------------------------------------
    // DATE HELPERS
    // ---------------------------------------------------------

    private fun getDateFormatter(): SimpleDateFormat {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US)
    }

    private fun getTodayDate(): String {
        return getDateFormatter().format(Date())
    }

    // Convert timestamp into the start of its local calendar day.
    private fun getLocalDayStart(timestamp: Long): Long {

        return Calendar.getInstance().apply {
            timeInMillis = timestamp

            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    // Supports older tasks without a scheduledDate.
    private fun getTaskDate(task: TaskEntity): String {
        return task.scheduledDate ?: getDateFormatter().format(
            Date(task.createdAt)
        )
    }

    // ---------------------------------------------------------
    // WEEKLY PRODUCTIVITY ANALYTICS
    // ---------------------------------------------------------

    private fun calculateWeeklyActivity(
        timestamps: List<Long>
    ): List<WeeklyActivity> {

        val dateFormatter = getDateFormatter()

        // Count completed tasks for each local calendar date.
        val completedByDate = timestamps
            .groupingBy { timestamp ->
                dateFormatter.format(Date(timestamp))
            }
            .eachCount()

        val today = getTodayDate()

        // Find Monday of the current week.
        val calendar = Calendar.getInstance().apply {

            firstDayOfWeek = Calendar.MONDAY

            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)

            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // Generate Monday through Sunday.
        return (0..6).map {

            val date = dateFormatter.format(calendar.time)
            val dayLabel = SimpleDateFormat(
                "EEE",
                Locale.US
            ).format(calendar.time)

            val activity = WeeklyActivity(
                date = date,
                dayLabel = dayLabel,
                completedCount = completedByDate[date] ?: 0,
                isToday = date == today
            )

            calendar.add(Calendar.DAY_OF_MONTH, 1)

            activity
        }
    }

    // Weekly activity StateFlow.
    val weeklyActivity: StateFlow<List<WeeklyActivity>> =
        completionTimestamps.map { timestamps ->
            calculateWeeklyActivity(timestamps)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Total tasks completed during the current week.
    val weeklyCompletedCount: StateFlow<Int> =
        weeklyActivity.map { activity ->
            activity.sumOf { it.completedCount }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    // ---------------------------------------------------------
    // CURRENT AND BEST STREAK
    // ---------------------------------------------------------

    private fun calculateStreakStats(
        timestamps: List<Long>
    ): StreakStats {

        if (timestamps.isEmpty()) {
            return StreakStats(
                currentStreak = 0,
                bestStreak = 0
            )
        }

        // Unique local calendar days with completed tasks.
        val completedDays = timestamps
            .map { getLocalDayStart(it) }
            .distinct()
            .sorted()

        val completedDaySet = completedDays.toSet()

        // Calculate best historical streak.
        var bestStreak = 1
        var runningStreak = 1

        for (index in 1 until completedDays.size) {

            val previousDay = completedDays[index - 1]
            val currentDay = completedDays[index]

            val expectedNextDay = Calendar.getInstance().apply {
                timeInMillis = previousDay
                add(Calendar.DAY_OF_MONTH, 1)
            }.timeInMillis

            if (currentDay == expectedNextDay) {
                runningStreak++
            } else {
                runningStreak = 1
            }

            bestStreak = maxOf(bestStreak, runningStreak)
        }

        // Calculate current streak.
        val today = getLocalDayStart(System.currentTimeMillis())

        val yesterday = Calendar.getInstance().apply {
            timeInMillis = today
            add(Calendar.DAY_OF_MONTH, -1)
        }.timeInMillis

        // If no task was completed today, allow yesterday
        // to keep the current streak alive.
        var streakDate = when {
            today in completedDaySet -> today
            yesterday in completedDaySet -> yesterday
            else -> return StreakStats(
                currentStreak = 0,
                bestStreak = bestStreak
            )
        }

        var currentStreak = 0

        while (streakDate in completedDaySet) {

            currentStreak++

            streakDate = Calendar.getInstance().apply {
                timeInMillis = streakDate
                add(Calendar.DAY_OF_MONTH, -1)
            }.timeInMillis
        }

        return StreakStats(
            currentStreak = currentStreak,
            bestStreak = bestStreak
        )
    }

    // Reactive streak statistics.
    val streakStats: StateFlow<StreakStats> =
        completionTimestamps.map { timestamps ->
            calculateStreakStats(timestamps)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = StreakStats(
                currentStreak = 0,
                bestStreak = 0
            )
        )

    val currentStreak: StateFlow<Int> =
        streakStats.map { it.currentStreak }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    val bestStreak: StateFlow<Int> =
        streakStats.map { it.bestStreak }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    // ---------------------------------------------------------
    // RECURRING TASK STATE
    // ---------------------------------------------------------

    val recurringTasks: StateFlow<List<RecurringTaskEntity>> =
        recurringTaskDao.observeAllRecurringTasks().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val activeRecurringTaskCount: StateFlow<Int> =
        recurringTasks.map { rules ->
            rules.count { it.isActive }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    val pausedRecurringTaskCount: StateFlow<Int> =
        recurringTasks.map { rules ->
            rules.count { !it.isActive }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    // ---------------------------------------------------------
    // NOTIFICATION HELPERS
    // ---------------------------------------------------------

    private fun areNotificationsEnabled(): Boolean {
        return preferences.getBoolean("notifications_enabled", true)
    }

    // ---------------------------------------------------------
    // ADD TASK
    // ---------------------------------------------------------

    fun addTask(
        title: String,
        priority: String = "Medium",
        dueDate: Long? = null
    ) {

        val cleanTitle = title.trim()
        if (cleanTitle.isBlank()) return

        val validPriority = validatePriority(priority)

        viewModelScope.launch {

            val today = getTodayDate()

            val taskId = taskDao.insertTask(
                TaskEntity(
                    title = cleanTitle,
                    priority = validPriority,
                    dueDate = dueDate,
                    scheduledDate = today
                )
            )

            preferences.edit()
                .putBoolean("completion_notified_$today", false)
                .apply()

            if (areNotificationsEnabled()) {

                ReminderScheduler.cancelPlanningRemindersForToday(
                    appContext
                )

                ReminderScheduler.scheduleTaskFollowUp(
                    context = appContext,
                    taskId = taskId,
                    taskTitle = cleanTitle
                )
            }
        }
    }

    // ---------------------------------------------------------
    // COMPLETE OR REOPEN TASK
    // ---------------------------------------------------------

    fun toggleTask(task: TaskEntity) {

        viewModelScope.launch {

            val newCompletionStatus = !task.isCompleted

            val updatedTask = task.copy(
                isCompleted = newCompletionStatus,

                completedAt = if (newCompletionStatus) {
                    System.currentTimeMillis()
                } else {
                    null
                }
            )

            taskDao.updateTask(updatedTask)

            if (updatedTask.isCompleted) {

                ReminderScheduler.cancelTaskFollowUp(
                    appContext,
                    task.id
                )

                sendCompletionNotification()

            } else {

                if (areNotificationsEnabled()) {

                    ReminderScheduler.scheduleTaskFollowUp(
                        context = appContext,
                        taskId = task.id,
                        taskTitle = task.title
                    )
                }
            }
        }
    }

    // ---------------------------------------------------------
    // DELETE TASK
    // ---------------------------------------------------------

    fun deleteTask(task: TaskEntity) {

        viewModelScope.launch {

            taskDao.deleteTask(task)

            ReminderScheduler.cancelTaskFollowUp(
                appContext,
                task.id
            )
        }
    }

    // ---------------------------------------------------------
    // COMPLETION NOTIFICATION
    // ---------------------------------------------------------

    private suspend fun sendCompletionNotification() {

        if (!areNotificationsEnabled()) return

        val today = getTodayDate()

        val todayTasks = taskDao.observeAllTasks()
            .first()
            .filter { task ->
                getTaskDate(task) == today
            }

        if (todayTasks.isEmpty()) return

        val pendingTasks = todayTasks
            .filter { !it.isCompleted }
            .sortedWith(
                compareBy<TaskEntity> {
                    when (it.priority) {
                        "High" -> 1
                        "Medium" -> 2
                        "Low" -> 3
                        else -> 4
                    }
                }.thenBy {
                    it.dueDate ?: Long.MAX_VALUE
                }
            )

        if (pendingTasks.isEmpty()) {

            val completionKey = "completion_notified_$today"

            ReminderScheduler.cancelEveningRemindersForToday(
                appContext
            )

            if (!preferences.getBoolean(completionKey, false)) {

                val notificationSent =
                    MomentumNotificationManager.showNotification(
                        appContext,
                        "You did it! 🏆",
                        "Every task on today's list is complete. Take a moment to appreciate your effort. Consistency is how great progress is built.",
                        3000
                    )

                if (notificationSent) {

                    preferences.edit()
                        .putBoolean(completionKey, true)
                        .apply()
                }
            }

        } else {

            val nextTask = pendingTasks.first()

            MomentumNotificationManager.showNotification(
                appContext,
                "Well done! 🎯",
                "One more task completed! Your next priority is \"${nextTask.title}\". Keep that momentum going.",
                3001
            )
        }
    }

    // ---------------------------------------------------------
    // VALIDATION
    // ---------------------------------------------------------

    private fun validatePriority(priority: String): String {
        return when (priority) {
            "High", "Medium", "Low" -> priority
            else -> "Medium"
        }
    }

    private fun validateDueTime(dueTime: String?): String? {

        val cleanTime = dueTime
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: return null

        return cleanTime.takeIf {
            Regex("^([01]\\d|2[0-3]):[0-5]\\d$").matches(it)
        }
    }

    // ---------------------------------------------------------
    // ADD RECURRING TASK
    // ---------------------------------------------------------

    fun addRecurringTask(
        title: String,
        priority: String = "Medium",
        repeatType: String = "Daily",
        dueTime: String? = null
    ) {

        val cleanTitle = title.trim()
        if (cleanTitle.isBlank()) return

        if (repeatType != "Daily") return

        val validPriority = validatePriority(priority)
        val validDueTime = validateDueTime(dueTime)

        if (!dueTime.isNullOrBlank() && validDueTime == null) return

        viewModelScope.launch {

            recurringTaskDao.insertRecurringTask(
                RecurringTaskEntity(
                    title = cleanTitle,
                    priority = validPriority,
                    repeatType = repeatType,
                    dueTime = validDueTime
                )
            )

            val generator = RecurringTaskGenerator(
                taskDao = taskDao,
                recurringTaskDao = recurringTaskDao
            )

            generator.generateDailyOccurrences()
        }
    }

    // ---------------------------------------------------------
    // PAUSE RECURRING TASK
    // ---------------------------------------------------------

    fun pauseRecurringTask(id: Long) {
        viewModelScope.launch {
            recurringTaskDao.deactivateRecurringTask(id)
        }
    }

    // ---------------------------------------------------------
    // RESUME RECURRING TASK
    // ---------------------------------------------------------

    fun resumeRecurringTask(id: Long) {
        viewModelScope.launch {
            recurringTaskDao.activateRecurringTask(id)
        }
    }

    // ---------------------------------------------------------
    // EDIT RECURRING TASK
    // ---------------------------------------------------------

    fun updateRecurringTask(
        id: Long,
        title: String,
        priority: String,
        dueTime: String?
    ) {

        val cleanTitle = title.trim()
        if (cleanTitle.isBlank()) return

        val validPriority = validatePriority(priority)
        val validDueTime = validateDueTime(dueTime)

        if (!dueTime.isNullOrBlank() && validDueTime == null) return

        viewModelScope.launch {

            val existingTask =
                recurringTaskDao.getRecurringTaskById(id)
                    ?: return@launch

            recurringTaskDao.updateRecurringTask(
                existingTask.copy(
                    title = cleanTitle,
                    priority = validPriority,
                    dueTime = validDueTime
                )
            )
        }
    }

    // ---------------------------------------------------------
    // DELETE RECURRING TASK
    // ---------------------------------------------------------

    fun deleteRecurringTask(id: Long) {
        viewModelScope.launch {
            recurringTaskDao.deleteRecurringTask(id)
        }
    }
}
