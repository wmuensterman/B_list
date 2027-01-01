package com.example.blist.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.RoomDatabase.Callback
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset

@Database(entities = [TaskList::class, TaskItem::class, Subtask::class], version = 5, exportSchema = false)
abstract class TaskDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao

    companion object {
        @Volatile
        private var instance: TaskDatabase? = null

        fun get(context: Context): TaskDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                TaskDatabase::class.java,
                "blist.db",
            ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5).addCallback(object : Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    db.execSQL(
                        "INSERT INTO task_lists (name, iconName, sortOrder, isInbox) VALUES ('Inbox', 'inbox', 0, 1)",
                    )
                }
            }).build().also { instance = it }
        }

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE task_items ADD COLUMN reminderMinuteOfDay INTEGER")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_task_items_reminderMinuteOfDay ON task_items (reminderMinuteOfDay)")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val reminders = mutableListOf<Pair<Long, Long>>()
                db.query(
                    "SELECT id, dueDate, reminderMinuteOfDay FROM task_items " +
                        "WHERE dueDate IS NOT NULL AND reminderMinuteOfDay BETWEEN 0 AND 1439",
                ).use { cursor ->
                    while (cursor.moveToNext()) {
                        val id = cursor.getLong(0)
                        val dueDate = cursor.getLong(1)
                        val minuteOfDay = cursor.getInt(2)
                        val date = Instant.ofEpochMilli(dueDate).atZone(ZoneOffset.UTC).toLocalDate()
                        val dueAt = date.atTime(minuteOfDay / 60, minuteOfDay % 60)
                            .atZone(ZoneId.systemDefault())
                            .toInstant()
                            .toEpochMilli()
                        reminders += id to dueAt
                    }
                }
                reminders.forEach { (id, dueAt) ->
                    db.execSQL("UPDATE task_items SET dueDate = ? WHERE id = ?", arrayOf(dueAt, id))
                }

                db.execSQL(
                    """
                    CREATE TABLE task_items_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        listId INTEGER NOT NULL,
                        title TEXT NOT NULL,
                        notes TEXT,
                        isCompleted INTEGER NOT NULL,
                        isStarred INTEGER NOT NULL,
                        dueDate INTEGER,
                        sortOrder INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL,
                        deletedAt INTEGER,
                        hasDueTime INTEGER NOT NULL,
                        FOREIGN KEY(listId) REFERENCES task_lists(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    INSERT INTO task_items_new
                    (id, listId, title, notes, isCompleted, isStarred, dueDate, sortOrder, createdAt, deletedAt, hasDueTime)
                    SELECT id, listId, title, notes, isCompleted, isStarred, dueDate, sortOrder, createdAt, deletedAt,
                        CASE WHEN dueDate IS NOT NULL AND reminderMinuteOfDay BETWEEN 0 AND 1439 THEN 1 ELSE 0 END
                    FROM task_items
                    """.trimIndent(),
                )
                db.execSQL("DROP TABLE task_items")
                db.execSQL("ALTER TABLE task_items_new RENAME TO task_items")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_task_items_listId ON task_items (listId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_task_items_deletedAt ON task_items (deletedAt)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_task_items_dueDate ON task_items (dueDate)")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE task_items ADD COLUMN isUpNext INTEGER NOT NULL DEFAULT 0")
            }
        }

        internal val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS subtasks (
                        id TEXT NOT NULL PRIMARY KEY,
                        taskId INTEGER NOT NULL,
                        title TEXT NOT NULL,
                        isCompleted INTEGER NOT NULL,
                        sortOrder INTEGER NOT NULL,
                        FOREIGN KEY(taskId) REFERENCES task_items(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )""".trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_subtasks_taskId ON subtasks (taskId)")
            }
        }
    }
}
