package com.example.mytodojournal

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat

class SettingsActivity : AppCompatActivity() {

    private lateinit var logoutButton: Button
    private lateinit var notificationSwitch: SwitchCompat
    private lateinit var dailyMotivationSwitch: SwitchCompat

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        logoutButton = findViewById(R.id.logoutButton)
        notificationSwitch = findViewById(R.id.notificationSwitch)
        dailyMotivationSwitch = findViewById(R.id.dailyMotivationSwitch)

        logoutButton.setOnClickListener {
            // Clear user session
            val prefs = getSharedPreferences("MyToDoPrefs", MODE_PRIVATE)
            prefs.edit().clear().apply()

            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()

            // Navigate to login
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        notificationSwitch.setOnCheckedChangeListener { _, isChecked ->
            Toast.makeText(this, if (isChecked) "Notifications enabled" else "Notifications disabled", Toast.LENGTH_SHORT).show()
        }

        dailyMotivationSwitch.setOnCheckedChangeListener { _, isChecked ->
            Toast.makeText(this, if (isChecked) "Daily motivation enabled" else "Daily motivation disabled", Toast.LENGTH_SHORT).show()
        }
    }
}
