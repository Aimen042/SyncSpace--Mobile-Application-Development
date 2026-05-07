package com.example.mytodojournal

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mytodojournal.database.AppDatabase
import com.example.mytodojournal.database.JournalEntry
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class AddJournalEntryActivity : AppCompatActivity() {

    private lateinit var journalScreenTitle: TextView
    private lateinit var journalTitleInput: TextInputEditText
    private lateinit var journalContentInput: TextInputEditText
    private lateinit var moodSpinner: Spinner
    private lateinit var activityTagsInput: TextInputEditText
    private lateinit var saveJournalButton: Button
    private lateinit var cancelJournalButton: Button

    private lateinit var database: AppDatabase
    private var userId: Int = -1
    private var editEntryId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_journal_entry)

        database = AppDatabase.getInstance(this)
        val prefs = getSharedPreferences("MyToDoPrefs", MODE_PRIVATE)
        userId = prefs.getInt("user_id", -1)

        // Initialize views
        journalScreenTitle = findViewById(R.id.journalScreenTitle)
        journalTitleInput = findViewById(R.id.journalTitleInput)
        journalContentInput = findViewById(R.id.journalContentInput)
        moodSpinner = findViewById(R.id.moodSpinner)
        activityTagsInput = findViewById(R.id.activityTagsInput)
        saveJournalButton = findViewById(R.id.saveJournalButton)
        cancelJournalButton = findViewById(R.id.cancelJournalButton)

        // Setup mood spinner
        val moods = arrayOf("Happy", "Sad", "Excited", "Anxious", "Neutral")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, moods)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        moodSpinner.adapter = adapter

        // Check if editing
        editEntryId = intent.getIntExtra("entry_id", -1)
        if (editEntryId != -1) {
            journalScreenTitle.text = "Edit Journal Entry"
            loadJournalData()
        }

        saveJournalButton.setOnClickListener {
            saveJournalEntry()
        }

        cancelJournalButton.setOnClickListener {
            finish()
        }
    }

    private fun saveJournalEntry() {
        val title = journalTitleInput.text.toString().trim()
        val content = journalContentInput.text.toString().trim()
        val mood = moodSpinner.selectedItem.toString()
        val activityTags = activityTagsInput.text.toString().trim()

        if (title.isEmpty() || content.isEmpty()) {
            Toast.makeText(this, "Please fill title and content", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            if (editEntryId == -1) {
                // Create new entry
                val newEntry = JournalEntry(
                    userId = userId,
                    title = title,
                    content = content,
                    moodTag = mood,
                    activityTags = activityTags,
                    voiceNotePath = null,
                    entryDate = System.currentTimeMillis(),
                    createdDate = System.currentTimeMillis()
                )
                database.journalDao().insertJournalEntry(newEntry)
            } else {
                // Update existing entry
                val entry = database.journalDao().getEntryById(editEntryId)
                entry?.let {
                    val updatedEntry = it.copy(
                        title = title,
                        content = content,
                        moodTag = mood,
                        activityTags = activityTags
                    )
                    database.journalDao().updateJournalEntry(updatedEntry)
                }
            }

            Toast.makeText(this@AddJournalEntryActivity, "Entry saved!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun loadJournalData() {
        lifecycleScope.launch {
            val entry = database.journalDao().getEntryById(editEntryId)

            entry?.let {
                journalTitleInput.setText(it.title)
                journalContentInput.setText(it.content)
                activityTagsInput.setText(it.activityTags)

                // Set mood
                val moods = arrayOf("Happy", "Sad", "Excited", "Anxious", "Neutral")
                val moodIndex = moods.indexOf(it.moodTag)
                if (moodIndex != -1) {
                    moodSpinner.setSelection(moodIndex)
                }
            }
        }
    }
}
