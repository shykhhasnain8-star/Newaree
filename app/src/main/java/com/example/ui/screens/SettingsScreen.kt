package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.AreeThemePreset
import com.example.ui.components.AreeConfirmDialog
import com.example.ui.components.AreeRoundedButton
import com.example.ui.components.AreeStaggeredEntrance
import com.example.ui.theme.DeepForestPrimary
import com.example.ui.theme.LocalAreeColors
import com.example.ui.theme.MidnightBackground
import com.example.ui.theme.OlivePrimary
import com.example.ui.theme.ParchmentBackground
import com.example.ui.theme.SageBackground
import com.example.ui.theme.SageGlowPrimary
import com.example.ui.theme.TerracottaPrimary
import com.example.ui.theme.WarmSandBackground
import com.example.ui.viewmodel.AreeUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    uiState: AreeUiState,
    onBack: () -> Unit,
    onSelectTheme: (AreeThemePreset) -> Unit,
    onToggleGlobalNotifications: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleVibration: (Boolean) -> Unit,
    onToggle24Hour: (Boolean) -> Unit,
    onSendTestNotification: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
    onResyncAlarms: () -> Unit,
    onClearAllReminders: () -> Unit,
    modifier: Modifier = Modifier
) {
    val areeColors = LocalAreeColors.current
    var showClearConfirm by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("settings_back_button")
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
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Theme Presets
                item {
                    AreeStaggeredEntrance(index = 0) {
                        SettingsSectionCard(
                            title = "Appearance & Themes",
                            icon = Icons.Filled.Palette
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                AreeThemePreset.entries.forEach { preset ->
                                    val selected = uiState.settings.themePreset == preset
                                    val swatchPair = themePreviewColors(preset)
                                    Surface(
                                        onClick = { onSelectTheme(preset) },
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                        },
                                        border = BorderStroke(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                areeColors.cardBorder
                                            }
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("theme_preset_${preset.name.lowercase()}")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(22.dp)
                                                        .clip(CircleShape)
                                                        .background(swatchPair.first)
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .size(22.dp)
                                                        .clip(CircleShape)
                                                        .background(swatchPair.second)
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = preset.displayName,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = preset.tagline,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            if (selected) {
                                                Icon(
                                                    imageVector = Icons.Filled.CheckCircle,
                                                    contentDescription = "Selected",
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Notification, Sound, Vibration, Time Format
                item {
                    AreeStaggeredEntrance(index = 1) {
                        SettingsSectionCard(
                            title = "Notifications & Sound",
                            icon = Icons.Filled.NotificationsActive
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                SettingsToggleRow(
                                    icon = Icons.Filled.NotificationsActive,
                                    title = "Enable Notifications",
                                    subtitle = "Master switch for all scheduled alerts",
                                    checked = uiState.settings.globalNotificationsEnabled,
                                    onCheckedChange = onToggleGlobalNotifications,
                                    tag = "setting_global_notifications"
                                )
                                SettingsToggleRow(
                                    icon = Icons.Filled.VolumeUp,
                                    title = "Notification Sound",
                                    subtitle = "Play gentle chime on active alerts",
                                    checked = uiState.settings.globalSoundEnabled,
                                    onCheckedChange = onToggleSound,
                                    tag = "setting_global_sound"
                                )
                                SettingsToggleRow(
                                    icon = Icons.Filled.Vibration,
                                    title = "Vibration",
                                    subtitle = "Vibrate when Aree sends a reminder",
                                    checked = uiState.settings.globalVibrationEnabled,
                                    onCheckedChange = onToggleVibration,
                                    tag = "setting_global_vibration"
                                )
                                SettingsToggleRow(
                                    icon = Icons.Filled.Schedule,
                                    title = "24-Hour Clock",
                                    subtitle = "Display times in 24-hour format",
                                    checked = uiState.settings.use24HourFormat,
                                    onCheckedChange = onToggle24Hour,
                                    tag = "setting_24_hour"
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                AreeRoundedButton(
                                    text = "Send Test Notification",
                                    onClick = onSendTestNotification,
                                    icon = Icons.Filled.NotificationsActive,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("settings_test_notification")
                                )
                            }
                        }
                    }
                }

                // Permission Status
                item {
                    AreeStaggeredEntrance(index = 2) {
                        SettingsSectionCard(
                            title = "Permission Status",
                            icon = Icons.Filled.CheckCircle
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                PermissionStatusRow(
                                    label = "Notification Permission (Android 13+)",
                                    granted = uiState.permissionStatus.notificationsGranted,
                                    actionLabel = "Grant",
                                    onAction = onRequestNotificationPermission
                                )
                                PermissionStatusRow(
                                    label = "Exact Alarm Scheduling",
                                    granted = uiState.permissionStatus.exactAlarmsGranted,
                                    actionLabel = "Configure",
                                    onAction = onOpenExactAlarmSettings
                                )
                            }
                        }
                    }
                }

                // Reminder Management
                item {
                    AreeStaggeredEntrance(index = 3) {
                        SettingsSectionCard(
                            title = "Reminder Management",
                            icon = Icons.Filled.Refresh
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = onResyncAlarms,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("settings_resync_alarms")
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.size(8.dp))
                                    Text("Resync Scheduled Alarms (${uiState.activeCount})")
                                }
                                OutlinedButton(
                                    onClick = { showClearConfirm = true },
                                    enabled = uiState.reminders.isNotEmpty(),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("settings_clear_all")
                                ) {
                                    Icon(
                                        Icons.Filled.DeleteSweep,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.size(8.dp))
                                    Text(
                                        "Clear All Reminders (${uiState.reminders.size})",
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }

                // App Info
                item {
                    AreeStaggeredEntrance(index = 4) {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, areeColors.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "About Aree",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Version 1.0 • Native Room + DataStore persistence with AlarmManager scheduling & boot restoration.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }

    if (showClearConfirm) {
        AreeConfirmDialog(
            title = "Clear All Reminders?",
            body = "This deletes all ${uiState.reminders.size} saved reminders and cancels their scheduled Android alarms.",
            confirmText = "Clear All",
            onConfirm = {
                onClearAllReminders()
                showClearConfirm = false
            },
            onDismiss = { showClearConfirm = false }
        )
    }
}

private fun themePreviewColors(preset: AreeThemePreset): Pair<Color, Color> = when (preset) {
    AreeThemePreset.WARM_SAND -> WarmSandBackground to OlivePrimary
    AreeThemePreset.SAGE_GARDEN -> SageBackground to DeepForestPrimary
    AreeThemePreset.TERRACOTTA_SUN -> ParchmentBackground to TerracottaPrimary
    AreeThemePreset.MIDNIGHT_OLIVE -> MidnightBackground to SageGlowPrimary
}

@Composable
private fun SettingsSectionCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    val areeColors = LocalAreeColors.current
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, areeColors.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            content()
        }
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag)
        )
    }
}

@Composable
private fun PermissionStatusRow(
    label: String,
    granted: Boolean,
    actionLabel: String,
    onAction: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (granted) Icons.Filled.CheckCircle else Icons.Filled.WarningAmber,
                contentDescription = null,
                tint = if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (granted) "Granted & ready" else "Action needed",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (granted) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    }
                )
            }
            if (!granted) {
                OutlinedButton(
                    onClick = onAction,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(actionLabel)
                }
            }
        }
    }
}
