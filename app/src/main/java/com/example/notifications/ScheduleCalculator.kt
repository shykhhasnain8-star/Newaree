package com.example.notifications

import com.example.data.local.ReminderEntity
import com.example.data.model.RepeatType
import com.example.data.model.Weekday
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object ScheduleCalculator {

    fun nextTriggerMillis(
        reminder: ReminderEntity,
        nowMillis: Long = System.currentTimeMillis()
    ): Long? {
        if (!reminder.isEnabled) return null
        val repeatType = RepeatType.fromName(reminder.repeatType)
        return when (repeatType) {
            RepeatType.ONCE -> {
                val baseDate = reminder.scheduledDateMillis
                val cal = Calendar.getInstance().apply {
                    if (baseDate != null) {
                        timeInMillis = baseDate
                    } else {
                        timeInMillis = nowMillis
                    }
                    set(Calendar.HOUR_OF_DAY, reminder.hour)
                    set(Calendar.MINUTE, reminder.minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                if (baseDate == null && cal.timeInMillis <= nowMillis + 1_000L) {
                    cal.add(Calendar.DAY_OF_YEAR, 1)
                }
                if (cal.timeInMillis > nowMillis + 1_000L) cal.timeInMillis else null
            }

            RepeatType.DAILY -> {
                val cal = Calendar.getInstance().apply {
                    timeInMillis = nowMillis
                    set(Calendar.HOUR_OF_DAY, reminder.hour)
                    set(Calendar.MINUTE, reminder.minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                if (cal.timeInMillis <= nowMillis + 1_000L) {
                    cal.add(Calendar.DAY_OF_YEAR, 1)
                }
                cal.timeInMillis
            }

            RepeatType.SELECTED_DAYS -> {
                val mask = reminder.daysOfWeekMask
                if (mask == 0) return null
                for (offset in 0..7) {
                    val cal = Calendar.getInstance().apply {
                        timeInMillis = nowMillis
                        add(Calendar.DAY_OF_YEAR, offset)
                        set(Calendar.HOUR_OF_DAY, reminder.hour)
                        set(Calendar.MINUTE, reminder.minute)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    val weekday = Weekday.fromCalendarDay(cal.get(Calendar.DAY_OF_WEEK))
                    if (weekday != null && (mask and weekday.bitMask) != 0) {
                        if (cal.timeInMillis > nowMillis + 1_000L) {
                            return cal.timeInMillis
                        }
                    }
                }
                null
            }
        }
    }

    fun formatTime(hour: Int, minute: Int, use24Hour: Boolean): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
        }
        val pattern = if (use24Hour) "HH:mm" else "h:mm a"
        return SimpleDateFormat(pattern, Locale.getDefault()).format(cal.time)
    }

    fun formatDate(millis: Long): String {
        return SimpleDateFormat("EEE, d MMM yyyy", Locale.getDefault()).format(Date(millis))
    }

    fun formatTodayHeader(nowMillis: Long = System.currentTimeMillis()): String {
        return SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date(nowMillis))
    }

    fun formatCountdown(targetMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
        val diff = (targetMillis - nowMillis).coerceAtLeast(0L)
        val totalMinutes = diff / 60_000L
        val days = totalMinutes / (24 * 60)
        val hours = (totalMinutes % (24 * 60)) / 60
        val mins = totalMinutes % 60
        return when {
            days > 0 -> "in ${days}d ${hours}h"
            hours > 0 && mins > 0 -> "in ${hours}h ${mins}m"
            hours > 0 -> "in ${hours}h"
            mins > 0 -> "in ${mins}m"
            else -> "in less than a minute"
        }
    }

    fun startOfDayMillis(millis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }
}
