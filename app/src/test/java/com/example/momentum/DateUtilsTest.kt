package com.example.momentum

import com.example.momentum.core.util.DateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DateUtilsTest {

    @Test
    fun todayFormat_returnsNonEmptyString() {
        val todayStr = DateUtils.today()
        assertNotNull(todayStr)
        assertTrue(todayStr.matches(Regex("^\\d{4}-\\d{2}-\\d{2}$")))
    }

    @Test
    fun todayStartMillis_returnsStartOfDay() {
        val startMs = DateUtils.todayStartMillis()
        assertTrue(startMs > 0)
        assertTrue(startMs <= System.currentTimeMillis())
    }

    @Test
    fun currentWeekDays_returns7Days() {
        val weekDays = DateUtils.currentWeekDays()
        assertEquals(7, weekDays.size)
    }
}
