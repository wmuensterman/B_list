package com.example.blist

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.blist.data.TaskDatabase
import com.example.blist.data.TaskItem
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SuggestionsNavigationTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    @Test
    fun backFromTaskDetailsReturnsToSuggestions() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val preferences = context.getSharedPreferences("navigation", Context.MODE_PRIVATE)
        val previousPage = preferences.getString("lastPage", null)
        preferences.edit().putString("lastPage", "detail/-1?smartView=up_next").commit()
        val dao = TaskDatabase.get(context).taskDao()
        val taskId = runBlocking {
            val inbox = requireNotNull(dao.getInbox())
            dao.insertTask(TaskItem(listId = inbox.id, title = "Suggestion navigation test"))
        }

        try {
            ActivityScenario.launch(MainActivity::class.java).use {
                compose.waitUntil(10_000) {
                    compose.onAllNodes(hasText("Suggestions"))
                        .fetchSemanticsNodes().isNotEmpty()
                }
                compose.onNodeWithText("Suggestions").performClick()
                compose.waitUntil(10_000) {
                    compose.onAllNodes(hasText("Suggestion navigation test"))
                        .fetchSemanticsNodes().isNotEmpty()
                }
                compose.onNodeWithText("Suggestion navigation test").performClick()
                compose.onNodeWithText("Title").assertIsDisplayed()

                Espresso.pressBack()
                compose.onNodeWithText("Title").assertDoesNotExist()
                compose.onNodeWithText("Suggestion navigation test").assertIsDisplayed()
            }
        } finally {
            runBlocking { dao.hardDeleteTask(taskId) }
            preferences.edit().apply {
                if (previousPage == null) remove("lastPage") else putString("lastPage", previousPage)
            }.commit()
        }
    }
}
