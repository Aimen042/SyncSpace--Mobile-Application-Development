package com.example.mytodojournal.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true)
    val userId: Int = 0,
    val username: String,
    val email: String,
    val passwordHash: String,
    val pinCode: String,
    val themePreference: String,
    val createdDate: Long
)