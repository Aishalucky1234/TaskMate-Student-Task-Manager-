package com.example.taskmate

import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify

class TestDaoMockitoTest {

    @Test
    fun insertTaskCallsDao() {
        runBlocking {
            val taskDao = mock(TaskDao::class.java)

            val task = Task(
                title = "Complete project",
                description = "Finish testing",
                deadline = "25/12/2026",
                isCompleted = false
            )

            taskDao.insertTask(task)

            verify(taskDao).insertTask(task)
        }
    }

    @Test
    fun updateTaskCallsDao() {
        runBlocking {
            val taskDao = mock(TaskDao::class.java)

            val task = Task(
                title = "Study testing",
                description = "Practice Mockito",
                deadline = "25/12/2026",
                isCompleted = false
            )

            taskDao.updateTask(task)

            verify(taskDao).updateTask(task)
        }
    }
}