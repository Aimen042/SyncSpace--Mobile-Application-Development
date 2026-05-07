package com.example.mytodojournal.database
import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true)
    val habitId: Int = 0,
    val userId: Int,
    val habitName: String,
    val targetFrequency: String,
    val createdDate: Long
)