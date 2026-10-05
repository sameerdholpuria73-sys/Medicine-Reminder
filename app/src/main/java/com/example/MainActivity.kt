package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppTab
import com.example.ui.MedicationViewModel
import com.example.ui.components.AddMedicineSheet
import com.example.ui.components.MediBottomNavBar
import com.example.ui.components.MediTopAppBar
import com.example.ui.components.NotificationsDialog
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ScheduleTimelineScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.MediReminderTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MediReminderTheme {
                MediReminderApp()
            }
        }
    }
}

@Composable
fun MediReminderApp(
    viewModel: MedicationViewModel = viewModel()
) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val scheduleSubView by viewModel.scheduleSubView.collectAsStateWithLifecycle()
    val medicines by viewModel.medicines.collectAsStateWithLifecycle()
    val historyList by viewModel.doseHistory.collectAsStateWithLifecycle()
    val totalDoses by viewModel.totalDosesCount.collectAsStateWithLifecycle()
    val takenDoses by viewModel.takenDosesCount.collectAsStateWithLifecycle()
    val isBannerVisible by viewModel.isBannerVisible.collectAsStateWithLifecycle()
    val isAddModalOpen by viewModel.isAddModalOpen.collectAsStateWithLifecycle()
    val selectedDay by viewModel.selectedCalendarDay.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var showNotificationsDialog by remember { mutableStateOf(false) }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    // Back handling
    BackHandler(enabled = scheduleSubView || currentTab != AppTab.SCHEDULE) {
        if (scheduleSubView) {
            viewModel.setScheduleSubView(false)
        } else if (currentTab != AppTab.SCHEDULE) {
            viewModel.setTab(AppTab.SCHEDULE)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            MediTopAppBar(
                avatarUrl = userProfile.avatarUrl,
                onAvatarClick = { viewModel.setTab(AppTab.SETTINGS) },
                onNotificationClick = { showNotificationsDialog = true }
            )
        },
        bottomBar = {
            MediBottomNavBar(
                currentTab = currentTab,
                onTabSelected = { tab ->
                    viewModel.setTab(tab)
                    if (tab == AppTab.SCHEDULE) {
                        viewModel.setScheduleSubView(false)
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (currentTab) {
                AppTab.SCHEDULE -> {
                    if (scheduleSubView) {
                        ScheduleTimelineScreen(
                            medicines = medicines,
                            selectedDay = selectedDay,
                            onSelectDay = { viewModel.selectCalendarDay(it) },
                            onAddDoseClick = { viewModel.openAddModal() },
                            onBackClick = { viewModel.setScheduleSubView(false) }
                        )
                    } else {
                        HomeScreen(
                            medicines = medicines,
                            totalDoses = totalDoses,
                            takenDoses = takenDoses,
                            isBannerVisible = isBannerVisible,
                            onDismissBanner = { viewModel.dismissBanner() },
                            onMarkTaken = { viewModel.markTaken(it) },
                            onSkipDose = { viewModel.skipDose(it) },
                            onUndoDose = { viewModel.undoDose(it) },
                            onAddMedicineClick = { viewModel.openAddModal() },
                            onViewAllClick = { viewModel.setScheduleSubView(true) }
                        )
                    }
                }

                AppTab.HISTORY -> {
                    HistoryScreen(
                        historyList = historyList
                    )
                }

                AppTab.SETTINGS -> {
                    SettingsScreen(
                        profile = userProfile,
                        medicines = medicines,
                        onAddPrescriptionClick = { viewModel.openAddModal() },
                        onDeleteMedicine = { viewModel.deleteMedicine(it) },
                        onToggleReminderSound = { viewModel.toggleReminderSound(it) },
                        onToggleCaregiverSync = { viewModel.toggleCaregiverSync(it) }
                    )
                }
            }
        }
    }

    // Add Medicine Modal Bottom Sheet
    AddMedicineSheet(
        isOpen = isAddModalOpen,
        onDismiss = { viewModel.closeAddModal() },
        onSave = { name, dosage, time, instructions, timeSlot, iconType, frequency ->
            viewModel.addMedicine(
                name = name,
                dosage = dosage,
                time = time,
                instructions = instructions,
                timeSlot = timeSlot,
                iconType = iconType,
                frequency = frequency
            )
        }
    )

    // Notifications Dialog
    NotificationsDialog(
        isOpen = showNotificationsDialog,
        onDismiss = { showNotificationsDialog = false }
    )
}
