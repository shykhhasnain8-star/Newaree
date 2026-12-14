package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.AreeApplication
import com.example.data.local.NamazMessagePresetEntity
import com.example.data.local.ReminderEntity
import com.example.data.model.AreeThemePreset
import com.example.data.model.NamazPrayer
import com.example.data.model.ReminderCategory
import com.example.data.preferences.UserSettings
import com.example.data.repository.SaveReminderResult
import com.example.notifications.ReminderAlarmReceiver
import com.example.notifications.ReminderAlarmScheduler
import com.example.notifications.ScheduleCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class UpcomingReminderInfo(
    val reminder: ReminderEntity,
    val triggerAtMillis: Long,
    val formattedTime: String,
    val countdownLabel: String
)

data class CategorySummary(
    val category: ReminderCategory,
    val activeCount: Int,
    val totalCount: Int
)

data class PermissionStatus(
    val notificationsGranted: Boolean = true,
    val exactAlarmsGranted: Boolean = true
)

data class AreeUiState(
    val isLoading: Boolean = true,
    val settings: UserSettings = UserSettings(),
    val reminders: List<ReminderEntity> = emptyList(),
    val namazPresets: List<NamazMessagePresetEntity> = emptyList(),
    val nextUpcoming: UpcomingReminderInfo? = null,
    val activeCount: Int = 0,
    val categorySummaries: List<CategorySummary> = emptyList(),
    val permissionStatus: PermissionStatus = PermissionStatus(),
    val feedbackMessage: String? = null
)

class AreeViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as AreeApplication
    private val repository = app.reminderRepository
    private val prefs = app.preferencesRepository
    private val scheduler = app.alarmScheduler

    private val permissionFlow = MutableStateFlow(readPermissionStatus())
    private val feedbackFlow = MutableStateFlow<String?>(null)

    val uiState: StateFlow<AreeUiState> = combine(
        prefs.settingsFlow,
        repository.allReminders,
        repository.allNamazPresets,
        permissionFlow,
        feedbackFlow
    ) { settings, reminders, presets, permissions, feedback ->
        val now = System.currentTimeMillis()
        val activeReminders = reminders.filter { it.isEnabled }
        val nextUpcoming = activeReminders
            .mapNotNull { reminder ->
                val trigger = ScheduleCalculator.nextTriggerMillis(reminder, now)
                if (trigger != null) reminder to trigger else null
            }
            .minByOrNull { it.second }
            ?.let { (reminder, trigger) ->
                UpcomingReminderInfo(
                    reminder = reminder,
                    triggerAtMillis = trigger,
                    formattedTime = ScheduleCalculator.formatTime(
                        reminder.hour,
                        reminder.minute,
                        settings.use24HourFormat
                    ),
                    countdownLabel = ScheduleCalculator.formatCountdown(trigger, now)
                )
            }

        val summaries = ReminderCategory.entries.map { category ->
            val inCategory = reminders.filter { it.category == category.name }
            CategorySummary(
                category = category,
                activeCount = inCategory.count { it.isEnabled },
                totalCount = inCategory.size
            )
        }

        AreeUiState(
            isLoading = false,
            settings = settings,
            reminders = reminders,
            namazPresets = presets,
            nextUpcoming = nextUpcoming,
            activeCount = activeReminders.size,
            categorySummaries = summaries,
            permissionStatus = permissions,
            feedbackMessage = feedback
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AreeUiState()
    )

    fun refreshPermissions() {
        permissionFlow.value = readPermissionStatus()
    }

    private fun readPermissionStatus(): PermissionStatus = PermissionStatus(
        notificationsGranted = scheduler.hasNotificationPermission(),
        exactAlarmsGranted = scheduler.canScheduleExactAlarms()
    )

    fun clearFeedback() {
        feedbackFlow.value = null
    }

    fun showFeedback(message: String) {
        feedbackFlow.value = message
    }

    fun saveReminder(
        draft: ReminderEntity,
        onResult: (SaveReminderResult) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.saveReminder(draft)
            when (result) {
                is SaveReminderResult.Success -> {
                    feedbackFlow.value = if (draft.id == 0L) {
                        "Reminder saved — Aree won't let you miss it."
                    } else {
                        "Reminder updated."
                    }
                }
                is SaveReminderResult.DuplicateSlot -> {
                    feedbackFlow.value = "A reminder already exists for this exact time & schedule."
                }
                is SaveReminderResult.ValidationError -> {
                    feedbackFlow.value = result.reason
                }
            }
            onResult(result)
        }
    }

    fun toggleReminder(reminder: ReminderEntity, enabled: Boolean) {
        viewModelScope.launch {
            repository.toggleReminder(reminder, enabled)
            feedbackFlow.value = if (enabled) {
                "${reminder.title} turned on."
            } else {
                "${reminder.title} paused."
            }
        }
    }

    fun deleteReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            repository.deleteReminder(reminder.id)
            feedbackFlow.value = "${reminder.title} deleted."
        }
    }

    fun clearCategoryReminders(category: ReminderCategory) {
        viewModelScope.launch {
            repository.clearCategory(category)
            feedbackFlow.value = "Cleared ${category.displayName} reminders."
        }
    }

    fun clearAllReminders() {
        viewModelScope.launch {
            repository.clearAllReminders()
            feedbackFlow.value = "All reminders cleared."
        }
    }

    fun rescheduleAllReminders() {
        viewModelScope.launch {
            repository.rescheduleAll()
            feedbackFlow.value = "All active reminders synced with Android scheduler."
        }
    }

    fun addNamazPreset(prayer: NamazPrayer, originalText: String, areeText: String) {
        viewModelScope.launch {
            repository.addNamazPreset(prayer, originalText, areeText)
            feedbackFlow.value = "${prayer.displayName} message added."
        }
    }

    fun toggleNamazPreset(presetId: Long, selected: Boolean) {
        viewModelScope.launch {
            repository.toggleNamazPreset(presetId, selected)
        }
    }

    fun deleteNamazPreset(presetId: Long) {
        viewModelScope.launch {
            repository.deleteNamazPreset(presetId)
        }
    }

    fun setThemePreset(preset: AreeThemePreset) {
        viewModelScope.launch {
            prefs.setThemePreset(preset)
        }
    }

    fun setGlobalNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setGlobalNotificationsEnabled(enabled)
        }
    }

    fun setGlobalSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setGlobalSoundEnabled(enabled)
        }
    }

    fun setGlobalVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setGlobalVibrationEnabled(enabled)
        }
    }

    fun setUse24HourFormat(use24Hour: Boolean) {
        viewModelScope.launch {
            prefs.setUse24HourFormat(use24Hour)
        }
    }

    fun sendTestNotification() {
        val current = uiState.value
        if (!current.permissionStatus.notificationsGranted) {
            feedbackFlow.value = "Enable notification permission first so Aree can notify you."
            return
        }
        ReminderAlarmReceiver.showReminderNotification(
            context = app,
            notificationId = 999_001,
            title = "Aree • Test Check-in",
            body = "Hasnain sahab, notifications bilkul theek kaam kar rahi hain — ab bahane nahi chalenge ✨",
            category = ReminderCategory.CUSTOM,
            soundEnabled = current.settings.globalSoundEnabled,
            vibrationEnabled = current.settings.globalVibrationEnabled
        )
        feedbackFlow.value = "Test notification sent."
    }
}
