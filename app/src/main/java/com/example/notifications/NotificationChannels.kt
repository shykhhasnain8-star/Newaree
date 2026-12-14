package com.example.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import com.example.R
import com.example.data.model.ReminderCategory

object NotificationChannels {

    const val CHANNEL_NAMAZ_SOUND = "aree_namaz_sound"
    const val CHANNEL_ROUTINE_SOUND = "aree_routine_sound"
    const val CHANNEL_VIBRATE_ONLY = "aree_vibrate_only"
    const val CHANNEL_SILENT = "aree_silent"

    fun createAll(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val audioAttributes = AudioAttributes.Builder()
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .build()

        val namazChannel = NotificationChannel(
            CHANNEL_NAMAZ_SOUND,
            context.getString(R.string.channel_namaz_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.channel_namaz_desc)
            enableVibration(true)
            setSound(defaultSoundUri, audioAttributes)
        }

        val routineChannel = NotificationChannel(
            CHANNEL_ROUTINE_SOUND,
            context.getString(R.string.channel_routine_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.channel_routine_desc)
            enableVibration(true)
            setSound(defaultSoundUri, audioAttributes)
        }

        val vibrateOnlyChannel = NotificationChannel(
            CHANNEL_VIBRATE_ONLY,
            "Vibrate-Only Reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Reminders with vibration and no sound"
            enableVibration(true)
            setSound(null, null)
        }

        val silentChannel = NotificationChannel(
            CHANNEL_SILENT,
            context.getString(R.string.channel_silent_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.channel_silent_desc)
            enableVibration(false)
            setSound(null, null)
        }

        manager.createNotificationChannels(
            listOf(namazChannel, routineChannel, vibrateOnlyChannel, silentChannel)
        )
    }

    fun resolveChannelId(
        category: ReminderCategory,
        soundEnabled: Boolean,
        vibrationEnabled: Boolean
    ): String {
        return when {
            soundEnabled -> if (category == ReminderCategory.NAMAZ) {
                CHANNEL_NAMAZ_SOUND
            } else {
                CHANNEL_ROUTINE_SOUND
            }
            vibrationEnabled -> CHANNEL_VIBRATE_ONLY
            else -> CHANNEL_SILENT
        }
    }
}
