package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_records")
data class DailyRecord(
    @PrimaryKey val dayNumber: Int, // 1 to 60
    val timestamp: Long,
    val task1Checked: Boolean,
    val task2Checked: Boolean,
    val task3Checked: Boolean,
    val task4Checked: Boolean,
    val task5Checked: Boolean,
    val task6Checked: Boolean,
    val task7Checked: Boolean,
    val completionRatio: Float,
    val isCompleted: Boolean
)
