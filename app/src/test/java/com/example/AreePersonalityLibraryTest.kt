package com.example

import com.example.data.model.ReminderCategory
import com.example.data.model.Weekday
import com.example.data.personality.AreePersonalityLibrary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AreePersonalityLibraryTest {

    @Test
    fun `all user selected message lists are preserved without inventing Namaz presets`() {
        assertEquals(7, AreePersonalityLibrary.sleepMessages.size)
        assertEquals(8, AreePersonalityLibrary.gymMessages.size)
        assertEquals(7, AreePersonalityLibrary.dailyRoutineMessages.size)
        assertEquals(7, AreePersonalityLibrary.madarsaMessages.size)
        assertEquals(7, AreePersonalityLibrary.wakeUpMessages.size)
        assertEquals(4, AreePersonalityLibrary.customSuggestionTemplates.size)

        // Namaz pre-selected lists must remain empty until user provides original list
        assertTrue(AreePersonalityLibrary.messagesForCategory(ReminderCategory.NAMAZ).isEmpty())

        // Every message has non-blank original and rewritten text
        val allLists = listOf(
            AreePersonalityLibrary.sleepMessages,
            AreePersonalityLibrary.gymMessages,
            AreePersonalityLibrary.dailyRoutineMessages,
            AreePersonalityLibrary.madarsaMessages,
            AreePersonalityLibrary.wakeUpMessages
        ).flatten()
        assertTrue(allLists.all { it.originalText.isNotBlank() && it.areeText.isNotBlank() })
    }

    @Test
    fun `weekday bitmask formatting handles daily weekdays and custom subsets`() {
        assertEquals("Every day", Weekday.formatMask(Weekday.ALL_DAYS_MASK))
        assertEquals("Mon – Fri", Weekday.formatMask(Weekday.WEEKDAYS_MASK))
        assertEquals(
            "Mon, Wed, Fri",
            Weekday.formatMask(Weekday.MON.bitMask or Weekday.WED.bitMask or Weekday.FRI.bitMask)
        )
        assertEquals("No days", Weekday.formatMask(0))
    }
}
