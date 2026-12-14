package com.example.notifications

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.AreeDatabase
import com.example.data.local.ReminderEntity
import com.example.data.model.NamazPrayer
import com.example.data.model.ReminderCategory
import com.example.data.model.RepeatType
import com.example.data.personality.AreePersonalityLibrary
import com.example.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ReminderAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val reminderId = intent?.getLongExtra(ReminderAlarmScheduler.EXTRA_REMINDER_ID, -1L) ?: -1L
        if (reminderId <= 0L) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                handleReminderTrigger(context.applicationContext, reminderId)
            } finally {
                pendingResult.finish()
            }
        }
    }

    private suspend fun handleReminderTrigger(context: Context, reminderId: Long) {
        val db = AreeDatabase.getInstance(context)
        val reminderDao = db.reminderDao()
        val namazPresetDao = db.namazPresetDao()
        val prefs = UserPreferencesRepository(context)
        val scheduler = ReminderAlarmScheduler(context)

        val reminder = reminderDao.getReminderByIdSync(reminderId) ?: return
        if (!reminder.isEnabled) return

        val now = System.currentTimeMillis()
        // Prevent duplicate notifications within a 45-second window
        if (reminder.lastTriggeredMillis > 0L && (now - reminder.lastTriggeredMillis) < 45_000L) {
            return
        }

        val settings = prefs.settingsFlow.first()
        if (settings.globalNotificationsEnabled) {
            val resolvedMessage = resolveMessage(reminder, namazPresetDao, now)
            val category = ReminderCategory.fromName(reminder.category)
            val sound = settings.globalSoundEnabled && reminder.soundEnabled
            val vibration = settings.globalVibrationEnabled && reminder.vibrationEnabled

            showReminderNotification(
                context = context,
                notificationId = ReminderAlarmScheduler.notificationIdFor(reminder.id),
                title = buildNotificationTitle(reminder, category),
                body = resolvedMessage,
                category = category,
                soundEnabled = sound,
                vibrationEnabled = vibration
            )
        }

        reminderDao.updateLastTriggered(reminder.id, now)

        val repeatType = RepeatType.fromName(reminder.repeatType)
        if (repeatType == RepeatType.ONCE) {
            reminderDao.setReminderEnabled(reminder.id, false, now)
        } else {
            scheduler.schedule(reminder.copy(lastTriggeredMillis = now))
        }
    }

    private suspend fun resolveMessage(
        reminder: ReminderEntity,
        namazPresetDao: com.example.data.local.NamazPresetDao,
        nowMillis: Long
    ): String {
        val category = ReminderCategory.fromName(reminder.category)
        if (!reminder.useMessageRotation) {
            return reminder.message.ifBlank { fallbackMessage(reminder, category) }
        }

        if (category == ReminderCategory.NAMAZ) {
            val prayer = NamazPrayer.fromName(reminder.namazPrayer)
            if (prayer != null) {
                val selectedPresets = namazPresetDao.getSelectedPresetsForPrayerSync(prayer.name)
                if (selectedPresets.isNotEmpty()) {
                    val index = ((nowMillis / 60_000L) % selectedPresets.size).toInt()
                    return selectedPresets[index].areeText
                }
            }
            return reminder.message.ifBlank { fallbackMessage(reminder, category) }
        }

        val templates = AreePersonalityLibrary.messagesForCategory(category)
        if (templates.isEmpty() || category == ReminderCategory.CUSTOM) {
            return reminder.message.ifBlank { fallbackMessage(reminder, category) }
        }
        val index = (((nowMillis / 60_000L) + reminder.id) % templates.size).toInt()
        return templates[index].areeText
    }

    private fun fallbackMessage(reminder: ReminderEntity, category: ReminderCategory): String {
        if (category == ReminderCategory.NAMAZ) {
            val prayer = NamazPrayer.fromName(reminder.namazPrayer)
            if (prayer != null) {
                return AreePersonalityLibrary.defaultNeutralPrayerReminder(prayer)
            }
        }
        return reminder.title
    }

    private fun buildNotificationTitle(
        reminder: ReminderEntity,
        category: ReminderCategory
    ): String {
        return when (category) {
            ReminderCategory.NAMAZ -> {
                val prayer = NamazPrayer.fromName(reminder.namazPrayer)
                if (prayer != null) "Aree • ${prayer.displayName} Namaz" else "Aree • ${reminder.title}"
            }
            else -> "Aree • ${reminder.title}"
        }
    }

    companion object {
        fun showReminderNotification(
            context: Context,
            notificationId: Int,
            title: String,
            body: String,
            category: ReminderCategory,
            soundEnabled: Boolean,
            vibrationEnabled: Boolean
        ) {
            NotificationChannels.createAll(context)
            val channelId = NotificationChannels.resolveChannelId(
                category = category,
                soundEnabled = soundEnabled,
                vibrationEnabled = vibrationEnabled
            )

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val contentPendingIntent = PendingIntent.getActivity(
                context,
                notificationId,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val builder = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_stat_aree)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setAutoCancel(true)
                .setContentIntent(contentPendingIntent)

            if (!soundEnabled) {
                builder.setSilent(!vibrationEnabled)
            }

            val manager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.notify(notificationId, builder.build())
        }
    }
}
