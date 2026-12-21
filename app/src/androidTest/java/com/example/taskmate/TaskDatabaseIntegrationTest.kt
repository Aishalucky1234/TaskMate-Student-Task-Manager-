package com.example.taskmate

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TaskDatabaseIntegrationTest {

    private lateinit var database: TaskDatabase
    private lateinit var dao: TaskDao

    @Before
    fun setup() {

        val context =
            ApplicationProvider.getApplicationContext<Context>()

        database = Room.inMemoryDatabaseBuilder(
            context,
            TaskDatabase::class.java
        ).allowMainThreadQueries().build()

        dao = database.taskDao()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun insertAndRetrieveTask() = runBlocking {

        val task = Task(
            title = "Study Kotlin",
            description = "Prepare exam",
            deadline = "25/12/2026"
        )

        dao.insertTask(task)

        val result = dao.getAllTasks().first()

        assertEquals(1, result.size)
        assertEquals("Study Kotlin", result[0].title)
    }

    @Test
    fun updateTaskSuccessfully() = runBlocking {

        val task = Task(
            title = "Old Task",
            description = "Old Description",
            deadline = "25/12/2026"
        )

        dao.insertTask(task)

        val savedTask = dao.getAllTasks().first().first()

        dao.updateTask(
            savedTask.copy(
                title = "Updated Task"
            )
        )

        val result = dao.getTaskById(savedTask.id)

        assertEquals("Updated Task", result?.title)
    }

    @Test
    fun deleteTaskSuccessfully() = runBlocking {

        val task = Task(
            title = "Delete Task",
            description = "Testing",
            deadline = "25/12/2026"
        )

        dao.insertTask(task)

        val savedTask = dao.getAllTasks().first().first()

        dao.deleteTask(savedTask)

        val result = dao.getAllTasks().first()

        assertTrue(result.isEmpty())
    }

    @Test
    fun updateTaskCompletionStatus() = runBlocking {

        val task = Task(
            title = "Assignment",
            description = "Complete assignment",
            deadline = "25/12/2026"
        )

        dao.insertTask(task)

        val savedTask = dao.getAllTasks().first().first()

        dao.updateTaskStatus(savedTask.id, true)

        val result = dao.getTaskById(savedTask.id)

        assertNotNull(result)
        assertTrue(result!!.isCompleted)
    }

    @Test
    fun filterCompletedTasks() = runBlocking {

        dao.insertTask(
            Task(
                title = "Completed Task",
                description = "Done",
                deadline = "25/12/2026",
                isCompleted = true
            )
        )

        dao.insertTask(
            Task(
                title = "Pending Task",
                description = "Not done",
                deadline = "26/12/2026",
                isCompleted = false
            )
        )

        val result = dao.getTasksByStatus(true).first()

        assertEquals(1, result.size)
        assertEquals("Completed Task", result[0].title)
    }

    @Test
    fun focusSessionDatabaseWorks() = runBlocking {

        val session = FocusSession(
            startTime = 1000L,
            endTime = 2500L,
            durationMinutes = 25
        )

        dao.insertFocusSession(session)

        val result = dao.getAllFocusSessions().first()

        assertEquals(1, result.size)
        assertEquals(25, result[0].durationMinutes)

        dao.deleteFocusSession(result[0].id)

        val afterDelete = dao.getAllFocusSessions().first()

        assertTrue(afterDelete.isEmpty())
    }
}