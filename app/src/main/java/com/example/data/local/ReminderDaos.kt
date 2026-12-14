package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {

    @Query("SELECT * FROM reminders ORDER BY hour ASC, minute ASC, id ASC")
    fun observeAllReminders(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE category = :category ORDER BY hour ASC, minute ASC, id ASC")
    fun observeRemindersByCategory(category: String): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE isEnabled = 1 ORDER BY hour ASC, minute ASC")
    suspend fun getEnabledRemindersSync(): List<ReminderEntity>

    @Query("SELECT * FROM reminders WHERE id = :id LIMIT 1")
    suspend fun getReminderByIdSync(id: Long): ReminderEntity?

    @Query(
        """
        SELECT * FROM reminders 
        WHERE category = :category 
          AND COALESCE(namazPrayer, '') = COALESCE(:namazPrayer, '')
          AND hour = :hour 
          AND minute = :minute 
          AND repeatType = :repeatType
          AND daysOfWeekMask = :daysOfWeekMask
          AND COALESCE(scheduledDateMillis, -1) = COALESCE(:scheduledDateMillis, -1)
          AND id != :excludeId
        LIMIT 1
        """
    )
    suspend fun findDuplicateReminderSync(
        category: String,
        namazPrayer: String?,
        hour: Int,
        minute: Int,
        repeatType: String,
        daysOfWeekMask: Int,
        scheduledDateMillis: Long?,
        excludeId: Long
    ): ReminderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: ReminderEntity): Long

    @Update
    suspend fun updateReminder(reminder: ReminderEntity)

    @Query("UPDATE reminders SET isEnabled = :enabled, updatedAtMillis = :updatedAt WHERE id = :id")
    suspend fun setReminderEnabled(id: Long, enabled: Boolean, updatedAt: Long)

    @Query("UPDATE reminders SET lastTriggeredMillis = :triggeredAt WHERE id = :id")
    suspend fun updateLastTriggered(id: Long, triggeredAt: Long)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteReminderById(id: Long)

    @Query("DELETE FROM reminders WHERE category = :category")
    suspend fun deleteByCategory(category: String)

    @Query("DELETE FROM reminders")
    suspend fun deleteAllReminders()
}

@Dao
interface NamazPresetDao {

    @Query("SELECT * FROM namaz_message_presets ORDER BY id ASC")
    fun observeAllPresets(): Flow<List<NamazMessagePresetEntity>>

    @Query("SELECT * FROM namaz_message_presets WHERE prayer = :prayer AND isSelected = 1 ORDER BY id ASC")
    suspend fun getSelectedPresetsForPrayerSync(prayer: String): List<NamazMessagePresetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreset(preset: NamazMessagePresetEntity): Long

    @Query("UPDATE namaz_message_presets SET isSelected = :selected WHERE id = :id")
    suspend fun setPresetSelected(id: Long, selected: Boolean)

    @Query("DELETE FROM namaz_message_presets WHERE id = :id")
    suspend fun deletePresetById(id: Long)
}
