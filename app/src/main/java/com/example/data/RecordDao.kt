package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RecordDao {
    @Query("SELECT * FROM daily_records ORDER BY dayNumber ASC")
    fun getAllRecords(): Flow<List<DailyRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: DailyRecord)

    @Query("SELECT * FROM app_state WHERE id = 1 LIMIT 1")
    fun getAppStateFlow(): Flow<AppState?>

    @Query("SELECT * FROM app_state WHERE id = 1 LIMIT 1")
    suspend fun getAppState(): AppState?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppState(appState: AppState)

    @Query("DELETE FROM daily_records")
    suspend fun clearAllRecords()
    
    @Query("UPDATE app_state SET currentDayNumber = 1, task1Checked = 0, task2Checked = 0, task3Checked = 0, task4Checked = 0, task5Checked = 0, task6Checked = 0, task7Checked = 0, streakCount = 0, bestStreak = 0, completedDaysCount = 0 WHERE id = 1")
    suspend fun resetAppState()
}
