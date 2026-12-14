package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.NamazMessagePresetEntity
import com.example.data.local.ReminderEntity
import com.example.data.model.NamazPrayer
import com.example.data.model.ReminderCategory
import com.example.data.personality.AreePersonalityLibrary
import com.example.ui.components.AreeConfirmDialog
import com.example.ui.components.AreeFloatingIconBadge
import com.example.ui.components.AreeReminderCard
import com.example.ui.components.AreeRoundedButton
import com.example.ui.components.AreeStaggeredEntrance
import com.example.ui.components.categoryIcon
import com.example.ui.theme.LocalAreeColors
import com.example.ui.viewmodel.AreeUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDetailScreen(
    category: ReminderCategory,
    uiState: AreeUiState,
    onBack: () -> Unit,
    onAddReminder: (NamazPrayer?) -> Unit,
    onEditReminder: (ReminderEntity) -> Unit,
    onToggleReminder: (ReminderEntity, Boolean) -> Unit,
    onDeleteReminder: (ReminderEntity) -> Unit,
    onAddNamazPreset: (NamazPrayer, String, String) -> Unit,
    onToggleNamazPreset: (Long, Boolean) -> Unit,
    onDeleteNamazPreset: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val categoryReminders = remember(uiState.reminders, category) {
        uiState.reminders.filter { it.category == category.name }
    }
    var pendingDelete by remember { mutableStateOf<ReminderEntity?>(null) }
    var presetDialogPrayer by remember { mutableStateOf<NamazPrayer?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = category.displayName,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = category.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("category_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Navigate back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onAddReminder(null) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.testTag("category_fab_add")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add ${category.displayName} reminder")
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            if (category == ReminderCategory.NAMAZ) {
                NamazCategoryContent(
                    reminders = categoryReminders,
                    namazPresets = uiState.namazPresets,
                    use24Hour = uiState.settings.use24HourFormat,
                    onAddPrayerReminder = { prayer -> onAddReminder(prayer) },
                    onEditReminder = onEditReminder,
                    onToggleReminder = onToggleReminder,
                    onRequestDelete = { pendingDelete = it },
                    onOpenAddPresetDialog = { presetDialogPrayer = it },
                    onToggleNamazPreset = onToggleNamazPreset,
                    onDeleteNamazPreset = onDeleteNamazPreset
                )
            } else {
                StandardCategoryContent(
                    category = category,
                    reminders = categoryReminders,
                    use24Hour = uiState.settings.use24HourFormat,
                    onAddReminder = { onAddReminder(null) },
                    onEditReminder = onEditReminder,
                    onToggleReminder = onToggleReminder,
                    onRequestDelete = { pendingDelete = it }
                )
            }
        }
    }

    pendingDelete?.let { reminder ->
        AreeConfirmDialog(
            title = "Delete Reminder?",
            body = "Remove \"${reminder.title}\" permanently? Scheduled notifications for it will be cancelled.",
            confirmText = "Delete",
            onConfirm = {
                onDeleteReminder(reminder)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }

    presetDialogPrayer?.let { prayer ->
        AddNamazPresetDialog(
            prayer = prayer,
            onAdd = { original, aree ->
                onAddNamazPreset(prayer, original, aree)
                presetDialogPrayer = null
            },
            onDismiss = { presetDialogPrayer = null }
        )
    }
}

@Composable
private fun NamazCategoryContent(
    reminders: List<ReminderEntity>,
    namazPresets: List<NamazMessagePresetEntity>,
    use24Hour: Boolean,
    onAddPrayerReminder: (NamazPrayer) -> Unit,
    onEditReminder: (ReminderEntity) -> Unit,
    onToggleReminder: (ReminderEntity, Boolean) -> Unit,
    onRequestDelete: (ReminderEntity) -> Unit,
    onOpenAddPresetDialog: (NamazPrayer) -> Unit,
    onToggleNamazPreset: (Long, Boolean) -> Unit,
    onDeleteNamazPreset: (Long) -> Unit
) {
    val areeColors = LocalAreeColors.current

    LazyColumn(
        modifier = Modifier
            .widthIn(max = 680.dp)
            .fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                ),
                border = BorderStroke(1.dp, areeColors.cardBorder)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Original Namaz Messages Preserved",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = "No pre-selected Namaz list existed in this starter project, so Aree did not invent fake prayer messages. Add your original Fajr, Zuhr, Asr, Maghrib & Isha messages inside any prayer card below.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }

        itemsIndexed(NamazPrayer.entries, key = { _, p -> p.name }) { index, prayer ->
            val prayerReminders = reminders.filter { it.namazPrayer == prayer.name }
            val presetsForPrayer = namazPresets.filter { it.prayer == prayer.name }
            var showPresets by remember(prayer) { mutableStateOf(false) }

            AreeStaggeredEntrance(index = index) {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, areeColors.cardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("namaz_section_${prayer.name.lowercase()}")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AreeFloatingIconBadge(
                                    icon = Icons.Filled.Mosque,
                                    contentDescription = prayer.displayName
                                )
                                Column {
                                    Text(
                                        text = prayer.displayName,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${prayer.subtitle} • ${prayerReminders.count { it.isEnabled }} active",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = { onAddPrayerReminder(prayer) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("add_prayer_${prayer.name.lowercase()}")
                            ) {
                                Icon(
                                    Icons.Filled.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.size(4.dp))
                                Text("Add")
                            }
                        }

                        if (prayerReminders.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            ) {
                                Text(
                                    text = "No ${prayer.displayName} time set yet. Tap Add to schedule manual prayer alerts.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp)
                                )
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                prayerReminders.forEach { item ->
                                    AreeReminderCard(
                                        reminder = item,
                                        use24Hour = use24Hour,
                                        onToggle = { onToggleReminder(item, it) },
                                        onEdit = { onEditReminder(item) },
                                        onDelete = { onRequestDelete(item) }
                                    )
                                }
                            }
                        }

                        Surface(
                            onClick = { showPresets = !showPresets },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Selected ${prayer.displayName} Messages (${presetsForPrayer.size})",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Icon(
                                    imageVector = if (showPresets) {
                                        Icons.Filled.ExpandLess
                                    } else {
                                        Icons.Filled.ExpandMore
                                    },
                                    contentDescription = "Toggle ${prayer.displayName} messages",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        AnimatedVisibility(visible = showPresets) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (presetsForPrayer.isEmpty()) {
                                    Text(
                                        text = "No original ${prayer.displayName} messages added yet.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    presetsForPrayer.forEach { preset ->
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Checkbox(
                                                    checked = preset.isSelected,
                                                    onCheckedChange = {
                                                        onToggleNamazPreset(preset.id, it)
                                                    }
                                                )
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = preset.areeText,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                                IconButton(onClick = { onDeleteNamazPreset(preset.id) }) {
                                                    Icon(
                                                        imageVector = Icons.Filled.DeleteOutline,
                                                        contentDescription = "Remove preset",
                                                        tint = MaterialTheme.colorScheme.error
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                TextButton(onClick = { onOpenAddPresetDialog(prayer) }) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.size(4.dp))
                                    Text("Add Original ${prayer.displayName} Message")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StandardCategoryContent(
    category: ReminderCategory,
    reminders: List<ReminderEntity>,
    use24Hour: Boolean,
    onAddReminder: () -> Unit,
    onEditReminder: (ReminderEntity) -> Unit,
    onToggleReminder: (ReminderEntity, Boolean) -> Unit,
    onRequestDelete: (ReminderEntity) -> Unit
) {
    val areeColors = LocalAreeColors.current
    val personalityMessages = remember(category) {
        AreePersonalityLibrary.messagesForCategory(category)
    }
    var showLibrary by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .widthIn(max = 680.dp)
            .fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (personalityMessages.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, areeColors.cardBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                AreeFloatingIconBadge(
                                    icon = categoryIcon(category),
                                    contentDescription = category.displayName
                                )
                                Column {
                                    Text(
                                        text = if (category == ReminderCategory.CUSTOM) {
                                            "Aree's Suggested Templates"
                                        } else {
                                            "Aree's ${category.displayName} Voice (${personalityMessages.size})"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Caring, playful & tailored for Hasnain",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            IconButton(
                                onClick = { showLibrary = !showLibrary },
                                modifier = Modifier.testTag("toggle_personality_library")
                            ) {
                                Icon(
                                    imageVector = if (showLibrary) {
                                        Icons.Filled.ExpandLess
                                    } else {
                                        Icons.Filled.ExpandMore
                                    },
                                    contentDescription = "Toggle message library"
                                )
                            }
                        }

                        AnimatedVisibility(visible = showLibrary) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                personalityMessages.forEach { msg ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = msg.areeText,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "Original: ${msg.originalText}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (reminders.isEmpty()) {
            item {
                AreeStaggeredEntrance(index = 1) {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, areeColors.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AreeFloatingIconBadge(
                                icon = categoryIcon(category),
                                contentDescription = category.displayName,
                                animateFloat = true
                            )
                            Text(
                                text = "No ${category.displayName} reminders yet",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Add your schedule and Aree will remind Hasnain right on time with her signature tone.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            AreeRoundedButton(
                                text = "Add ${category.displayName} Reminder",
                                onClick = onAddReminder,
                                icon = Icons.Filled.Add,
                                modifier = Modifier.testTag("empty_add_category_button")
                            )
                        }
                    }
                }
            }
        } else {
            itemsIndexed(reminders, key = { _, r -> r.id }) { index, reminder ->
                AreeStaggeredEntrance(index = index + 1) {
                    AreeReminderCard(
                        reminder = reminder,
                        use24Hour = use24Hour,
                        onToggle = { onToggleReminder(reminder, it) },
                        onEdit = { onEditReminder(reminder) },
                        onDelete = { onRequestDelete(reminder) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AddNamazPresetDialog(
    prayer: NamazPrayer,
    onAdd: (original: String, aree: String) -> Unit,
    onDismiss: () -> Unit
) {
    var originalText by remember { mutableStateOf("") }
    var areeText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text("Add ${prayer.displayName} Message") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Enter your original ${prayer.displayName} reminder wording so Aree can use it respectfully for this prayer.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = originalText,
                    onValueChange = { originalText = it },
                    label = { Text("Original Message") },
                    minLines = 2,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = areeText,
                    onValueChange = { areeText = it },
                    label = { Text("Aree Rewritten Wording (optional)") },
                    placeholder = { Text("Leave blank to use original text") },
                    minLines = 2,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(originalText, areeText) },
                enabled = originalText.isNotBlank() || areeText.isNotBlank(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
