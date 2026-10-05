package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class HistoryStatus {
    TAKEN,
    MISSED,
    SKIPPED
}

@Entity(tableName = "dose_history")
data class DoseHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val medicineId: Long,
    val medicineName: String,
    val dosage: String,
    val timestamp: Long,
    val formattedTime: String, // e.g. "Yesterday, 09:00 AM", "Oct 22, 08:00 AM"
    val status: HistoryStatus
)
