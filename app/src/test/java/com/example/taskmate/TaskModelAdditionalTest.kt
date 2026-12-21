package com.example.taskmate

import org.junit.Assert.*
import org.junit.Test

class TaskModelAdditionalTest {

    @Test
    fun newTaskIsPendingByDefault() {

        val task = Task(
            title = "Study Android",
            description = "Prepare project",
            deadline = "25/12/2026"
        )

        assertFalse(task.isCompleted)
    }

    @Test
    fun newFocusSessionIsCompletedByDefault() {

        val session = FocusSession(
            startTime = 1000L,
            endTime = 2500L,
            durationMinutes = 25
        )

        assertTrue(session.isCompleted)
    }
}