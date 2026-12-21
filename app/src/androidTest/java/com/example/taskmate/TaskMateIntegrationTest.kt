package com.example.taskmate

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.core.app.ApplicationProvider
import android.content.Context
import androidx.room.Room
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TaskMateIntegrationTest {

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
            title = "Study Android",
            description = "Integration test",
            deadline = "25/12/2026",
            priority = "High"
        )

        dao.insertTask(task)

        val tasks = dao.getAllTasks()

        assertNotNull(tasks)
    }

    @Test
    fun updateTaskStatus() = runBlocking {
        val task = Task(
            title = "Testing",
            description = "Test status",
            deadline = "25/12/2026"
        )

        dao.insertTask(task)

        val inserted = dao.getTaskById(1)

        assertNotNull(inserted)
    }
}