package com.example.momentum.data.local

import com.example.momentum.data.local.dao.RecurringTaskDao
import com.example.momentum.data.local.dao.TaskDao
import com.example.momentum.data.local.entity.TaskEntity

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class RecurringTaskGenerator(
    private val taskDao: TaskDao,
    private val recurringTaskDao: RecurringTaskDao
) {

    suspend fun generateDailyOccurrences(
        date: Calendar = Calendar.getInstance()
    ) {
        // Create a stable date for today's recurring tasks.
        val day = date.clone() as Calendar

        val dateFormatter = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        )

        val scheduledDate = dateFormatter.format(day.time)

        // Get all active recurring task rules.
        val recurringTasks =
            recurringTaskDao.getActiveRecurringTasksOnce()

        for (recurringTask in recurringTasks) {

            // Currently, only Daily recurrence is supported.
            if (recurringTask.repeatType != "Daily") {
                continue
            }

            // Do not create the same occurrence twice.
            val alreadyExists = taskDao.occurrenceExists(
                recurringTaskId = recurringTask.id,
                scheduledDate = scheduledDate
            )

            if (alreadyExists) {
                continue
            }

            // Convert an optional HH:mm due time into a timestamp.
            val dueDate = recurringTask.dueTime?.let { time ->
                val parts = time.split(":")

                if (parts.size == 2) {
                    val hour = parts[0].toIntOrNull()
                    val minute = parts[1].toIntOrNull()

                    if (
                        hour != null &&
                        minute != null &&
                        hour in 0..23 &&
                        minute in 0..59
                    ) {
                        (day.clone() as Calendar).apply {
                            set(Calendar.HOUR_OF_DAY, hour)
                            set(Calendar.MINUTE, minute)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }.timeInMillis
                    } else {
                        null
                    }
                } else {
                    null
                }
            }

            // Insert today's individual task occurrence.
            taskDao.insertTask(
                TaskEntity(
                    title = recurringTask.title,
                    priority = recurringTask.priority,
                    dueDate = dueDate,
                    recurringTaskId = recurringTask.id,
                    scheduledDate = scheduledDate
                )
            )
        }
    }
}
