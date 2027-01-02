package com.example.blist

import android.content.Context
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.blist.data.TaskDatabase
import com.example.blist.data.Subtask
import com.example.blist.data.TaskItem
import com.example.blist.data.TaskList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SubtaskUiTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    @Test
    fun deletingASubtaskLeavesTheDetailsSheetUsable() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val preferences = context.getSharedPreferences("navigation", Context.MODE_PRIVATE)
        val previousPage = preferences.getString("lastPage", null)
        val dao = TaskDatabase.get(context).taskDao()
        val listId = runBlocking {
            val list = dao.insertList(TaskList(name = "Deletion test list"))
            val task = dao.insertTask(TaskItem(listId = list, title = "Deletion test parent"))
            dao.saveSubtask(Subtask("delete-me", task, "Delete me"))
            list
        }
        preferences.edit().putString("lastPage", "detail/$listId?smartView=list").commit()
        try {
            ActivityScenario.launch(MainActivity::class.java).use {
                compose.waitUntil(20_000) {
                    compose.onAllNodes(hasText("Deletion test parent")).fetchSemanticsNodes().isNotEmpty()
                }
                compose.onNodeWithText("Deletion test parent").performClick()
                compose.waitUntil(20_000) {
                    compose.onAllNodes(hasText("Delete me")).fetchSemanticsNodes().isNotEmpty()
                }
                compose.onNodeWithTag("subtask-delete-me").performTouchInput {
                    down(Offset(width * 0.9f, height / 2f))
                    moveTo(Offset(width * 0.05f, height / 2f), delayMillis = 300)
                    up()
                }
                compose.onNodeWithText("Delete me").assertDoesNotExist()
                compose.onNodeWithText("Add a subtask").performTextInput("Still working")
                compose.onNodeWithText("Still working").assertIsDisplayed()
            }
        } finally {
            runBlocking { dao.deleteList(listId) }
            preferences.edit().apply {
                if (previousPage == null) remove("lastPage") else putString("lastPage", previousPage)
            }.commit()
        }
    }

    @Test
    fun subtasksCanBeAddedCompletedReorderedAndSwipedAway() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val preferences = context.getSharedPreferences("navigation", Context.MODE_PRIVATE)
        val previousPage = preferences.getString("lastPage", null)
        val dao = TaskDatabase.get(context).taskDao()
        val (listId, taskId) = runBlocking {
            val list = dao.insertList(TaskList(name = "Subtask test list"))
            list to dao.insertTask(TaskItem(listId = list, title = "Subtask test parent"))
        }
        preferences.edit().putString("lastPage", "detail/$listId?smartView=list").commit()
        try {
            ActivityScenario.launch(MainActivity::class.java).use {
                compose.waitUntil(10_000) {
                    compose.onAllNodes(hasText("Subtask test parent")).fetchSemanticsNodes().isNotEmpty()
                }
                compose.onNodeWithText("Subtask test parent").performClick()
                compose.onNodeWithText("Title").performClick()
                compose.onNodeWithText("Title").assertIsFocused()
                Espresso.closeSoftKeyboard()
                compose.onNodeWithText("Title").assertIsNotFocused()
                compose.onNodeWithText("Notes").performClick()
                compose.onNodeWithText("Notes").assertIsFocused()
                Espresso.closeSoftKeyboard()
                compose.onNodeWithText("Notes").assertIsNotFocused()
                compose.waitUntil(10_000) {
                    compose.onAllNodes(hasText("Add a subtask")).fetchSemanticsNodes().isNotEmpty()
                }
                compose.onNodeWithText("Add a subtask").performTextInput("First step")
                compose.onNodeWithText("First step").performImeAction()
                compose.onNodeWithText("Add a subtask").assertIsFocused()
                compose.onNodeWithText("Add a subtask").performTextInput("Second step")
                compose.onNodeWithText("Second step").performImeAction()
                compose.onNodeWithText("Add a subtask").assertIsFocused()
                compose.onNodeWithText("Add a subtask").assertIsDisplayed()
                Espresso.closeSoftKeyboard()
                compose.onNodeWithText("Add a subtask").assertIsNotFocused()
                compose.onNodeWithContentDescription("Complete First step").performClick()
                compose.waitUntil(10_000) {
                    runBlocking { dao.getSubtasks(taskId).size == 2 && dao.getSubtasks(taskId)[0].isCompleted }
                }
                val original = runBlocking { dao.getSubtasks(taskId) }
                compose.onNodeWithText("First step").performClick()
                compose.onNodeWithText("First step").assertIsFocused()
                compose.onNodeWithTag("subtask-${original[1].id}").performTouchInput {
                    down(Offset(width * 0.6f, height / 2f))
                    advanceEventTime(800)
                    moveBy(Offset(0f, -height * 2f))
                    up()
                }
                compose.waitUntil(10_000) {
                    runBlocking { dao.getSubtasks(taskId).first().id == original[1].id }
                }
                compose.onNodeWithText("First step").assertIsNotFocused()
                compose.onNodeWithTag("subtask-${original[1].id}").performTouchInput {
                    down(Offset(width * 0.9f, height / 2f))
                    moveTo(Offset(width * 0.05f, height / 2f), delayMillis = 300)
                    up()
                }
                compose.waitUntil(10_000) { runBlocking { dao.getSubtasks(taskId).size == 1 } }
                val remaining = runBlocking { dao.getSubtasks(taskId).single() }
                assertEquals("First step", remaining.title)
                assertTrue(remaining.isCompleted)
                compose.onNodeWithText("First step").assertIsDisplayed()
                Espresso.closeSoftKeyboard()
                Espresso.pressBack()
                compose.onNodeWithText("1 of 1").assertIsDisplayed()
            }
        } finally {
            runBlocking { dao.deleteList(listId) }
            preferences.edit().apply {
                if (previousPage == null) remove("lastPage") else putString("lastPage", previousPage)
            }.commit()
        }
    }
}
