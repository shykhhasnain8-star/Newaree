package com.example

import android.app.Application
import com.example.data.local.AreeDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.ReminderRepository
import com.example.notifications.NotificationChannels
import com.example.notifications.ReminderAlarmScheduler

class AreeApplication : Application() {

    val database: AreeDatabase by lazy { AreeDatabase.getInstance(this) }
    val preferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(this)
    }
    val alarmScheduler: ReminderAlarmScheduler by lazy { ReminderAlarmScheduler(this) }
    val reminderRepository: ReminderRepository by lazy {
        ReminderRepository(
            reminderDao = database.reminderDao(),
            namazPresetDao = database.namazPresetDao(),
            alarmScheduler = alarmScheduler
        )
    }

    override fun onCreate() {
        super.onCreate()
        NotificationChannels.createAll(this)
    }
}
