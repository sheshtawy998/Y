package com.example.data

import kotlinx.coroutines.flow.Flow

class RecordRepository(private val recordDao: RecordDao) {
    val allRecords: Flow<List<DailyRecord>> = recordDao.getAllRecords()
    val appStateFlow: Flow<AppState?> = recordDao.getAppStateFlow()

    suspend fun getAppState(): AppState? = recordDao.getAppState()

    suspend fun saveAppState(appState: AppState) {
        recordDao.insertAppState(appState)
    }

    suspend fun insertRecord(record: DailyRecord) {
        recordDao.insertRecord(record)
    }

    suspend fun clearAllRecords() {
        recordDao.clearAllRecords()
        recordDao.resetAppState()
    }
}
