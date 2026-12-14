package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.NamazMessagePresetEntity
import com.example.data.local.ReminderEntity
import com.example.data.model.NamazPrayer
import com.example.data.model.ReminderCategory
import com.example.data.model.RepeatType
import com.example.data.model.Weekday
import com.example.data.personality.AreePersonalityLibrary
import com.example.notifications.ScheduleCalculator
import com.example.ui.components.AreeRoundedButton
import com.example.ui.theme.LocalAreeColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReminderEditorSheet(
    category: ReminderCategory,
    initialPrayer: NamazPrayer?,
    editingReminder: ReminderEntity?,
    namazPresets: List<NamazMessagePresetEntity>,
    use24Hour: Boolean,
    defaultSound: Boolean,
    defaultVibration: Boolean,
    onDismiss: () -> Unit,
    onSave: (ReminderEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val areeColors = LocalAreeColors.current

    var selectedPrayer by remember(editingReminder, initialPrayer) {
        mutableStateOf(
            NamazPrayer.fromName(editingReminder?.namazPrayer)
                ?: initialPrayer
                ?: if (category == ReminderCategory.NAMAZ) NamazPrayer.FAJR else null
        )
    }

    var title by remember(editingReminder, selectedPrayer) {
        mutableStateOf(
            editingReminder?.title
                ?: if (category == ReminderCategory.NAMAZ && selectedPrayer != null) {
                    "${selectedPrayer!!.displayName} Namaz"
                } else {
                    category.defaultTitle
                }
        )
    }

    val categoryTemplates = remember(category) {
        AreePersonalityLibrary.messagesForCategory(category)
    }

    var hour by remember(editingReminder, selectedPrayer) {
        mutableIntStateOf(
            editingReminder?.hour
                ?: selectedPrayer?.defaultHour
                ?: when (category) {
                    ReminderCategory.WAKE_UP -> 5
                    ReminderCategory.GYM -> 18
                    ReminderCategory.MADARSA -> 16
                    ReminderCategory.SLEEP -> 23
                    else -> 9
                }
        )
    }
    var minute by remember(editingReminder, selectedPrayer) {
        mutableIntStateOf(
            editingReminder?.minute
                ?: selectedPrayer?.defaultMinute
                ?: 0
        )
    }

    var repeatType by remember(editingReminder) {
        mutableStateOf(
            RepeatType.fromName(editingReminder?.repeatType ?: RepeatType.DAILY.name)
        )
    }
    var daysMask by remember(editingReminder) {
        mutableIntStateOf(editingReminder?.daysOfWeekMask ?: Weekday.ALL_DAYS_MASK)
    }
    var scheduledDateMillis by remember(editingReminder) {
        mutableStateOf(
            editingReminder?.scheduledDateMillis
                ?: ScheduleCalculator.startOfDayMillis(System.currentTimeMillis())
        )
    }

    var useMessageRotation by remember(editingReminder) {
        mutableStateOf(
            editingReminder?.useMessageRotation
                ?: (category != ReminderCategory.CUSTOM && category != ReminderCategory.NAMAZ)
        )
    }

    var selectedVariationId by remember(editingReminder) {
        mutableStateOf(
            editingReminder?.selectedVariationId ?: categoryTemplates.firstOrNull()?.id
        )
    }

    var message by remember(editingReminder, category) {
        mutableStateOf(
            editingReminder?.message
                ?: when {
                    category == ReminderCategory.NAMAZ -> ""
                    category == ReminderCategory.CUSTOM -> ""
                    else -> categoryTemplates.firstOrNull()?.areeText.orEmpty()
                }
        )
    }

    var soundEnabled by remember(editingReminder) {
        mutableStateOf(editingReminder?.soundEnabled ?: defaultSound)
    }
    var vibrationEnabled by remember(editingReminder) {
        mutableStateOf(editingReminder?.vibrationEnabled ?: defaultVibration)
    }

    var showTimePicker by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var inlineError by remember { mutableStateOf<String?>(null) }

    val prayerPresets = remember(namazPresets, selectedPrayer) {
        val prayerName = selectedPrayer?.name
        if (prayerName == null) emptyList() else namazPresets.filter { it.prayer == prayerName }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = if (editingReminder == null) {
                    "New ${category.displayName} Reminder"
                } else {
                    "Edit ${category.displayName} Reminder"
                },
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (category == ReminderCategory.NAMAZ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Prayer",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        NamazPrayer.entries.forEach { prayer ->
                            val selected = selectedPrayer == prayer
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedPrayer = prayer
                                    if (editingReminder == null) {
                                        title = "${prayer.displayName} Namaz"
                                        hour = prayer.defaultHour
                                        minute = prayer.defaultMinute
                                    }
                                },
                                label = { Text(prayer.displayName) },
                                leadingIcon = if (selected) {
                                    { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                } else null,
                                modifier = Modifier.testTag("namaz_chip_${prayer.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    inlineError = null
                },
                label = { Text("Reminder Title") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("editor_title_input")
            )

            // Time & Optional Date Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    onClick = { showTimePicker = true },
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, areeColors.cardBorder),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("editor_time_button")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccessTime,
                            contentDescription = "Select time",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                text = "Time",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = ScheduleCalculator.formatTime(hour, minute, use24Hour),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = repeatType == RepeatType.ONCE, modifier = Modifier.weight(1f)) {
                    Surface(
                        onClick = { showDatePicker = true },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, areeColors.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("editor_date_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CalendarToday,
                                contentDescription = "Select date",
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Column {
                                Text(
                                    text = "Date",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = ScheduleCalculator.formatDate(scheduledDateMillis),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Repeat Schedule
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Repeat",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RepeatType.entries.forEach { option ->
                        val selected = repeatType == option
                        FilterChip(
                            selected = selected,
                            onClick = {
                                repeatType = option
                                inlineError = null
                            },
                            label = { Text(option.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("repeat_option_${option.name.lowercase()}")
                        )
                    }
                }

                AnimatedVisibility(visible = repeatType == RepeatType.SELECTED_DAYS) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Weekday.entries.forEach { day ->
                            val isSelected = (daysMask and day.bitMask) != 0
                            Surface(
                                shape = CircleShape,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) MaterialTheme.colorScheme.primary else areeColors.cardBorder
                                ),
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        daysMask = daysMask xor day.bitMask
                                        inlineError = null
                                    }
                                    .testTag("weekday_chip_${day.name.lowercase()}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = day.shortLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Aree Message Section
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Aree's Notification Message",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (category != ReminderCategory.CUSTOM) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Rotate message variations",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (category == ReminderCategory.NAMAZ) {
                                        if (prayerPresets.isEmpty()) {
                                            "Add your original ${selectedPrayer?.displayName ?: "Namaz"} messages in the prayer card to enable rotation."
                                        } else {
                                            "Cycles through your ${prayerPresets.count { it.isSelected }} saved ${selectedPrayer?.displayName} messages."
                                        }
                                    } else {
                                        "Cycles naturally through Aree's rewritten variations."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = useMessageRotation,
                                onCheckedChange = { useMessageRotation = it },
                                modifier = Modifier.testTag("editor_rotate_switch")
                            )
                        }
                    }
                }

                if (category == ReminderCategory.NAMAZ && prayerPresets.isNotEmpty()) {
                    Text(
                        text = "Your saved ${selectedPrayer?.displayName} messages:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        prayerPresets.forEach { preset ->
                            val isChosen = message == preset.areeText
                            Surface(
                                onClick = {
                                    message = preset.areeText
                                    useMessageRotation = false
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isChosen) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (isChosen) MaterialTheme.colorScheme.primary else areeColors.cardBorder
                                )
                            ) {
                                Text(
                                    text = preset.areeText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp)
                                )
                            }
                        }
                    }
                }

                if (categoryTemplates.isNotEmpty()) {
                    Text(
                        text = if (category == ReminderCategory.CUSTOM) {
                            "Optional Aree-style templates (tap to use):"
                        } else {
                            "Choose one of Aree's messages or write your own:"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        categoryTemplates.forEach { tpl ->
                            val isChosen = selectedVariationId == tpl.id && message == tpl.areeText
                            Surface(
                                onClick = {
                                    selectedVariationId = tpl.id
                                    message = tpl.areeText
                                    if (category != ReminderCategory.CUSTOM) {
                                        useMessageRotation = false
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isChosen) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (isChosen) MaterialTheme.colorScheme.primary else areeColors.cardBorder
                                ),
                                modifier = Modifier.testTag("template_option_${tpl.id}")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = tpl.areeText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Based on: ${tpl.originalText}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = message,
                    onValueChange = {
                        message = it
                        inlineError = null
                    },
                    label = {
                        Text(
                            if (category == ReminderCategory.NAMAZ) {
                                "Prayer Notification Message (optional)"
                            } else {
                                "Custom / Selected Message"
                            }
                        )
                    },
                    placeholder = {
                        Text(
                            if (category == ReminderCategory.NAMAZ) {
                                "Write a respectful reminder or leave blank for default prayer alert"
                            } else {
                                "Write your own message in Aree's style..."
                            }
                        )
                    },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_message_input")
                )
            }

            // Sound & Vibration toggles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Sound", style = MaterialTheme.typography.labelLarge)
                        Switch(checked = soundEnabled, onCheckedChange = { soundEnabled = it })
                    }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Vibrate", style = MaterialTheme.typography.labelLarge)
                        Switch(checked = vibrationEnabled, onCheckedChange = { vibrationEnabled = it })
                    }
                }
            }

            if (inlineError != null) {
                Text(
                    text = inlineError!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("editor_cancel_button")
                ) {
                    Text("Cancel")
                }
                AreeRoundedButton(
                    text = if (editingReminder == null) "Save Reminder" else "Update",
                    onClick = {
                        if (title.isBlank()) {
                            inlineError = "Please enter a title for this reminder."
                            return@AreeRoundedButton
                        }
                        if (repeatType == RepeatType.SELECTED_DAYS && daysMask == 0) {
                            inlineError = "Select at least one weekday."
                            return@AreeRoundedButton
                        }
                        val finalMessage = message.trim().ifBlank {
                            if (category == ReminderCategory.NAMAZ && selectedPrayer != null) {
                                AreePersonalityLibrary.defaultNeutralPrayerReminder(selectedPrayer!!)
                            } else if (category == ReminderCategory.CUSTOM) {
                                title.trim()
                            } else {
                                ""
                            }
                        }
                        onSave(
                            ReminderEntity(
                                id = editingReminder?.id ?: 0L,
                                category = category.name,
                                namazPrayer = if (category == ReminderCategory.NAMAZ) {
                                    selectedPrayer?.name
                                } else null,
                                title = title.trim(),
                                message = finalMessage,
                                useMessageRotation = if (category == ReminderCategory.CUSTOM) {
                                    false
                                } else {
                                    useMessageRotation
                                },
                                selectedVariationId = selectedVariationId,
                                hour = hour,
                                minute = minute,
                                repeatType = repeatType.name,
                                daysOfWeekMask = if (repeatType == RepeatType.DAILY) {
                                    Weekday.ALL_DAYS_MASK
                                } else {
                                    daysMask
                                },
                                scheduledDateMillis = if (repeatType == RepeatType.ONCE) {
                                    scheduledDateMillis
                                } else {
                                    null
                                },
                                isEnabled = editingReminder?.isEnabled ?: true,
                                soundEnabled = soundEnabled,
                                vibrationEnabled = vibrationEnabled,
                                createdAtMillis = editingReminder?.createdAtMillis
                                    ?: System.currentTimeMillis(),
                                updatedAtMillis = System.currentTimeMillis(),
                                lastTriggeredMillis = editingReminder?.lastTriggeredMillis ?: 0L
                            )
                        )
                    },
                    modifier = Modifier
                        .weight(1.3f)
                        .height(50.dp)
                        .testTag("editor_save_button")
                )
            }
        }
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = hour,
            initialMinute = minute,
            is24Hour = use24Hour
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            shape = RoundedCornerShape(24.dp),
            confirmButton = {
                TextButton(
                    onClick = {
                        hour = timePickerState.hour
                        minute = timePickerState.minute
                        showTimePicker = false
                    },
                    modifier = Modifier.testTag("time_picker_confirm")
                ) {
                    Text("Set Time")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Cancel")
                }
            },
            text = {
                TimePicker(state = timePickerState)
            }
        )
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = scheduledDateMillis
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let {
                            scheduledDateMillis = ScheduleCalculator.startOfDayMillis(it)
                        }
                        showDatePicker = false
                    },
                    modifier = Modifier.testTag("date_picker_confirm")
                ) {
                    Text("Choose")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
