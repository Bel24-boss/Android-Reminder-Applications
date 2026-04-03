package com.example.notificationsapp

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("REMINDER_TITLE") ?: "Reminder"
        val reminderId = intent.getIntExtra("REMINDER_ID", 0)

        NotificationHelper.showReminderNotification(context, title, reminderId)
    }
}
