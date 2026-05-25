package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_state")
data class AppState(
    @PrimaryKey val id: Int = 1, // Single row entry (static id = 1)
    val currentDayNumber: Int = 1, // 1 to 60
    val task1Checked: Boolean = false,
    val task2Checked: Boolean = false,
    val task3Checked: Boolean = false,
    val task4Checked: Boolean = false,
    val task5Checked: Boolean = false,
    val task6Checked: Boolean = false,
    val task7Checked: Boolean = false,
    val streakCount: Int = 0,
    val bestStreak: Int = 0,
    val completedDaysCount: Int = 0
)
