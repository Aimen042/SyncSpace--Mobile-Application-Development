package com.example.mytodojournal.database
import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val taskId: Int = 0,
    val userId: Int,
    val title: String,
    val description: String,
    val category: String, // Work, Home, Health, Study, Custom
    val priority: String, // Low, Medium, High
    val dueDate: Long, // timestamp
    val isRecurring: Boolean,
    val recurrencePattern: String,
    var isCompleted: Boolean,
    val createdDate: Long
)