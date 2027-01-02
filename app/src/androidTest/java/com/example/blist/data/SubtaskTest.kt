package com.example.blist.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SubtaskTest {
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
    fun subtasksPreserveOrderAndCompletionAcrossBackupAndFollowParentDeletion() = runBlocking {
        val listId = dao.insertList(TaskList(name = "Tasks", isInbox = true))
        val taskId = dao.insertTask(TaskItem(listId = listId, title = "Parent"))
        dao.saveSubtask(Subtask("first", taskId, "First"))
        dao.saveSubtask(Subtask("second", taskId, "Second", isCompleted = true, sortOrder = 1))
        dao.reorderSubtasks(listOf("second", "first"))

        val (lists, tasks, subtasks) = dao.getBackupData()
        dao.replaceBackup(lists, tasks, subtasks)
        val restored = dao.getSubtasks(taskId)
        assertEquals(listOf("second", "first"), restored.map { it.id })
        assertTrue(restored.first().isCompleted)

        dao.setDeletedAt(taskId, 123L)
        assertTrue(dao.getBackupData().third.isEmpty())
        dao.hardDeleteTask(taskId)
        assertTrue(dao.getSubtasks(taskId).isEmpty())
    }

    @Test
    fun restoringBackupWithoutSubtasksClearsExistingSubtasks() = runBlocking {
        val listId = dao.insertList(TaskList(name = "Tasks", isInbox = true))
        val taskId = dao.insertTask(TaskItem(listId = listId, title = "Parent"))
        dao.saveSubtask(Subtask("first", taskId, "First"))
        val (lists, tasks) = dao.getBackupData()

        dao.replaceBackup(lists, tasks, emptyList())
        assertTrue(dao.getSubtasks(taskId).isEmpty())
    }

    @Test
    fun subtaskCountsTrackCompletionDeletionAndParentCascade() = runBlocking {
        val listId = dao.insertList(TaskList(name = "Tasks"))
        val taskId = dao.insertTask(TaskItem(listId = listId, title = "Parent"))
        assertTrue(dao.observeSubtaskCounts().first().isEmpty())
        dao.saveSubtask(Subtask("first", taskId, "First"))
        dao.saveSubtask(Subtask("second", taskId, "Second", isCompleted = true))
        assertEquals(SubtaskCount(taskId, 1, 2), dao.observeSubtaskCounts().first().single())
        dao.deleteSubtask("second")
        assertEquals(SubtaskCount(taskId, 0, 1), dao.observeSubtaskCounts().first().single())
        dao.hardDeleteTask(taskId)
        assertTrue(dao.observeSubtaskCounts().first().isEmpty())
    }

    @Test
    fun migrationFromVersionFourPreservesTasks() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val name = "subtask-migration-test.db"
        context.deleteDatabase(name)
        val file = context.getDatabasePath(name)
        file.parentFile?.mkdirs()
        SQLiteDatabase.openOrCreateDatabase(file, null).use { db ->
            db.execSQL("CREATE TABLE task_lists (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL, iconName TEXT, sortOrder INTEGER NOT NULL, isInbox INTEGER NOT NULL)")
            db.execSQL("CREATE TABLE task_items (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, listId INTEGER NOT NULL, title TEXT NOT NULL, notes TEXT, isCompleted INTEGER NOT NULL, isStarred INTEGER NOT NULL, dueDate INTEGER, sortOrder INTEGER NOT NULL, createdAt INTEGER NOT NULL, deletedAt INTEGER, hasDueTime INTEGER NOT NULL, isUpNext INTEGER NOT NULL DEFAULT 0, FOREIGN KEY(listId) REFERENCES task_lists(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
            db.execSQL("CREATE INDEX index_task_items_listId ON task_items(listId)")
            db.execSQL("CREATE INDEX index_task_items_deletedAt ON task_items(deletedAt)")
            db.execSQL("CREATE INDEX index_task_items_dueDate ON task_items(dueDate)")
            db.execSQL("INSERT INTO task_lists (id, name, sortOrder, isInbox) VALUES (1, 'Inbox', 0, 1)")
            db.execSQL("INSERT INTO task_items (id, listId, title, isCompleted, isStarred, sortOrder, createdAt, hasDueTime) VALUES (1, 1, 'Existing', 0, 0, 0, 1, 0)")
            db.version = 4
        }
        val migrated = Room.databaseBuilder(context, TaskDatabase::class.java, name)
            .addMigrations(TaskDatabase.MIGRATION_4_5)
            .build()
        try {
            val migratedDao = migrated.taskDao()
            assertEquals("Existing", migratedDao.getTask(1)!!.title)
            migratedDao.saveSubtask(Subtask("new", 1, "New"))
            assertEquals("New", migratedDao.getSubtasks(1).single().title)
        } finally {
            migrated.close()
            context.deleteDatabase(name)
        }
    }
}
