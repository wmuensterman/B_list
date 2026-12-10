package com.example.blist.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.ZoneOffset

class TaskViewModel(application: Application) : AndroidViewModel(application) {
    val dao = TaskDatabase.get(application).taskDao()
    val lists = dao.observeLists().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val inbox = dao.observeInbox().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun tasks(listId: Long?, smartView: String) = when (smartView) {
        "starred" -> dao.observeStarredTasks()
        "today" -> dao.observeTodayTasks(tomorrowStart())
        "all" -> dao.observeAllTasks()
        else -> listId?.let(dao::observeTasksForList) ?: dao.observeAllTasks()
    }

    fun countFlow(listId: Long?, smartView: String) = when (smartView) {
        "starred" -> dao.observeStarredCount()
        "today" -> dao.observeTodayCount(tomorrowStart())
        "all" -> dao.observeAllActiveCount()
        else -> listId?.let(dao::observeActiveCount) ?: dao.observeAllActiveCount()
    }

    fun todayStart(): Long = LocalDate.now()
        .atStartOfDay(ZoneOffset.UTC)
        .toInstant()
        .toEpochMilli()

    fun tomorrowStart(): Long = LocalDate.now()
        .plusDays(1)
        .atStartOfDay(ZoneOffset.UTC)
        .toInstant()
        .toEpochMilli()
}
