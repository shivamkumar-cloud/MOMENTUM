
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
import java.util.Date
import java.util.Locale

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    // Use one database instance.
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

    // All tasks from the database.
    val tasks: StateFlow<List<TaskEntity>> =
        taskDao.observeAllTasks().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Tasks arranged according to the prioritization engine.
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
    // RECURRING TASK STATE
    // ---------------------------------------------------------

    // Includes both active and paused recurring rules.
    val recurringTasks: StateFlow<List<RecurringTaskEntity>> =
        recurringTaskDao.observeAllRecurringTasks().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Number of active recurring rules.
    val activeRecurringTaskCount: StateFlow<Int> =
        recurringTasks.map { rules ->
            rules.count { it.isActive }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    // Number of paused recurring rules.
    val pausedRecurringTaskCount: StateFlow<Int> =
        recurringTasks.map { rules ->
            rules.count { !it.isActive }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    // ---------------------------------------------------------
    // DATE AND NOTIFICATION HELPERS
    // ---------------------------------------------------------

    private fun getTodayDate(): String {
        return SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).format(Date())
    }

    // Supports older tasks without a scheduledDate.
    private fun getTaskDate(task: TaskEntity): String {
        return task.scheduledDate ?: SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).format(Date(task.createdAt))
    }

    private fun areNotificationsEnabled(): Boolean {
        return preferences.getBoolean("notifications_enabled", true)
    }

    // ---------------------------------------------------------
    // REGULAR TASK OPERATIONS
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

            // Allow a new all-completed notification later today.
            preferences.edit()
                .putBoolean("completion_notified_$today", false)
                .apply()

            if (areNotificationsEnabled()) {

                // A task has been added, so planning reminders are no longer needed.
                ReminderScheduler.cancelPlanningRemindersForToday(appContext)

                // Remind the user about this task after two hours.
                ReminderScheduler.scheduleTaskFollowUp(
                    context = appContext,
                    taskId = taskId,
                    taskTitle = cleanTitle
                )
            }
        }
    }

    // Complete or reopen a task.
    fun toggleTask(task: TaskEntity) {
        viewModelScope.launch {

            val updatedTask = task.copy(
                isCompleted = !task.isCompleted
            )

            taskDao.updateTask(updatedTask)

            if (updatedTask.isCompleted) {

                // Cancel the follow-up when the task is completed.
                ReminderScheduler.cancelTaskFollowUp(
                    appContext,
                    task.id
                )

                sendCompletionNotification()

            } else {

                // If reopened, schedule a fresh follow-up.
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

    // Delete a task and cancel its scheduled follow-up.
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

            // No evening reminders are needed when all today's tasks are complete.
            ReminderScheduler.cancelEveningRemindersForToday(appContext)

            // Avoid sending the same completion notification repeatedly.
            if (!preferences.getBoolean(completionKey, false)) {

                val notificationSent =
                    MomentumNotificationManager.showNotification(
                        appContext,
                        "You did it! 🏆",
                        "Every task on today's list is complete. Take a moment to appreciate your effort. Consistency is how great progress is built.",
                        3000
                    )

                // Save the flag only if the notification was successfully submitted.
                if (notificationSent) {
                    preferences.edit()
                        .putBoolean(completionKey, true)
                        .apply()
                }
            }

        } else {

            // Suggest the highest-priority remaining task.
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
    // RECURRING TASK VALIDATION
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

        // Reject an invalid non-empty time rather than silently saving it as null.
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
