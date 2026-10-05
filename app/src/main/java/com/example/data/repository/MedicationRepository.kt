package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.DoseHistoryDao
import com.example.data.local.MedicineDao
import com.example.data.model.DoseHistory
import com.example.data.model.DoseStatus
import com.example.data.model.HistoryStatus
import com.example.data.model.Medicine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MedicationRepository(
    private val medicineDao: MedicineDao,
    private val doseHistoryDao: DoseHistoryDao
) {
    val allMedicines: Flow<List<Medicine>> = medicineDao.getAllMedicines()
    val activeMedicines: Flow<List<Medicine>> = medicineDao.getActiveMedicines()
    val allHistory: Flow<List<DoseHistory>> = doseHistoryDao.getAllHistory()

    val totalDosesCount: Flow<Int> = medicineDao.getTotalDosesCount()
    val takenDosesCount: Flow<Int> = medicineDao.getTakenDosesCount()

    suspend fun ensureInitialData() {
        val existing = medicineDao.getAllMedicines().first()
        if (existing.isEmpty()) {
            AppDatabase.populateInitialData(medicineDao, doseHistoryDao)
        }
    }

    suspend fun markDoseTaken(medicine: Medicine) {
        medicineDao.updateDoseStatus(medicine.id, DoseStatus.TAKEN)
        val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
        val currentTime = timeFormat.format(Date())
        doseHistoryDao.insert(
            DoseHistory(
                medicineId = medicine.id,
                medicineName = "${medicine.name} ${medicine.dosage}",
                dosage = medicine.dosage,
                timestamp = System.currentTimeMillis(),
                formattedTime = "Today, $currentTime",
                status = HistoryStatus.TAKEN
            )
        )
    }

    suspend fun skipDose(medicine: Medicine) {
        medicineDao.updateDoseStatus(medicine.id, DoseStatus.SKIPPED)
        val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
        val currentTime = timeFormat.format(Date())
        doseHistoryDao.insert(
            DoseHistory(
                medicineId = medicine.id,
                medicineName = "${medicine.name} ${medicine.dosage}",
                dosage = medicine.dosage,
                timestamp = System.currentTimeMillis(),
                formattedTime = "Today, $currentTime",
                status = HistoryStatus.SKIPPED
            )
        )
    }

    suspend fun resetDose(medicine: Medicine) {
        medicineDao.updateDoseStatus(medicine.id, DoseStatus.PENDING)
    }

    suspend fun addMedicine(medicine: Medicine): Long {
        return medicineDao.insertMedicine(medicine)
    }

    suspend fun updateMedicine(medicine: Medicine) {
        medicineDao.updateMedicine(medicine)
    }

    suspend fun deleteMedicine(medicine: Medicine) {
        medicineDao.deleteMedicine(medicine)
    }

    suspend fun clearHistory() {
        doseHistoryDao.clearAll()
    }
}
