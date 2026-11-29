package com.example.momentum

import com.example.momentum.domain.productivity.momentum.MomentumScoreEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MomentumScoreEngineTest {

    @Test
    fun emptyProgress_returnsZeroScore() {
        val score = MomentumScoreEngine.calculateDailyScore(
            tasksCompleted = 0,
            totalTasks = 0,
            habitsCompleted = 0,
            focusMinutes = 0,
            currentStreak = 0
        )
        assertEquals(0, score)
    }

    @Test
    fun highProgress_returnsHighScore() {
        val score = MomentumScoreEngine.calculateDailyScore(
            tasksCompleted = 5,
            totalTasks = 5,
            habitsCompleted = 3,
            focusMinutes = 60,
            currentStreak = 7
        )
        assertTrue(score >= 80)
    }
}
