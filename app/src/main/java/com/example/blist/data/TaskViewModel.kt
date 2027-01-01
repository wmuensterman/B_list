package com.example.blist.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

class TaskViewModel(application: Application) : AndroidViewModel(application) {
    val dao = TaskDatabase.get(application).taskDao()
    val lists = dao.observeLists().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val inbox = dao.observeInbox().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    private val subtaskMutex = Mutex()

    suspend fun loadSubtasks(taskId: Long): List<Subtask> =
        subtaskMutex.withLock { dao.getSubtasks(taskId) }

    suspend fun getBackupData(): Triple<List<TaskList>, List<TaskItem>, List<Subtask>> =
        subtaskMutex.withLock { dao.getBackupData() }

    suspend fun replaceBackup(lists: List<TaskList>, tasks: List<TaskItem>, subtasks: List<Subtask>) {
        subtaskMutex.withLock { dao.replaceBackup(lists, tasks, subtasks) }
    }

    fun saveSubtask(subtask: Subtask) {
        viewModelScope.launch { subtaskMutex.withLock { dao.saveSubtask(subtask) } }
    }

    fun deleteSubtask(id: String) {
        viewModelScope.launch { subtaskMutex.withLock { dao.deleteSubtask(id) } }
    }

    fun reorderSubtasks(ids: List<String>) {
        viewModelScope.launch { subtaskMutex.withLock { dao.reorderSubtasks(ids) } }
    }

    fun tasks(listId: Long?, smartView: String) = when (smartView) {
        "starred" -> dao.observeStarredTasks()
        "up_next" -> dao.observeUpNextTasks()
        "scheduled" -> dao.observeScheduledTasks()
        "completed" -> dao.observeCompletedTasks()
        "all" -> dao.observeAllTasks()
        else -> listId?.let(dao::observeTasksForList) ?: dao.observeAllTasks()
    }

    fun countFlow(listId: Long?, smartView: String) = when (smartView) {
        "starred" -> dao.observeStarredCount()
        "up_next" -> dao.observeUpNextCount()
        "scheduled" -> dao.observeScheduledCount()
        "completed" -> dao.observeCompletedCount()
        "all" -> dao.observeAllActiveCount()
        else -> listId?.let(dao::observeActiveCount) ?: dao.observeAllActiveCount()
    }

    fun todayStart(): Long = LocalDate.now()
        .atStartOfDay(ZoneOffset.UTC)
        .toInstant()
        .toEpochMilli()

    fun tomorrowLocalStart(): Long = LocalDate.now()
        .plusDays(1)
        .atStartOfDay(ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli()

    fun tomorrowDateOnlyStart(): Long = LocalDate.now()
        .plusDays(1)
        .atStartOfDay(ZoneOffset.UTC)
        .toInstant()
        .toEpochMilli()
}
