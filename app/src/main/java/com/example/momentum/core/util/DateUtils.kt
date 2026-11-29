package com.example.momentum.core.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Centralised date/time helpers that always use the DEVICE LOCAL timezone.
 * This eliminates the UTC vs. local mismatch that caused overdue-task bugs.
 */
object DateUtils {

    private const val DATE_PATTERN = "yyyy-MM-dd"
    private const val DISPLAY_DATE_PATTERN = "dd MMM yyyy"
    private const val DISPLAY_DATE_TIME_PATTERN = "dd MMM yyyy, HH:mm"

    fun dateFormatter(): SimpleDateFormat =
        SimpleDateFormat(DATE_PATTERN, Locale.US)

    fun today(): String = dateFormatter().format(Date())

    fun todayStartMillis(): Long = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    fun dayStartMillis(timestamp: Long): Long = Calendar.getInstance().apply {
        timeInMillis = timestamp
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    fun timestampToDateString(timestamp: Long): String =
        dateFormatter().format(Date(timestamp))

    fun formatDisplay(timestamp: Long): String =
        SimpleDateFormat(DISPLAY_DATE_PATTERN, Locale.getDefault()).format(Date(timestamp))

    fun formatDisplayDateTime(timestamp: Long): String =
        SimpleDateFormat(DISPLAY_DATE_TIME_PATTERN, Locale.getDefault()).format(Date(timestamp))

    fun dateStringToStartOfDayMillis(dateString: String): Long? {
        return try {
            val date = dateFormatter().parse(dateString) ?: return null
            val cal = Calendar.getInstance().apply { time = date }
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            cal.timeInMillis
        } catch (e: Exception) {
            null
        }
    }

    /** Returns Monday of the current week through Sunday, in local timezone. */
    fun currentWeekDays(): List<Pair<String, String>> {
        val fmt = dateFormatter()
        val dayFmt = SimpleDateFormat("EEE", Locale.US)
        val cal = Calendar.getInstance().apply {
            firstDayOfWeek = Calendar.MONDAY
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return (0..6).map {
            val pair = fmt.format(cal.time) to dayFmt.format(cal.time)
            cal.add(Calendar.DAY_OF_MONTH, 1)
            pair
        }
    }

    fun previousDayMillis(dayStartMs: Long): Long = Calendar.getInstance().apply {
        timeInMillis = dayStartMs
        add(Calendar.DAY_OF_MONTH, -1)
    }.timeInMillis

    fun nextDayMillis(dayStartMs: Long): Long = Calendar.getInstance().apply {
        timeInMillis = dayStartMs
        add(Calendar.DAY_OF_MONTH, 1)
    }.timeInMillis
}
