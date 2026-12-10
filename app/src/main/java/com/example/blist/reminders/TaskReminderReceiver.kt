package com.example.blist.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.example.blist.data.TaskDatabase

class TaskReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED",
            -> rescheduleReminders(context)

            ReminderScheduler.ACTION_FIRE_REMINDER -> showReminder(context, intent)
            ReminderScheduler.ACTION_MARK_COMPLETE -> markComplete(context, intent)
        }
    }

    private fun rescheduleReminders(context: Context) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                ReminderScheduler.rescheduleAll(context, TaskDatabase.get(context).taskDao())
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun showReminder(context: Context, intent: Intent) {
        val taskId = intent.getLongExtra(ReminderScheduler.EXTRA_TASK_ID, -1L)
        if (taskId <= 0L) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = TaskDatabase.get(context).taskDao()
                val task = dao.getTask(taskId)
                if (task == null) {
                    ReminderScheduler.cancel(context, taskId)
                    return@launch
                }
                if (task.isCompleted || task.deletedAt != null || task.dueDate == null || task.reminderMinuteOfDay == null) {
                    ReminderScheduler.cancel(context, taskId)
                    return@launch
                }

                val triggerAt = ReminderScheduler.triggerAtMillis(task.dueDate, task.reminderMinuteOfDay)
                if (triggerAt == null) {
                    ReminderScheduler.cancel(context, taskId)
                } else if (triggerAt > System.currentTimeMillis()) {
                    ReminderScheduler.schedule(context, task)
                } else {
                    ReminderScheduler.showNotification(context, task)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun markComplete(context: Context, intent: Intent) {
        val taskId = intent.getLongExtra(ReminderScheduler.EXTRA_TASK_ID, -1L)
        if (taskId <= 0L) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                TaskDatabase.get(context).taskDao().setCompleted(taskId, true)
                ReminderScheduler.cancel(context, taskId)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
