package com.example.mytodojournal.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.mytodojournal.R
import com.example.mytodojournal.database.JournalEntry
import java.text.SimpleDateFormat
import java.util.*

class JournalAdapter(
    private var entries: List<JournalEntry>,
    private val listener: OnJournalClickListener
) : RecyclerView.Adapter<JournalAdapter.JournalViewHolder>() {

    interface OnJournalClickListener {
        fun onJournalClick(entry: JournalEntry)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JournalViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.journal_item, parent, false)
        return JournalViewHolder(view)
    }

    override fun onBindViewHolder(holder: JournalViewHolder, position: Int) {
        val entry = entries[position]

        holder.journalTitle.text = entry.title
        holder.journalContent.text = entry.content

        // Display mood with emoji
        val moodEmoji = when (entry.moodTag) {
            "Happy" -> "😊"
            "Sad" -> "😢"
            "Excited" -> "🤩"
            "Anxious" -> "😰"
            "Neutral" -> "😐"
            else -> "😊"
        }
        holder.journalMood.text = "$moodEmoji ${entry.moodTag}"

        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        holder.journalDate.text = sdf.format(entry.entryDate)

        holder.itemView.setOnClickListener {
            listener.onJournalClick(entry)
        }
    }

    override fun getItemCount(): Int = entries.size

    fun updateEntries(newEntries: List<JournalEntry>) {
        this.entries = newEntries
        notifyDataSetChanged()
    }

    class JournalViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val journalTitle: TextView = itemView.findViewById(R.id.journalTitle)
        val journalContent: TextView = itemView.findViewById(R.id.journalContent)
        val journalMood: TextView = itemView.findViewById(R.id.journalMood)
        val journalDate: TextView = itemView.findViewById(R.id.journalDate)
    }
}