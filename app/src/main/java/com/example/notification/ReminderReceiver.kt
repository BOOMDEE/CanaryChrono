package com.example.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getStringExtra("task_id") ?: return
        val title = intent.getStringExtra("task_title") ?: "Task Reminder"
        val notes = intent.getStringExtra("task_notes") ?: ""
        val index = intent.getIntExtra("reminder_index", 0)

        NotificationHelper.showNotification(context, taskId, title, notes, index)
    }
}
