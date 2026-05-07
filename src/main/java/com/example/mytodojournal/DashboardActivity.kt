package com.example.mytodojournal

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.mytodojournal.database.AppDatabase
import com.example.mytodojournal.services.DailyMotivationWorker
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class DashboardActivity : AppCompatActivity() {

    private lateinit var welcomeText: TextView
    private lateinit var pendingTasksCount: TextView
    private lateinit var completedTasksCount: TextView
    private lateinit var btnGoToTasks: Button
    private lateinit var btnGoToJournal: Button
    private lateinit var btnGoToHabits: Button
    private lateinit var btnSettings: Button
    private lateinit var database: AppDatabase
    private var userId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        database = AppDatabase.getInstance(this)

        // Get logged in user
        val prefs = getSharedPreferences("MyToDoPrefs", MODE_PRIVATE)
        userId = prefs.getInt("user_id", -1)

        // Initialize views
        welcomeText = findViewById(R.id.welcomeText)
        pendingTasksCount = findViewById(R.id.pendingTasksCount)
        completedTasksCount = findViewById(R.id.completedTasksCount)
        btnGoToTasks = findViewById(R.id.btnGoToTasks)
        btnGoToJournal = findViewById(R.id.btnGoToJournal)
        btnGoToHabits = findViewById(R.id.btnGoToHabits)
        btnSettings = findViewById(R.id.btnSettings)

        // Schedule daily motivation service
        scheduleDailyMotivation()

        // Load dashboard data
        loadDashboardData()

        // Set button listeners
        btnGoToTasks.setOnClickListener {
            startActivity(Intent(this, TodoListActivity::class.java))
        }

        btnGoToJournal.setOnClickListener {
            startActivity(Intent(this, JournalHomeActivity::class.java))
        }

        btnGoToHabits.setOnClickListener {
            startActivity(Intent(this, HabitTrackerActivity::class.java))
        }

        btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    private fun loadDashboardData() {
        lifecycleScope.launch {
            val incompleteTasks = database.taskDao().getIncompleteTasks(userId)
            val completedTasks = database.taskDao().getCompletedTasks(userId)

            pendingTasksCount.text = "${incompleteTasks.size} Pending"
            completedTasksCount.text = "${completedTasks.size} Completed"
        }
    }

    private fun scheduleDailyMotivation() {
        val dailyWorkRequest = PeriodicWorkRequestBuilder<DailyMotivationWorker>(
            24, TimeUnit.HOURS
        ).build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "DailyMotivation",
            ExistingPeriodicWorkPolicy.KEEP,
            dailyWorkRequest
        )
    }

    override fun onResume() {
        super.onResume()
        loadDashboardData()
    }
}