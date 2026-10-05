package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.DoseHistory
import com.example.data.model.DoseStatus
import com.example.data.model.Medicine
import com.example.data.repository.MedicationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab {
    SCHEDULE,
    HISTORY,
    SETTINGS
}

data class UserProfile(
    val name: String = "Eleanor Vance",
    val caregiverName: String = "Dr. Robert Vance",
    val caregiverPhone: String = "+1 (555) 234-5678",
    val avatarUrl: String = "https://lh3.googleusercontent.com/aida-public/AB6AXuCNb2mcCN4vuC_iQYCgocflSTRPapUXFam2Pu50NCd3MeTP--2an7QVCGJUZoaFsfXEPMSNsYTlFT0JK7izzYVxp_7uS3Xh2wg_E33vxuQ3pf8cmUzjbwuQIfVmzu_yMymU9EC8lZO_1E0sUeerW9XkX0l5kbHEt8Mm6HvJQ4jcta05TjLDnEAse2JnMvoBpXcUU224jER7n40FXOvsg1r7OrWZNBzCzawwuw5FwJ9XJQJe7QDWH0F0xg",
    val profilePictureUrl: String = "https://lh3.googleusercontent.com/aida-public/AB6AXuAXY3ul_Zr_Zg-daYbn8IhYBsy0I1YyJIO3l1bS6ZZ-cSCOnnYGlLymD_zxr_i_uQqPibWm8eYjdRZpfimWOPopv02Web1eilmf0-xCJ8IKVuYtbvNMVGUKsZptJkpV3K7rdgAoUQEzMlJsLLbs77qUa3H9ZJhyIOwMOMTzSkYvOw_5ekhE1NKmo7FaZiQDS-8np1VrkPnJFM-S1mZao5NuxK_1mvYDkVw0LC2G_TArb50cHt88wkbRNg",
    val reminderSoundEnabled: Boolean = true,
    val caregiverNotificationSync: Boolean = true,
    val emergencyContact: String = "911 or (555) 987-6543"
)

class MedicationViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MedicationRepository

    val medicines: StateFlow<List<Medicine>>
    val doseHistory: StateFlow<List<DoseHistory>>

    private val _currentTab = MutableStateFlow(AppTab.SCHEDULE)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _isBannerVisible = MutableStateFlow(true)
    val isBannerVisible: StateFlow<Boolean> = _isBannerVisible.asStateFlow()

    private val _isAddModalOpen = MutableStateFlow(false)
    val isAddModalOpen: StateFlow<Boolean> = _isAddModalOpen.asStateFlow()

    private val _selectedCalendarDay = MutableStateFlow(24)
    val selectedCalendarDay: StateFlow<Int> = _selectedCalendarDay.asStateFlow()

    private val _scheduleSubView = MutableStateFlow(false) // false = Today Dashboard, true = Timeline Calendar
    val scheduleSubView: StateFlow<Boolean> = _scheduleSubView.asStateFlow()

    private val _userProfile = MutableStateFlow(UserProfile())
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application, viewModelScope)
        repository = MedicationRepository(database.medicineDao(), database.doseHistoryDao())

        viewModelScope.launch {
            repository.ensureInitialData()
        }

        medicines = repository.activeMedicines.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        doseHistory = repository.allHistory.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )
    }

    val totalDosesCount: StateFlow<Int> = medicines.map { list ->
        list.size
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 4)

    val takenDosesCount: StateFlow<Int> = medicines.map { list ->
        list.count { it.todayStatus == DoseStatus.TAKEN }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 2)

    fun setTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun setScheduleSubView(showCalendarTimeline: Boolean) {
        _scheduleSubView.value = showCalendarTimeline
    }

    fun dismissBanner() {
        _isBannerVisible.value = false
    }

    fun openAddModal() {
        _isAddModalOpen.value = true
    }

    fun closeAddModal() {
        _isAddModalOpen.value = false
    }

    fun selectCalendarDay(day: Int) {
        _selectedCalendarDay.value = day
    }

    fun markTaken(medicine: Medicine) {
        viewModelScope.launch {
            repository.markDoseTaken(medicine)
            _snackbarMessage.value = "${medicine.name} marked as taken!"
        }
    }

    fun skipDose(medicine: Medicine) {
        viewModelScope.launch {
            repository.skipDose(medicine)
            _snackbarMessage.value = "${medicine.name} dose skipped for today."
        }
    }

    fun undoDose(medicine: Medicine) {
        viewModelScope.launch {
            repository.resetDose(medicine)
        }
    }

    fun addMedicine(
        name: String,
        dosage: String,
        time: String,
        instructions: String,
        timeSlot: String = "MORNING",
        iconType: String = "pill",
        frequency: String = "1x daily"
    ) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val newMed = Medicine(
                name = name.trim(),
                dosage = dosage.ifBlank { "500mg" }.trim(),
                instructions = instructions.ifBlank { "After Food" }.trim(),
                scheduledTime = time.ifBlank { "09:00 AM" }.trim(),
                timeSlot = timeSlot,
                iconType = iconType,
                frequency = frequency,
                todayStatus = DoseStatus.PENDING
            )
            repository.addMedicine(newMed)
            _snackbarMessage.value = "$name successfully added to schedule!"
            closeAddModal()
        }
    }

    fun deleteMedicine(medicine: Medicine) {
        viewModelScope.launch {
            repository.deleteMedicine(medicine)
            _snackbarMessage.value = "${medicine.name} removed from prescriptions."
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun toggleReminderSound(enabled: Boolean) {
        _userProfile.value = _userProfile.value.copy(reminderSoundEnabled = enabled)
    }

    fun toggleCaregiverSync(enabled: Boolean) {
        _userProfile.value = _userProfile.value.copy(caregiverNotificationSync = enabled)
    }

    fun updateProfile(name: String, caregiver: String) {
        _userProfile.value = _userProfile.value.copy(name = name, caregiverName = caregiver)
    }
}
