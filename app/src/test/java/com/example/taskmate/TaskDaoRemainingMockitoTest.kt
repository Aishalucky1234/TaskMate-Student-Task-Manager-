package com.example.taskmate

import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify

class TaskDaoRemainingMockitoTest {

    private val dao = mock(TaskDao::class.java)

    @Test
    fun deleteTaskCallsDao() = runBlocking {
        val task = Task(
            id = 1,
            title = "Assignment",
            description = "Testing",
            deadline = "25/12/2026"
        )

        dao.deleteTask(task)

        verify(dao).deleteTask(task)
    }

    @Test
    fun getTaskByIdCallsDao() = runBlocking {
        dao.getTaskById(1)

        verify(dao).getTaskById(1)
    }

    @Test
    fun getAllTasksCallsDao() {
        dao.getAllTasks()

        verify(dao).getAllTasks()
    }

    @Test
    fun filterCompletedTasksCallsDao() {
        dao.getTasksByStatus(true)

        verify(dao).getTasksByStatus(true)
    }

    @Test
    fun filterPendingTasksCallsDao() {
        dao.getTasksByStatus(false)

        verify(dao).getTasksByStatus(false)
    }

    @Test
    fun searchTaskByTitleCallsDao() = runBlocking {
        dao.getTasksByTitle("Study Android")

        verify(dao).getTasksByTitle("Study Android")
    }

    @Test
    fun getAllFocusSessionsCallsDao() {
        dao.getAllFocusSessions()

        verify(dao).getAllFocusSessions()
    }
}