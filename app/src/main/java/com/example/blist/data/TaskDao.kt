package com.example.blist.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM task_lists ORDER BY isInbox DESC, sortOrder ASC, id ASC")
    fun observeLists(): Flow<List<TaskList>>

    @Query("SELECT * FROM task_lists ORDER BY isInbox DESC, sortOrder ASC, id ASC")
    suspend fun getLists(): List<TaskList>

    @Query("SELECT * FROM task_lists WHERE isInbox = 1 LIMIT 1")
    fun observeInbox(): Flow<TaskList?>

    @Query("SELECT * FROM task_lists WHERE isInbox = 1 LIMIT 1")
    suspend fun getInbox(): TaskList?

    @Query("SELECT * FROM task_lists WHERE id = :id LIMIT 1")
    fun observeList(id: Long): Flow<TaskList?>

    @Query("SELECT COUNT(*) FROM task_items WHERE listId = :listId AND deletedAt IS NULL AND isCompleted = 0")
    fun observeActiveCount(listId: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM task_items WHERE deletedAt IS NULL AND isCompleted = 0")
    fun observeAllActiveCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM task_items WHERE deletedAt IS NULL AND isCompleted = 0 AND isStarred = 1")
    fun observeStarredCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM task_items WHERE deletedAt IS NULL AND isCompleted = 0 AND isUpNext = 1")
    fun observeUpNextCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM task_items WHERE deletedAt IS NULL AND isCompleted = 1")
    fun observeCompletedCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM task_items WHERE deletedAt IS NULL AND isCompleted = 0 AND dueDate IS NOT NULL")
    fun observeScheduledCount(): Flow<Int>

    @Query("SELECT * FROM task_items WHERE listId = :listId AND deletedAt IS NULL ORDER BY isCompleted ASC, sortOrder ASC, createdAt DESC")
    fun observeTasksForList(listId: Long): Flow<List<TaskItem>>

    @Query("SELECT * FROM task_items WHERE deletedAt IS NULL AND isCompleted = 0 AND isStarred = 1 ORDER BY sortOrder ASC, createdAt DESC")
    fun observeStarredTasks(): Flow<List<TaskItem>>

    @Query("SELECT * FROM task_items WHERE deletedAt IS NULL AND isUpNext = 1 ORDER BY sortOrder ASC, createdAt DESC")
    fun observeUpNextTasks(): Flow<List<TaskItem>>

    @Query("SELECT * FROM task_items WHERE deletedAt IS NULL AND isCompleted = 1 ORDER BY sortOrder ASC, createdAt DESC")
    fun observeCompletedTasks(): Flow<List<TaskItem>>

    @Query("SELECT * FROM task_items WHERE deletedAt IS NULL AND isCompleted = 0 AND dueDate IS NOT NULL ORDER BY dueDate ASC, sortOrder ASC")
    fun observeScheduledTasks(): Flow<List<TaskItem>>

    @Query("SELECT * FROM task_items WHERE deletedAt IS NULL ORDER BY isCompleted ASC, sortOrder ASC, createdAt DESC")
    fun observeAllTasks(): Flow<List<TaskItem>>

    @Query("SELECT * FROM task_items WHERE deletedAt IS NULL ORDER BY listId ASC, sortOrder ASC")
    suspend fun getAllActiveTasks(): List<TaskItem>

    @Query("SELECT * FROM task_items")
    suspend fun getAllTasksIncludingCompleted(): List<TaskItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertList(list: TaskList): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLists(lists: List<TaskList>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<TaskItem>)

    @Query("SELECT * FROM subtasks WHERE taskId = :taskId ORDER BY sortOrder, id")
    suspend fun getSubtasks(taskId: Long): List<Subtask>

    @Query("SELECT taskId, SUM(isCompleted) AS completed, COUNT(*) AS total FROM subtasks GROUP BY taskId")
    fun observeSubtaskCounts(): Flow<List<SubtaskCount>>

    @Query("SELECT subtasks.* FROM subtasks INNER JOIN task_items ON subtasks.taskId = task_items.id WHERE task_items.deletedAt IS NULL ORDER BY subtasks.taskId, subtasks.sortOrder, subtasks.id")
    suspend fun getSubtasksForBackup(): List<Subtask>

    @Transaction
    suspend fun getBackupData(): Triple<List<TaskList>, List<TaskItem>, List<Subtask>> =
        Triple(getLists(), getAllActiveTasks(), getSubtasksForBackup())

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSubtask(subtask: Subtask)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubtasks(subtasks: List<Subtask>)

    @Query("DELETE FROM subtasks WHERE id = :id")
    suspend fun deleteSubtask(id: String)

    @Query("UPDATE subtasks SET sortOrder = :sortOrder WHERE id = :id")
    suspend fun updateSubtaskOrder(id: String, sortOrder: Int)

    @Transaction
    suspend fun reorderSubtasks(ids: List<String>) {
        ids.forEachIndexed { index, id -> updateSubtaskOrder(id, index) }
    }

    @Query("UPDATE task_items SET sortOrder = sortOrder + 1 WHERE listId = :listId AND deletedAt IS NULL AND sortOrder >= 0")
    suspend fun shiftActiveTasks(listId: Long)

    @Transaction
    suspend fun insertAtTop(task: TaskItem): Long {
        shiftActiveTasks(task.listId)
        return insertTask(task.copy(sortOrder = 0))
    }

    @Query("UPDATE task_items SET isCompleted = :completed WHERE id = :id")
    suspend fun setCompleted(id: Long, completed: Boolean)

    @Query("UPDATE task_items SET isUpNext = :upNext WHERE id = :id")
    suspend fun setUpNext(id: Long, upNext: Boolean)

    @Query("UPDATE task_items SET isStarred = :starred WHERE id = :id")
    suspend fun updateStarred(id: Long, starred: Boolean)

    @Query("UPDATE task_items SET deletedAt = :deletedAt WHERE id = :id")
    suspend fun setDeletedAt(id: Long, deletedAt: Long?): Int

    @Query("UPDATE task_items SET deletedAt = :deletedAt WHERE id IN (:ids)")
    suspend fun setDeletedAt(ids: List<Long>, deletedAt: Long?): Int

    @Query("UPDATE task_items SET dueDate = :dueDate, hasDueTime = :hasDueTime WHERE id IN (:ids)")
    suspend fun setDueDate(ids: List<Long>, dueDate: Long?, hasDueTime: Boolean)

    @Query("UPDATE task_items SET title = :title WHERE id = :id")
    suspend fun setTitle(id: Long, title: String)

    @Query("UPDATE task_items SET notes = :notes WHERE id = :id")
    suspend fun setNotes(id: Long, notes: String?)

    @Query("SELECT * FROM task_items WHERE hasDueTime = 1 AND dueDate IS NOT NULL AND isCompleted = 0 AND deletedAt IS NULL")
    suspend fun getTasksWithDueTimes(): List<TaskItem>

    @Query("SELECT * FROM task_items WHERE id = :id LIMIT 1")
    suspend fun getTask(id: Long): TaskItem?

    @Query("UPDATE task_items SET sortOrder = sortOrder + 1 WHERE listId = :listId AND isCompleted = :isCompleted AND deletedAt IS NULL AND id != :taskId AND sortOrder >= 0")
    suspend fun shiftTasksForPromotion(listId: Long, isCompleted: Boolean, taskId: Long)

    @Query("UPDATE task_items SET isStarred = :starred, sortOrder = :sortOrder WHERE id = :id")
    suspend fun updateStarredAndOrder(id: Long, starred: Boolean, sortOrder: Int)

    @Transaction
    suspend fun setStarred(id: Long, starred: Boolean) {
        val task = getTask(id) ?: return
        if (starred && !task.isStarred) {
            shiftTasksForPromotion(task.listId, task.isCompleted, task.id)
            updateStarredAndOrder(task.id, true, 0)
        } else {
            updateStarred(task.id, starred)
        }
    }

    @Transaction
    suspend fun setStarred(ids: List<Long>, starred: Boolean) {
        ids.forEach { setStarred(it, starred) }
    }

    @Query("UPDATE task_items SET listId = :listId, sortOrder = :sortOrder WHERE id = :id")
    suspend fun moveTask(id: Long, listId: Long, sortOrder: Int)

    @Transaction
    suspend fun moveTasks(ids: List<Long>, listId: Long) {
        ids.forEachIndexed { index, id -> moveTask(id, listId, index) }
    }

    @Transaction
    suspend fun createListAndMoveTasks(list: TaskList, ids: List<Long>): Long {
        val listId = insertList(list)
        moveTasks(ids, listId)
        return listId
    }

    @Query("UPDATE task_items SET sortOrder = :sortOrder WHERE id = :id")
    suspend fun updateTaskOrder(id: Long, sortOrder: Int)

    @Query("UPDATE task_lists SET sortOrder = :sortOrder WHERE id = :id")
    suspend fun updateListOrder(id: Long, sortOrder: Int)

    @Query("UPDATE task_lists SET name = :name, iconName = :iconName WHERE id = :id AND isInbox = 0")
    suspend fun updateListDetails(id: Long, name: String, iconName: String?)

    @Transaction
    suspend fun reorderTasks(ids: List<Long>) {
        ids.forEachIndexed { index, id -> updateTaskOrder(id, index) }
    }

    @Transaction
    suspend fun reorderLists(ids: List<Long>) {
        ids.forEachIndexed { index, id -> updateListOrder(id, index) }
    }

    @Query("DELETE FROM task_lists WHERE id = :id AND isInbox = 0")
    suspend fun deleteList(id: Long)

    @Query("DELETE FROM task_items WHERE id = :id")
    suspend fun hardDeleteTask(id: Long): Int

    @Query("DELETE FROM task_items WHERE id IN (:ids)")
    suspend fun hardDeleteTasks(ids: List<Long>): Int

    @Transaction
    suspend fun replaceBackup(lists: List<TaskList>, tasks: List<TaskItem>, subtasks: List<Subtask>) {
        clearTasks()
        clearLists()
        insertLists(lists)
        insertTasks(tasks)
        insertSubtasks(subtasks)
    }

    @Query("DELETE FROM task_items")
    suspend fun clearTasks()

    @Query("DELETE FROM task_lists")
    suspend fun clearLists()
}
