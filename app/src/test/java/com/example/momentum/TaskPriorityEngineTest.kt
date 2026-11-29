package com.example.momentum

import com.example.momentum.domain.model.Task
import com.example.momentum.domain.productivity.prioritization.TaskPriorityEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskPriorityEngineTest {

    @Test
    fun completedTask_hasZeroPriorityScore() {
        val task = Task(
            id = 1,
            title = "Completed Task",
            isCompleted = true,
            priority = "High"
        )
        val score = TaskPriorityEngine.calculatePriorityScore(task)
        assertEquals(0, score)
    }

    @Test
    fun highPriorityTask_hasHigherScoreThanLowPriority() {
        val highTask = Task(id = 1, title = "High Task", priority = "High")
        val lowTask = Task(id = 2, title = "Low Task", priority = "Low")

        val highScore = TaskPriorityEngine.calculatePriorityScore(highTask)
        val lowScore = TaskPriorityEngine.calculatePriorityScore(lowTask)

        assertTrue(highScore > lowScore)
    }

    @Test
    fun overdueTask_getsBonusScore() {
        val now = System.currentTimeMillis()
        val overdueTask = Task(
            id = 1,
            title = "Overdue Task",
            priority = "Medium",
            dueDate = now - 10000
        )
        val normalTask = Task(
            id = 2,
            title = "Normal Task",
            priority = "Medium",
            dueDate = now + 1000000
        )

        val overdueScore = TaskPriorityEngine.calculatePriorityScore(overdueTask, now)
        val normalScore = TaskPriorityEngine.calculatePriorityScore(normalTask, now)

        assertTrue(overdueScore > normalScore)
    }
}
