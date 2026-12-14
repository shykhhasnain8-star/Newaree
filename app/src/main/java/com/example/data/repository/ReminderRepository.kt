package com.example.data.repository

import com.example.data.local.NamazPresetDao
import com.example.data.local.NamazMessagePresetEntity
import com.example.data.local.ReminderDao
import com.example.data.local.ReminderEntity
import com.example.data.model.NamazPrayer
import com.example.data.model.ReminderCategory
import com.example.data.model.RepeatType
import com.example.notifications.ReminderAlarmScheduler
import com.example.notifications.ScheduleCalculator
import kotlinx.coroutines.flow.Flow

sealed class SaveReminderResult {
    data class Success(val reminderId: Long) : SaveReminderResult()
    data class ValidationError(val reason: String) : SaveReminderResult()
    data object DuplicateSlot : SaveReminderResult()
}

class ReminderRepository(
    private val reminderDao: ReminderDao,
    private val namazPresetDao: NamazPresetDao,
    private val alarmScheduler: ReminderAlarmScheduler
) {

    val allReminders: Flow<List<ReminderEntity>> = reminderDao.observeAllReminders()
    val allNamazPresets: Flow<List<NamazMessagePresetEntity>> = namazPresetDao.observeAllPresets()

    fun observeByCategory(category: ReminderCategory): Flow<List<ReminderEntity>> =
        reminderDao.observeRemindersByCategory(category.name)

    suspend fun saveReminder(draft: ReminderEntity): SaveReminderResult {
        if (draft.title.isBlank()) {
            return SaveReminderResult.ValidationError("Please give this reminder a title.")
        }
        val repeatType = RepeatType.fromName(draft.repeatType)
        if (repeatType == RepeatType.SELECTED_DAYS && draft.daysOfWeekMask == 0) {
            return SaveReminderResult.ValidationError("Select at least one weekday to repeat.")
        }
        if (repeatType == RepeatType.ONCE && draft.isEnabled) {
            val next = ScheduleCalculator.nextTriggerMillis(draft)
            if (next == null) {
                return SaveReminderResult.ValidationError("Please choose a future date and time.")
            }
        }

        val duplicate = reminderDao.findDuplicateReminderSync(
            category = draft.category,
            namazPrayer = draft.namazPrayer,
            hour = draft.hour,
            minute = draft.minute,
            repeatType = draft.repeatType,
            daysOfWeekMask = draft.daysOfWeekMask,
            scheduledDateMillis = draft.scheduledDateMillis,
            excludeId = draft.id
        )
        if (duplicate != null) {
            return SaveReminderResult.DuplicateSlot
        }

        val now = System.currentTimeMillis()
        val id = if (draft.id == 0L) {
            val inserted = draft.copy(createdAtMillis = now, updatedAtMillis = now)
            reminderDao.insertReminder(inserted)
        } else {
            val updated = draft.copy(updatedAtMillis = now)
            reminderDao.updateReminder(updated)
            draft.id
        }

        val savedEntity = draft.copy(id = id, updatedAtMillis = now)
        if (savedEntity.isEnabled) {
            alarmScheduler.schedule(savedEntity)
        } else {
            alarmScheduler.cancel(savedEntity.id)
        }
        return SaveReminderResult.Success(id)
    }

    suspend fun toggleReminder(reminder: ReminderEntity, enabled: Boolean) {
        val now = System.currentTimeMillis()
        val updated = reminder.copy(isEnabled = enabled, updatedAtMillis = now)
        // If re-enabling a past ONCE reminder, bump its date to today/tomorrow if needed
        val adjusted = if (enabled && RepeatType.fromName(updated.repeatType) == RepeatType.ONCE) {
            val next = ScheduleCalculator.nextTriggerMillis(updated, now)
            if (next == null) {
                updated.copy(scheduledDateMillis = null)
            } else {
                updated
            }
        } else {
            updated
        }
        reminderDao.updateReminder(adjusted)
        if (adjusted.isEnabled) {
            alarmScheduler.schedule(adjusted)
        } else {
            alarmScheduler.cancel(adjusted.id)
        }
    }

    suspend fun deleteReminder(reminderId: Long) {
        alarmScheduler.cancel(reminderId)
        reminderDao.deleteReminderById(reminderId)
    }

    suspend fun clearCategory(category: ReminderCategory) {
        val enabled = reminderDao.getEnabledRemindersSync()
        enabled.filter { it.category == category.name }.forEach {
            alarmScheduler.cancel(it.id)
        }
        reminderDao.deleteByCategory(category.name)
    }

    suspend fun clearAllReminders() {
        val enabled = reminderDao.getEnabledRemindersSync()
        enabled.forEach { alarmScheduler.cancel(it.id) }
        reminderDao.deleteAllReminders()
    }

    suspend fun rescheduleAll() {
        val enabled = reminderDao.getEnabledRemindersSync()
        alarmScheduler.rescheduleAllEnabled(enabled)
    }

    suspend fun addNamazPreset(prayer: NamazPrayer, originalText: String, areeText: String) {
        val trimmedOriginal = originalText.trim()
        val trimmedAree = areeText.trim().ifBlank { trimmedOriginal }
        if (trimmedAree.isBlank()) return
        namazPresetDao.insertPreset(
            NamazMessagePresetEntity(
                prayer = prayer.name,
                originalText = trimmedOriginal.ifBlank { trimmedAree },
                areeText = trimmedAree,
                isSelected = true
            )
        )
    }

    suspend fun toggleNamazPreset(presetId: Long, selected: Boolean) {
        namazPresetDao.setPresetSelected(presetId, selected)
    }

    suspend fun deleteNamazPreset(presetId: Long) {
        namazPresetDao.deletePresetById(presetId)
    }
}
