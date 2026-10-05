package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.DoseHistory
import kotlinx.coroutines.flow.Flow

@Dao
interface DoseHistoryDao {
    @Query("SELECT * FROM dose_history ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<DoseHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(history: DoseHistory): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(historyList: List<DoseHistory>)

    @Query("DELETE FROM dose_history")
    suspend fun clearAll()
}
