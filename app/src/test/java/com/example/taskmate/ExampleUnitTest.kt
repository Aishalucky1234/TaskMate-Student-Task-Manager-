package com.example.taskmate

import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun focusSessionStoresCorrectInformation() {
        val session = FocusSession(
            id = 1,
            startTime = 1000L,
            endTime = 2500L,
            durationMinutes = 25,
            isCompleted = true
        )

        assertEquals(1, session.id)
        assertEquals(1000L, session.startTime)
        assertEquals(2500L, session.endTime)
        assertEquals(25, session.durationMinutes)
        assertEquals(true, session.isCompleted)
    }

    @Test
    fun taskStoresCorrectInformation() {
        val task = Task(
            title = "Complete project",
            description = "Finish testing",
            deadline = "25/12/2026",
            isCompleted = false
        )

        assertEquals("Complete project", task.title)
        assertEquals("Finish testing", task.description)
        assertEquals("25/12/2026", task.deadline)
        assertEquals(false, task.isCompleted)
    }
}