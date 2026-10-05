package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class DoseStatus {
    PENDING,
    TAKEN,
    SKIPPED
}

@Entity(tableName = "medicines")
data class Medicine(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val dosage: String,
    val instructions: String,
    val scheduledTime: String, // e.g. "08:00 AM", "01:00 PM"
    val timeSlot: String, // "MORNING", "AFTERNOON", "EVENING", "NIGHT"
    val iconType: String = "pill", // "pill", "sunny", "capsule", "drop"
    val frequency: String = "1x daily",
    val todayStatus: DoseStatus = DoseStatus.PENDING,
    val isActive: Boolean = true,
    val notes: String = ""
)
