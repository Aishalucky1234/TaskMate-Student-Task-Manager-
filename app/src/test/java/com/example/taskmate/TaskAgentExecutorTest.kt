package com.example.taskmate

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class TaskAgentExecutorTest {

    private lateinit var taskDao: FakeTaskDao
    private lateinit var executor: TaskAgentExecutor

    @Before
    fun setup() {
        taskDao = FakeTaskDao()
        executor = TaskAgentExecutor(taskDao)
    }

    @Test
    fun createTaskActuallyCreatesTask() = runBlocking {
        val result = executor.execute(
            "create_task",
            JSONObject()
                .put("title", "Study")
                .put("description", "Testing")
                .put("deadline", "25/12/2026")
        )

        assertTrue(result.getBoolean("success"))
        assertEquals(1, taskDao.tasks.size)
        assertEquals("Study", taskDao.tasks[0].title)
    }

    @Test
    fun createTaskRejectsMissingTitle() = runBlocking {
        val result = executor.execute(
            "create_task",
            JSONObject()
                .put("description", "Testing")
                .put("deadline", "25/12/2026")
        )

        assertFalse(result.getBoolean("success"))
        assertTrue(taskDao.tasks.isEmpty())
    }

    @Test
    fun createTaskRejectsInvalidDeadline() = runBlocking {
        val result = executor.execute(
            "create_task",
            JSONObject()
                .put("title", "Study")
                .put("deadline", "31/02/2026")
        )

        assertFalse(result.getBoolean("success"))
        assertTrue(taskDao.tasks.isEmpty())
    }

    @Test
    fun updateTaskChangesTaskDetails() = runBlocking {
        taskDao.insertTask(
            Task(
                title = "Study",
                description = "Old description",
                deadline = "25/12/2026"
            )
        )

        val result = executor.execute(
            "update_task",
            JSONObject()
                .put("task_title", "Study")
                .put("new_title", "Study Kotlin")
                .put("description", "New description")
        )

        assertTrue(result.getBoolean("success"))
        assertEquals("Study Kotlin", taskDao.tasks[0].title)
        assertEquals("New description", taskDao.tasks[0].description)
    }

    @Test
    fun updateTaskRejectsMissingTask() = runBlocking {
        val result = executor.execute(
            "update_task",
            JSONObject()
                .put("task_title", "Missing")
                .put("new_title", "New title")
        )

        assertFalse(result.getBoolean("success"))
    }

    @Test
    fun updateTaskRejectsDuplicateTitles() = runBlocking {
        taskDao.insertTask(
            Task(
                title = "Study",
                description = "",
                deadline = "25/12/2026"
            )
        )

        taskDao.insertTask(
            Task(
                title = "Study",
                description = "",
                deadline = "26/12/2026"
            )
        )

        val result = executor.execute(
            "update_task",
            JSONObject()
                .put("task_title", "Study")
                .put("new_title", "Study Kotlin")
        )

        assertFalse(result.getBoolean("success"))
    }

    @Test
    fun updateTaskStatusActuallyUpdatesTask() = runBlocking {
        taskDao.insertTask(
            Task(
                title = "Study",
                description = "",
                deadline = "25/12/2026"
            )
        )

        val result = executor.execute(
            "update_task_status",
            JSONObject()
                .put("task_title", "Study")
                .put("completed", true)
        )

        assertTrue(result.getBoolean("success"))
        assertTrue(taskDao.tasks[0].isCompleted)
    }

    @Test
    fun executeRejectsUnknownOperation() = runBlocking {
        val result = executor.execute(
            "delete_everything",
            JSONObject()
        )

        assertFalse(result.getBoolean("success"))
        assertTrue(taskDao.tasks.isEmpty())
    }

    private class FakeTaskDao : TaskDao {

        val tasks = mutableListOf<Task>()

        private val taskFlow =
            MutableStateFlow<List<Task>>(emptyList())

        private val focusSessions =
            MutableStateFlow<List<FocusSession>>(emptyList())

        override suspend fun insertFocusSession(session: FocusSession) {
            focusSessions.value =
                focusSessions.value + session
        }

        override fun getAllFocusSessions(): Flow<List<FocusSession>> =
            focusSessions

        override suspend fun deleteFocusSession(sessionId: Int) {
            focusSessions.value =
                focusSessions.value.filter { it.id != sessionId }
        }

        override suspend fun insertTask(task: Task): Long {
            val newId = (tasks.maxOfOrNull { it.id } ?: 0) + 1
            tasks.add(task.copy(id = newId))
            taskFlow.value = tasks.toList()
            return newId.toLong()
        }

        override fun getAllTasks(): Flow<List<Task>> =
            taskFlow

        override suspend fun getTaskById(taskId: Int): Task? =
            tasks.find { it.id == taskId }

        override suspend fun updateTask(task: Task) {
            val index = tasks.indexOfFirst { it.id == task.id }

            if (index >= 0) {
                tasks[index] = task
                taskFlow.value = tasks.toList()
            }
        }

        override suspend fun deleteTask(task: Task) {
            tasks.removeAll { it.id == task.id }
            taskFlow.value = tasks.toList()
        }

        override suspend fun updateTaskStatus(
            taskId: Int,
            completed: Boolean
        ) {
            val index = tasks.indexOfFirst { it.id == taskId }

            if (index >= 0) {
                tasks[index] =
                    tasks[index].copy(isCompleted = completed)

                taskFlow.value = tasks.toList()
            }
        }

        override fun getTasksByStatus(
            completed: Boolean
        ): Flow<List<Task>> =
            MutableStateFlow(
                tasks.filter { it.isCompleted == completed }
            )

        override suspend fun getTasksByTitle(title: String): List<Task> =
            tasks.filter {
                it.title.equals(title, ignoreCase = true)
            }
    }
}