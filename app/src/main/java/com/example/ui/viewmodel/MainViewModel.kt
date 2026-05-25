package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppState
import com.example.data.DailyRecord
import com.example.data.RecordRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(private val repository: RecordRepository) : ViewModel() {

    val appState: StateFlow<AppState?> = repository.appStateFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val allRecords: StateFlow<List<DailyRecord>> = repository.allRecords
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            val state = repository.getAppState()
            if (state == null) {
                repository.saveAppState(AppState())
            }
        }
    }

    fun toggleTask(taskNumber: Int, checked: Boolean) {
        val currentState = appState.value ?: return
        viewModelScope.launch {
            val updatedState = when (taskNumber) {
                1 -> currentState.copy(task1Checked = checked)
                2 -> currentState.copy(task2Checked = checked)
                3 -> currentState.copy(task3Checked = checked)
                4 -> currentState.copy(task4Checked = checked)
                5 -> currentState.copy(task5Checked = checked)
                6 -> currentState.copy(task6Checked = checked)
                7 -> currentState.copy(task7Checked = checked)
                else -> currentState
            }
            repository.saveAppState(updatedState)
        }
    }

    fun endDay(onAllCompleted: () -> Unit, onDayEnded: () -> Unit) {
        val currentState = appState.value ?: return
        viewModelScope.launch {
            val checkedCount = listOf(
                currentState.task1Checked,
                currentState.task2Checked,
                currentState.task3Checked,
                currentState.task4Checked,
                currentState.task5Checked,
                currentState.task6Checked,
                currentState.task7Checked
            ).count { it }

            val completionRatio = checkedCount / 7F
            val isCompleted = checkedCount == 7

            val record = DailyRecord(
                dayNumber = currentState.currentDayNumber,
                timestamp = System.currentTimeMillis(),
                task1Checked = currentState.task1Checked,
                task2Checked = currentState.task2Checked,
                task3Checked = currentState.task3Checked,
                task4Checked = currentState.task4Checked,
                task5Checked = currentState.task5Checked,
                task6Checked = currentState.task6Checked,
                task7Checked = currentState.task7Checked,
                completionRatio = completionRatio,
                isCompleted = isCompleted
            )
            repository.insertRecord(record)

            val newStreakCount = if (isCompleted) currentState.streakCount + 1 else 0
            val newBestStreak = maxOf(currentState.bestStreak, newStreakCount)
            val newCompletedCount = if (isCompleted) currentState.completedDaysCount + 1 else currentState.completedDaysCount
            val nextDay = currentState.currentDayNumber + 1

            val nextState = AppState(
                currentDayNumber = nextDay,
                task1Checked = false,
                task2Checked = false,
                task3Checked = false,
                task4Checked = false,
                task5Checked = false,
                task6Checked = false,
                task7Checked = false,
                streakCount = newStreakCount,
                bestStreak = newBestStreak,
                completedDaysCount = newCompletedCount
            )
            repository.saveAppState(nextState)

            if (isCompleted) {
                onAllCompleted()
            }
            onDayEnded()
        }
    }

    fun resetProgram() {
        viewModelScope.launch {
            repository.clearAllRecords()
        }
    }
}

class MainViewModelFactory(private val repository: RecordRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
