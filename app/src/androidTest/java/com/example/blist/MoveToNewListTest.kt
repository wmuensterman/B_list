package com.example.blist

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.blist.data.TaskDao
import com.example.blist.data.TaskDatabase
import com.example.blist.data.TaskItem
import com.example.blist.data.TaskList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MoveToNewListTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    @Test
    fun taskDetailsCanCreateAListAndMoveAfterCancelling() = withTasks { dao, source, ids ->
        compose.onNodeWithText("First move test").performClick()
        compose.onNodeWithText("Move").performClick()
        compose.onNodeWithText("New List").performClick()
        compose.onNodeWithText("Cancel").performClick()
        compose.onNodeWithText("Move to list").assertIsDisplayed()
        assertEquals(source, runBlocking { dao.getTask(ids[0])!!.listId })

        createDestination()
        compose.waitUntil(10_000) {
            runBlocking { dao.getTask(ids[0])!!.listId != source }
        }
        assertEquals(source, runBlocking { dao.getTask(ids[1])!!.listId })
        compose.onNodeWithText("Title").assertIsDisplayed()
    }

    @Test
    fun selectedTasksCanBeMovedToANewList() = withTasks { dao, source, ids ->
        compose.onNodeWithText("First move test").performTouchInput { longClick() }
        compose.onNodeWithText("Second move test").performClick()
        compose.onNodeWithContentDescription("Selected task actions").performClick()
        compose.onNodeWithText("Move").performClick()
        createDestination()

        compose.waitUntil(10_000) {
            runBlocking { ids.all { dao.getTask(it)!!.listId != source } }
        }
        val movedTasks = runBlocking { ids.map { dao.getTask(it)!! } }
        assertEquals(movedTasks[0].listId, movedTasks[1].listId)
    }

    private fun createDestination() {
        compose.onNodeWithText("New List").performClick()
        compose.onNodeWithText("List name").performTextInput("Move destination")
        compose.onNodeWithText("Create").performClick()
    }

    private fun withTasks(test: (TaskDao, Long, List<Long>) -> Unit) {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val preferences = context.getSharedPreferences("navigation", Context.MODE_PRIVATE)
        val previousPage = preferences.getString("lastPage", null)
        val dao = TaskDatabase.get(context).taskDao()
        val (source, ids) = runBlocking {
            val listId = dao.insertList(TaskList(name = "Move test source"))
            listId to listOf(
                dao.insertTask(TaskItem(listId = listId, title = "First move test")),
                dao.insertTask(TaskItem(listId = listId, title = "Second move test")),
            )
        }
        val existingListIds = runBlocking { dao.getLists().map { it.id }.toSet() }
        preferences.edit().putString("lastPage", "detail/$source?smartView=list").commit()
        try {
            ActivityScenario.launch(MainActivity::class.java).use {
                compose.waitUntil(10_000) {
                    compose.onAllNodes(hasText("First move test")).fetchSemanticsNodes().isNotEmpty()
                }
                test(dao, source, ids)
            }
        } finally {
            runBlocking {
                dao.hardDeleteTasks(ids)
                dao.getLists().filter { it.id !in existingListIds && it.name == "Move destination" }
                    .forEach { dao.deleteList(it.id) }
                dao.deleteList(source)
            }
            preferences.edit().apply {
                if (previousPage == null) remove("lastPage") else putString("lastPage", previousPage)
            }.commit()
        }
    }
}
