package com.example

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.ReminderEntity
import com.example.data.model.NamazPrayer
import com.example.data.model.ReminderCategory
import com.example.data.repository.SaveReminderResult
import com.example.ui.screens.CategoryDetailScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ReminderEditorSheet
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.AreeTheme
import com.example.ui.viewmodel.AreeViewModel

private const val ROUTE_DASHBOARD = "dashboard"
private const val ROUTE_CATEGORY = "category/{categoryName}"
private const val ROUTE_SETTINGS = "settings"

private data class EditorTarget(
    val category: ReminderCategory,
    val initialPrayer: NamazPrayer? = null,
    val editingReminder: ReminderEntity? = null
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AreeRoot()
        }
    }
}

@Composable
fun AreeRoot(viewModel: AreeViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    var editorTarget by remember { mutableStateOf<EditorTarget?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.refreshPermissions()
        viewModel.showFeedback(
            if (granted) "Notifications enabled for Aree."
            else "Notification permission denied — you can enable it anytime in Settings."
        )
    }

    val requestNotifications: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val openExactAlarmSettings: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.parse("package:${context.packageName}")
            }
            runCatching { context.startActivity(intent) }
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshPermissions()
    }

    LaunchedEffect(uiState.feedbackMessage) {
        val message = uiState.feedbackMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearFeedback()
        }
    }

    AreeTheme(themePreset = uiState.settings.themePreset) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                NavHost(
                    navController = navController,
                    startDestination = ROUTE_DASHBOARD,
                    enterTransition = {
                        slideIntoContainer(
                            AnimatedContentTransitionScope.SlideDirection.Start,
                            animationSpec = tween(280)
                        ) + fadeIn(tween(220))
                    },
                    exitTransition = {
                        slideOutOfContainer(
                            AnimatedContentTransitionScope.SlideDirection.Start,
                            animationSpec = tween(280)
                        ) + fadeOut(tween(180))
                    },
                    popEnterTransition = {
                        slideIntoContainer(
                            AnimatedContentTransitionScope.SlideDirection.End,
                            animationSpec = tween(280)
                        ) + fadeIn(tween(220))
                    },
                    popExitTransition = {
                        slideOutOfContainer(
                            AnimatedContentTransitionScope.SlideDirection.End,
                            animationSpec = tween(280)
                        ) + fadeOut(tween(180))
                    }
                ) {
                    composable(ROUTE_DASHBOARD) {
                        DashboardScreen(
                            uiState = uiState,
                            onOpenCategory = { category ->
                                navController.navigate("category/${category.name}")
                            },
                            onOpenSettings = {
                                navController.navigate(ROUTE_SETTINGS)
                            },
                            onQuickAddCustom = {
                                editorTarget = EditorTarget(category = ReminderCategory.CUSTOM)
                            },
                            onRequestNotificationPermission = requestNotifications,
                            onOpenExactAlarmSettings = openExactAlarmSettings
                        )
                    }

                    composable(
                        route = ROUTE_CATEGORY,
                        arguments = listOf(
                            navArgument("categoryName") { type = NavType.StringType }
                        )
                    ) { backStackEntry ->
                        val categoryName = backStackEntry.arguments?.getString("categoryName")
                        val category = ReminderCategory.fromName(categoryName)
                        CategoryDetailScreen(
                            category = category,
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onAddReminder = { prayer ->
                                editorTarget = EditorTarget(
                                    category = category,
                                    initialPrayer = prayer
                                )
                            },
                            onEditReminder = { reminder ->
                                editorTarget = EditorTarget(
                                    category = category,
                                    initialPrayer = NamazPrayer.fromName(reminder.namazPrayer),
                                    editingReminder = reminder
                                )
                            },
                            onToggleReminder = { reminder, enabled ->
                                viewModel.toggleReminder(reminder, enabled)
                            },
                            onDeleteReminder = { reminder ->
                                viewModel.deleteReminder(reminder)
                            },
                            onAddNamazPreset = { prayer, original, aree ->
                                viewModel.addNamazPreset(prayer, original, aree)
                            },
                            onToggleNamazPreset = { id, selected ->
                                viewModel.toggleNamazPreset(id, selected)
                            },
                            onDeleteNamazPreset = { id ->
                                viewModel.deleteNamazPreset(id)
                            }
                        )
                    }

                    composable(ROUTE_SETTINGS) {
                        SettingsScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onSelectTheme = { viewModel.setThemePreset(it) },
                            onToggleGlobalNotifications = { viewModel.setGlobalNotificationsEnabled(it) },
                            onToggleSound = { viewModel.setGlobalSoundEnabled(it) },
                            onToggleVibration = { viewModel.setGlobalVibrationEnabled(it) },
                            onToggle24Hour = { viewModel.setUse24HourFormat(it) },
                            onSendTestNotification = { viewModel.sendTestNotification() },
                            onRequestNotificationPermission = requestNotifications,
                            onOpenExactAlarmSettings = openExactAlarmSettings,
                            onResyncAlarms = { viewModel.rescheduleAllReminders() },
                            onClearAllReminders = { viewModel.clearAllReminders() }
                        )
                    }
                }
            }
        }

        editorTarget?.let { target ->
            ReminderEditorSheet(
                category = target.category,
                initialPrayer = target.initialPrayer,
                editingReminder = target.editingReminder,
                namazPresets = uiState.namazPresets,
                use24Hour = uiState.settings.use24HourFormat,
                defaultSound = uiState.settings.globalSoundEnabled,
                defaultVibration = uiState.settings.globalVibrationEnabled,
                onDismiss = { editorTarget = null },
                onSave = { entity ->
                    viewModel.saveReminder(entity) { result ->
                        if (result is SaveReminderResult.Success) {
                            editorTarget = null
                            if (!uiState.permissionStatus.notificationsGranted) {
                                requestNotifications()
                            }
                        }
                    }
                }
            )
        }
    }
}
