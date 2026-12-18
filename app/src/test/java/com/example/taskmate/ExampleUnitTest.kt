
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
}
