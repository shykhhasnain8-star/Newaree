package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val category: String,
    val namazPrayer: String? = null,
    val title: String,
    val message: String,
    val useMessageRotation: Boolean = true,
    val selectedVariationId: String? = null,
    val hour: Int,
    val minute: Int,
    val repeatType: String,
    val daysOfWeekMask: Int,
    val scheduledDateMillis: Long? = null,
    val isEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis(),
    val lastTriggeredMillis: Long = 0L
)

@Entity(tableName = "namaz_message_presets")
data class NamazMessagePresetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val prayer: String,
    val originalText: String,
    val areeText: String,
    val isSelected: Boolean = true
)
