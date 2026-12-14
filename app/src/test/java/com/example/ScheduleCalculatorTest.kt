package com.example

import com.example.data.local.ReminderEntity
import com.example.data.model.ReminderCategory
import com.example.data.model.RepeatType
import com.example.data.model.Weekday
import com.example.notifications.ScheduleCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class ScheduleCalculatorTest {

    @Test
    fun `daily schedule returns today when time is in future and tomorrow when passed`() {
        val now = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 14, 10, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val futureToday = ReminderEntity(
            id = 1L,
            category = ReminderCategory.WAKE_UP.name,
            title = "Morning",
            message = "Wake up",
            hour = 11,
            minute = 30,
            repeatType = RepeatType.DAILY.name,
            daysOfWeekMask = Weekday.ALL_DAYS_MASK,
            isEnabled = true
        )
        val nextFuture = ScheduleCalculator.nextTriggerMillis(futureToday, now)
        assertNotNull(nextFuture)
        val futureCal = Calendar.getInstance().apply { timeInMillis = nextFuture!! }
        assertEquals(14, futureCal.get(Calendar.DAY_OF_MONTH))
        assertEquals(11, futureCal.get(Calendar.HOUR_OF_DAY))

        val passedToday = futureToday.copy(hour = 8, minute = 0)
        val nextTomorrow = ScheduleCalculator.nextTriggerMillis(passedToday, now)
        assertNotNull(nextTomorrow)
        val tomorrowCal = Calendar.getInstance().apply { timeInMillis = nextTomorrow!! }
        assertEquals(15, tomorrowCal.get(Calendar.DAY_OF_MONTH))
        assertEquals(8, tomorrowCal.get(Calendar.HOUR_OF_DAY))
    }

    @Test
    fun `selected days skips unselected weekdays and returns next matching day`() {
        // Dec 14, 2026 is Monday
        val mondayMorning = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 14, 9, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val wednesdayOnly = ReminderEntity(
            id = 2L,
            category = ReminderCategory.MADARSA.name,
            title = "Revision",
            message = "Revise",
            hour = 16,
            minute = 0,
            repeatType = RepeatType.SELECTED_DAYS.name,
            daysOfWeekMask = Weekday.WED.bitMask,
            isEnabled = true
        )

        val nextWed = ScheduleCalculator.nextTriggerMillis(wednesdayOnly, mondayMorning)
        assertNotNull(nextWed)
        val cal = Calendar.getInstance().apply { timeInMillis = nextWed!! }
        assertEquals(Calendar.WEDNESDAY, cal.get(Calendar.DAY_OF_WEEK))
        assertEquals(16, cal.get(Calendar.DAY_OF_MONTH))
    }

    @Test
    fun `disabled or past one-time reminder returns null`() {
        val now = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 14, 15, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val pastOnce = ReminderEntity(
            id = 3L,
            category = ReminderCategory.CUSTOM.name,
            title = "Past",
            message = "Past",
            hour = 12,
            minute = 0,
            repeatType = RepeatType.ONCE.name,
            daysOfWeekMask = 0,
            scheduledDateMillis = ScheduleCalculator.startOfDayMillis(now),
            isEnabled = true
        )
        assertNull(ScheduleCalculator.nextTriggerMillis(pastOnce, now))
        assertTrue(ScheduleCalculator.nextTriggerMillis(pastOnce.copy(hour = 18), now) != null)
    }
}
