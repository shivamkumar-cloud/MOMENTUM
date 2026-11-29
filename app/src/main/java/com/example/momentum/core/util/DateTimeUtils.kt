package com.example.momentum.core.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateTimeUtils {

    fun formatMinutesToDuration(minutes: Int): String {
        val hrs = minutes / 60
        val mins = minutes % 60
        return when {
            hrs > 0 && mins > 0 -> "${hrs}h ${mins}m"
            hrs > 0 -> "${hrs}h"
            else -> "${mins}m"
        }
    }

    fun formatSecondsToDigital(seconds: Int): String {
        val mins = seconds / 60
        val secs = seconds % 60
        return String.format(Locale.getDefault(), "%02d:%02d", mins, secs)
    }

    fun parseTimeStringToTodayMillis(timeStr: String?): Long? {
        if (timeStr.isNullOrBlank()) return null
        return try {
            val parts = timeStr.split(":")
            if (parts.size != 2) return null
            val hour = parts[0].toInt()
            val minute = parts[1].toInt()
            val cal = Calendar.getInstance()
            cal.set(Calendar.HOUR_OF_DAY, hour)
            cal.set(Calendar.MINUTE, minute)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            cal.timeInMillis
        } catch (e: Exception) {
            null
        }
    }

    private fun String?.isNull_or_blank() = this == null || this.trim().isEmpty()

    fun formatTime24To12(timeStr: String?): String {
        if (timeStr.isNull_or_blank()) return ""
        return try {
            val sdf24 = SimpleDateFormat("HH:mm", Locale.getDefault())
            val date = sdf24.parse(timeStr) ?: return timeStr!!
            val sdf12 = SimpleDateFormat("h:mm a", Locale.getDefault())
            sdf12.format(date)
        } catch (e: Exception) {
            timeStr ?: ""
        }
    }

    fun isOverdue(dueDate: Long?, isCompleted: Boolean): Boolean {
        if (isCompleted || dueDate == null) return false
        return dueDate < System.currentTimeMillis()
    }
}
