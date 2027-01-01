package com.example.blist.reminders

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.blist.MainActivity
import com.example.blist.R
import com.example.blist.data.TaskDao
import com.example.blist.data.TaskItem

object ReminderScheduler {
    const val ACTION_FIRE_REMINDER = "com.example.blist.action.FIRE_REMINDER"
    const val ACTION_MARK_COMPLETE = "com.example.blist.action.MARK_COMPLETE"
    const val EXTRA_TASK_ID = "taskId"
    const val CHANNEL_ID = "task_reminders"

    fun canScheduleExactAlarms(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            context.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()

    fun schedule(context: Context, task: TaskItem): Boolean {
        val dueDate = task.dueDate
        if (task.isCompleted || task.deletedAt != null || dueDate == null || !task.hasDueTime) {
            cancel(context, task.id)
            return true
        }

        if (dueDate <= System.currentTimeMillis()) {
            cancelAlarm(context, task.id)
            return true
        }
        if (!canScheduleExactAlarms(context)) return false

        val alarmManager = context.getSystemService(AlarmManager::class.java)
        try {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                dueDate,
                reminderPendingIntent(context, task.id, ACTION_FIRE_REMINDER),
            )
        } catch (_: SecurityException) {
            return false
        }
        return true
    }

    fun cancel(context: Context, taskId: Long) {
        cancelAlarm(context, taskId)
        NotificationManagerCompat.from(context).cancel(taskId.toInt())
    }

    private fun cancelAlarm(context: Context, taskId: Long) {
        val pendingIntent = reminderPendingIntent(context, taskId, ACTION_FIRE_REMINDER)
        context.getSystemService(AlarmManager::class.java).cancel(pendingIntent)
        pendingIntent.cancel()
    }

    suspend fun rescheduleTask(context: Context, dao: TaskDao, taskId: Long): Boolean {
        val task = dao.getTask(taskId)
        return if (task == null) {
            cancel(context, taskId)
            true
        } else {
            schedule(context, task)
        }
    }

    suspend fun rescheduleAll(context: Context, dao: TaskDao): Int {
        var failures = 0
        dao.getTasksWithDueTimes().forEach {
            if (!schedule(context, it)) failures++
        }
        return failures
    }

    fun showNotification(context: Context, task: TaskItem) {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return
        createNotificationChannel(context)

        val taskId = task.id
        val contentIntent = PendingIntent.getActivity(
            context,
            taskId.toInt(),
            Intent(context, MainActivity::class.java)
                .setData(Uri.parse("blist://task/$taskId"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val completeIntent = PendingIntent.getBroadcast(
            context,
            taskId.toInt(),
            Intent(context, TaskReminderReceiver::class.java)
                .setAction(ACTION_MARK_COMPLETE)
                .setData(Uri.parse("blist://complete/$taskId"))
                .putExtra(EXTRA_TASK_ID, taskId),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_name)
            .setContentTitle(task.title)
            .setContentIntent(contentIntent)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(false)
            .addAction(0, "Mark complete", completeIntent)
            .build()

        NotificationManagerCompat.from(context).notify(taskId.toInt(), notification)
    }

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Task due notifications",
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = "Notifications for tasks when their due time arrives"
            }
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun reminderPendingIntent(context: Context, taskId: Long, action: String) =
        PendingIntent.getBroadcast(
            context,
            taskId.toInt(),
            Intent(context, TaskReminderReceiver::class.java)
                .setAction(action)
                .setData(Uri.parse("blist://$action/$taskId"))
                .putExtra(EXTRA_TASK_ID, taskId),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
}
