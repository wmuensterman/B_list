package com.example.blist.reminders

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.blist.data.TaskDatabase
import com.example.blist.data.TaskItem
import com.example.blist.data.TaskList
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReminderSchedulerTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val notifications = context.getSystemService(NotificationManager::class.java)
    private lateinit var database: TaskDatabase
    private lateinit var task: TaskItem

    @Before
    fun setUp() = runBlocking {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            InstrumentationRegistry.getInstrumentation().uiAutomation
                .grantRuntimePermission(context.packageName, Manifest.permission.POST_NOTIFICATIONS)
        }
        database = Room.inMemoryDatabaseBuilder(context, TaskDatabase::class.java).build()
        val dao = database.taskDao()
        val listId = dao.insertList(TaskList(name = "Reminders"))
        task = TaskItem(id = 1987654321, listId = listId, title = "Overdue task",
            dueDate = System.currentTimeMillis() - 60_000, hasDueTime = true)
        dao.insertTask(task)
        ReminderScheduler.cancel(context, task.id)
    }

    @After
    fun tearDown() {
        ReminderScheduler.cancel(context, task.id)
        database.close()
    }

    private fun activeNotification() =
        notifications.activeNotifications.firstOrNull { it.id == task.id.toInt() }?.notification

    @Test
    fun overdueReschedulingPreservesDismissibleNotification() = runBlocking {
        ReminderScheduler.showNotification(context, task)
        val notification = activeNotification()
        assertNotNull(notification)
        assertEquals(0, notification!!.flags and Notification.FLAG_AUTO_CANCEL)
        assertEquals(0, notification.flags and Notification.FLAG_ONGOING_EVENT)
        assertEquals(0, notification.flags and Notification.FLAG_NO_CLEAR)

        assertEquals(0, ReminderScheduler.rescheduleAll(context, database.taskDao()))
        assertNotNull(activeNotification())
        assertTrue(ReminderScheduler.rescheduleTask(context, database.taskDao(), task.id))
        assertNotNull(activeNotification())

        notifications.cancel(task.id.toInt())
        assertNull(activeNotification())
        ReminderScheduler.rescheduleAll(context, database.taskDao())
        assertNull(activeNotification())
    }

    @Test
    fun completionDeletionAndRemovingDueDateClearNotification() {
        val changes = listOf(
            task.copy(isCompleted = true),
            task.copy(deletedAt = System.currentTimeMillis()),
            task.copy(dueDate = null, hasDueTime = false),
            task.copy(hasDueTime = false),
        )
        changes.forEach { changedTask ->
            ReminderScheduler.showNotification(context, task)
            assertNotNull(activeNotification())
            assertTrue(ReminderScheduler.schedule(context, changedTask))
            assertNull(activeNotification())
        }
    }

    @Test
    fun missingTaskClearsNotification() = runBlocking {
        ReminderScheduler.showNotification(context, task)
        assertNotNull(activeNotification())
        database.taskDao().hardDeleteTask(task.id)
        assertTrue(ReminderScheduler.rescheduleTask(context, database.taskDao(), task.id))
        assertNull(activeNotification())
    }
}
