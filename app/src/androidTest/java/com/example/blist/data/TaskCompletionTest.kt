package com.example.blist.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TaskCompletionTest {
    private lateinit var database: TaskDatabase
    private lateinit var dao: TaskDao
    private var taskId = 0L

    @Before
    fun setUp() = runBlocking {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext<Context>(), TaskDatabase::class.java,
        ).build()
        dao = database.taskDao()
        val listId = dao.insertList(TaskList(name = "Tasks"))
        taskId = dao.insertTask(TaskItem(listId = listId, title = "Task", isUpNext = true))
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun completionAndUpNextAreIndependent() = runBlocking {
        dao.setCompleted(taskId, true)
        assertTrue(dao.getTask(taskId)!!.isUpNext)
        assertTrue(dao.getTask(taskId)!!.isCompleted)
        assertEquals(listOf(taskId), dao.observeUpNextTasks().first().map { it.id })

        dao.setUpNext(taskId, false)
        assertTrue(dao.getTask(taskId)!!.isCompleted)
        dao.setUpNext(taskId, true)
        assertTrue(dao.getTask(taskId)!!.isCompleted)
        dao.setCompleted(taskId, false)
        assertTrue(dao.getTask(taskId)!!.isUpNext)
        assertFalse(dao.getTask(taskId)!!.isCompleted)
    }
}
