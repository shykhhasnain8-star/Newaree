package com.example

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AreeDatabase
import com.example.data.local.ReminderEntity
import com.example.data.model.AreeThemePreset
import com.example.data.model.ReminderCategory
import com.example.data.model.RepeatType
import com.example.data.model.Weekday
import com.example.data.personality.AreePersonalityLibrary
import com.example.data.repository.ReminderRepository
import com.example.data.repository.SaveReminderResult
import com.example.notifications.BootCompletedReceiver
import com.example.notifications.ReminderAlarmScheduler
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private lateinit var context: Context
    private lateinit var db: AreeDatabase
    private lateinit var scheduler: ReminderAlarmScheduler
    private lateinit var repository: ReminderRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, AreeDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        scheduler = ReminderAlarmScheduler(context)
        repository = ReminderRepository(
            reminderDao = db.reminderDao(),
            namazPresetDao = db.namazPresetDao(),
            alarmScheduler = scheduler
        )
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun `app name is Aree and personality lists preserve exact counts`() {
        assertEquals("Aree", context.getString(R.string.app_name))
        assertEquals(7, AreePersonalityLibrary.sleepMessages.size)
        assertEquals(8, AreePersonalityLibrary.gymMessages.size)
        assertEquals(7, AreePersonalityLibrary.dailyRoutineMessages.size)
        assertEquals(7, AreePersonalityLibrary.madarsaMessages.size)
        assertEquals(7, AreePersonalityLibrary.wakeUpMessages.size)
        assertTrue(AreePersonalityLibrary.messagesForCategory(ReminderCategory.NAMAZ).isEmpty())
    }

    @Test
    fun `repository saves prevents duplicates toggles and schedules alarms`() = runTest {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val shadowAlarmManager = Shadows.shadowOf(alarmManager)

        val draft = ReminderEntity(
            category = ReminderCategory.GYM.name,
            title = "Evening Gym",
            message = AreePersonalityLibrary.gymMessages.first().areeText,
            hour = 18,
            minute = 30,
            repeatType = RepeatType.SELECTED_DAYS.name,
            daysOfWeekMask = Weekday.MON.bitMask or Weekday.WED.bitMask or Weekday.FRI.bitMask,
            isEnabled = true
        )

        val firstSave = repository.saveReminder(draft)
        assertTrue(firstSave is SaveReminderResult.Success)
        val savedId = (firstSave as SaveReminderResult.Success).reminderId
        assertTrue(shadowAlarmManager.scheduledAlarms.isNotEmpty())

        val duplicateSave = repository.saveReminder(draft)
        assertEquals(SaveReminderResult.DuplicateSlot, duplicateSave)

        val stored = repository.allReminders.first()
        assertEquals(1, stored.size)

        repository.toggleReminder(stored.first(), false)
        val disabled = repository.allReminders.first().first()
        assertEquals(false, disabled.isEnabled)

        repository.deleteReminder(savedId)
        assertTrue(repository.allReminders.first().isEmpty())
    }

    @Test
    fun `boot receiver completes cleanly for enabled reminders`() {
        val receiver = BootCompletedReceiver()
        receiver.onReceive(context, Intent(Intent.ACTION_BOOT_COMPLETED))
    }

    @Test
    fun `dashboard navigates to category creates reminder and opens settings`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Aree").assertIsDisplayed()

        // Navigate to Gym category
        composeRule.onNodeWithTag("category_card_gym").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Gym").assertIsDisplayed()

        // Open Add Reminder sheet and save
        composeRule.onNodeWithTag("category_fab_add").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("editor_title_input").performTextReplacement("Evening Strength")
        composeRule.onNodeWithTag("editor_save_button").performClick()
        composeRule.waitForIdle()

        assertTrue(
            composeRule.onAllNodesWithTag("editor_save_button").fetchSemanticsNodes().isEmpty()
        )
        composeRule.onNodeWithText("Evening Strength").assertIsDisplayed()

        // Back to dashboard and open Settings
        composeRule.onNodeWithTag("category_back_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dashboard_settings_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Appearance & Themes").assertIsDisplayed()
        composeRule.onNodeWithTag("theme_preset_${AreeThemePreset.MIDNIGHT_OLIVE.name.lowercase()}")
            .performClick()
        composeRule.waitForIdle()
    }
}
