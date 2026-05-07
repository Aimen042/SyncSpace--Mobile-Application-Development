package com.example.mytodojournal.database
import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName = "habit_logs")
data class HabitLog(
    @PrimaryKey(autoGenerate = true)
    val logId: Int = 0,
    val habitId: Int,
    val completedDate: Long,
    val notes: String?
)