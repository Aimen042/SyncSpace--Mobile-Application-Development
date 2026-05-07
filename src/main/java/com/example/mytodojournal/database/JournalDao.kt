package com.example.mytodojournal.database
import androidx.room.*
@Dao
interface JournalDao {
    @Insert
    suspend fun insertJournalEntry(entry: JournalEntry): Long
    @Update
    suspend fun updateJournalEntry(entry: JournalEntry)
    @Delete
    suspend fun deleteJournalEntry(entry: JournalEntry)
    @Query("SELECT * FROM journal_entries WHERE userId = :userId ORDER BY entryDate DESC")
    suspend fun getAllEntriesForUser(userId: Int): List<JournalEntry>
    @Query("SELECT * FROM journal_entries WHERE entryId = :entryId")
    suspend fun getEntryById(entryId: Int): JournalEntry?
    @Query("SELECT * FROM journal_entries WHERE userId = :userId AND moodTag = :mood")
    suspend fun getEntriesByMood(userId: Int, mood: String): List<JournalEntry>
}