package com.example.blist.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MoveTasksTest {
    private lateinit var database: TaskDatabase
    private lateinit var dao: TaskDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext<Context>(), TaskDatabase::class.java,
        ).build()
        dao = database.taskDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun creatingListMovesOnlySelectedTasksAndPreservesTheirStatus() = runBlocking {
        val source = dao.insertList(TaskList(name = "Source"))
        val first = dao.insertTask(TaskItem(listId = source, title = "First", isCompleted = true))
        val second = dao.insertTask(TaskItem(listId = source, title = "Second", isUpNext = true))
        val remaining = dao.insertTask(TaskItem(listId = source, title = "Remaining"))

        val destination = dao.createListAndMoveTasks(
            TaskList(name = "Destination", iconName = "book_2"),
            listOf(second, first),
        )

        assertEquals("Destination", dao.getLists().first { it.id == destination }.name)
        assertEquals("book_2", dao.getLists().first { it.id == destination }.iconName)
        assertEquals(destination, dao.getTask(first)!!.listId)
        assertEquals(destination, dao.getTask(second)!!.listId)
        assertEquals(source, dao.getTask(remaining)!!.listId)
        assertEquals(0, dao.getTask(second)!!.sortOrder)
        assertEquals(1, dao.getTask(first)!!.sortOrder)
        assertTrue(dao.getTask(first)!!.isCompleted)
        assertTrue(dao.getTask(second)!!.isUpNext)
    }
}
