package com.example.mytodojournal.database
import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName = "journal_entries")
data class JournalEntry(
    @PrimaryKey(autoGenerate = true)
    val entryId: Int = 0,
    val userId: Int,
    val title: String,
    val content: String,
    val moodTag: String, // Happy, Sad, Neutral, Excited, Anxious
    val activityTags: String, // comma-separated
    val voiceNotePath: String?,
    val entryDate: Long,
    val createdDate: Long
)