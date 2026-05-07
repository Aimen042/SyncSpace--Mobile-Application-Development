package com.example.mytodojournal

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mytodojournal.adapters.JournalAdapter
import com.example.mytodojournal.database.AppDatabase
import com.example.mytodojournal.database.JournalEntry
import kotlinx.coroutines.launch

class JournalHomeActivity : AppCompatActivity(), JournalAdapter.OnJournalClickListener {

    private lateinit var journalRecyclerView: RecyclerView
    private lateinit var journalAdapter: JournalAdapter
    private lateinit var addJournalFab: Button
    private lateinit var database: AppDatabase
    private var userId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_journal_home)

        database = AppDatabase.getInstance(this)
        val prefs = getSharedPreferences("MyToDoPrefs", MODE_PRIVATE)
        userId = prefs.getInt("user_id", -1)

        journalRecyclerView = findViewById(R.id.journalRecyclerView)
        addJournalFab = findViewById(R.id.addJournalFab)

        journalRecyclerView.layoutManager = LinearLayoutManager(this)
        journalAdapter = JournalAdapter(emptyList(), this)
        journalRecyclerView.adapter = journalAdapter

        addJournalFab.setOnClickListener {
            startActivity(Intent(this, AddJournalEntryActivity::class.java))
        }

        loadJournalEntries()
    }

    private fun loadJournalEntries() {
        lifecycleScope.launch {
            val entries = database.journalDao().getAllEntriesForUser(userId)
            journalAdapter.updateEntries(entries)
        }
    }

    override fun onJournalClick(entry: JournalEntry) {
        val intent = Intent(this, AddJournalEntryActivity::class.java)
        intent.putExtra("entry_id", entry.entryId)
        startActivity(intent)
    }

    override fun onResume() {
        super.onResume()
        loadJournalEntries()
    }
}