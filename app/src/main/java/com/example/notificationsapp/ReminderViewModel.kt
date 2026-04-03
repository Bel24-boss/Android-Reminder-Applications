package com.example.notificationsapp

import android.app.AlarmManager
import android.app.Application
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.util.Calendar

class ReminderViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ReminderRepository
    val allReminders: Flow<List<Reminder>>

    init {
        val reminderDao = AppDatabase.getDatabase(application).reminderDao()
        repository = ReminderRepository(reminderDao)
        allReminders = repository.allReminders
    }

    fun addReminder(title: String, calendar: Calendar) {
        viewModelScope.launch {
            val reminder = Reminder(title = title, dateTime = calendar.timeInMillis)
            val id = repository.insert(reminder)
            scheduleAlarm(id.toInt(), title, calendar.timeInMillis)
        }
    }

    private fun scheduleAlarm(id: Int, title: String, timeInMillis: Long) {
        val context = getApplication<Application>().applicationContext
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("REMINDER_TITLE", title)
            putExtra("REMINDER_ID", id)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {
                // In a real app, you'd request permission here. 
                // Using setAndAllowWhileIdle as a fallback for demonstration.
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent)
                return
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent)
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent)
        }
    }
}
