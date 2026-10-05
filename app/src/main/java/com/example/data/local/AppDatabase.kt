package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.DoseHistory
import com.example.data.model.DoseStatus
import com.example.data.model.HistoryStatus
import com.example.data.model.Medicine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [Medicine::class, DoseHistory::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun medicineDao(): MedicineDao
    abstract fun doseHistoryDao(): DoseHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "medireminder_database"
                )
                    .addCallback(DatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateInitialData(database.medicineDao(), database.doseHistoryDao())
                    }
                }
            }
        }

        suspend fun populateInitialData(medicineDao: MedicineDao, historyDao: DoseHistoryDao) {
            val initialMedicines = listOf(
                Medicine(
                    id = 1,
                    name = "Paracetamol",
                    dosage = "500mg",
                    instructions = "After Food",
                    scheduledTime = "08:00 AM",
                    timeSlot = "MORNING",
                    iconType = "pill",
                    frequency = "2x daily",
                    todayStatus = DoseStatus.PENDING,
                    notes = "Take with water after light breakfast."
                ),
                Medicine(
                    id = 2,
                    name = "Vitamin D3",
                    dosage = "1000 IU",
                    instructions = "With Breakfast",
                    scheduledTime = "01:00 PM",
                    timeSlot = "AFTERNOON",
                    iconType = "sunny",
                    frequency = "1x daily",
                    todayStatus = DoseStatus.PENDING,
                    notes = "Take with milk or fatty meal for better absorption."
                ),
                Medicine(
                    id = 3,
                    name = "Magnesium Glycinate",
                    dosage = "200mg",
                    instructions = "1 Tablet • Before Bed",
                    scheduledTime = "08:00 PM",
                    timeSlot = "EVENING",
                    iconType = "moon",
                    frequency = "1x daily",
                    todayStatus = DoseStatus.PENDING,
                    notes = "Supports relaxation and sleep."
                ),
                Medicine(
                    id = 4,
                    name = "Aspirin",
                    dosage = "81mg",
                    instructions = "1 Tablet • With Water",
                    scheduledTime = "09:00 PM",
                    timeSlot = "NIGHT",
                    iconType = "pill",
                    frequency = "1x daily",
                    todayStatus = DoseStatus.TAKEN,
                    notes = "Cardiovascular prevention."
                )
            )
            medicineDao.insertAll(initialMedicines)

            val now = System.currentTimeMillis()
            val oneDayAgo = now - 24 * 60 * 60 * 1000L
            val twoDaysAgo = now - 48 * 60 * 60 * 1000L

            val initialHistory = listOf(
                DoseHistory(
                    id = 1,
                    medicineId = 4,
                    medicineName = "Aspirin 81mg",
                    dosage = "81mg",
                    timestamp = oneDayAgo + 9 * 3600 * 1000L,
                    formattedTime = "Yesterday, 09:00 AM",
                    status = HistoryStatus.TAKEN
                ),
                DoseHistory(
                    id = 2,
                    medicineId = 5,
                    medicineName = "Metformin 500mg",
                    dosage = "500mg",
                    timestamp = oneDayAgo + 14 * 3600 * 1000L,
                    formattedTime = "Yesterday, 02:00 PM",
                    status = HistoryStatus.MISSED
                ),
                DoseHistory(
                    id = 3,
                    medicineId = 1,
                    medicineName = "Paracetamol 500mg",
                    dosage = "500mg",
                    timestamp = twoDaysAgo + 8 * 3600 * 1000L,
                    formattedTime = "Oct 22, 08:00 AM",
                    status = HistoryStatus.TAKEN
                )
            )
            historyDao.insertAll(initialHistory)
        }
    }
}
