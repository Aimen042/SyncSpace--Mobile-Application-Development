package com.example.mytodojournal

import android.os.Bundle
import android.widget.CheckBox
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class HabitTrackerActivity : AppCompatActivity() {

    private lateinit var habit1Checkbox: CheckBox
    private lateinit var habit2Checkbox: CheckBox
    private lateinit var habit3Checkbox: CheckBox

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_habit_tracker)

        habit1Checkbox = findViewById(R.id.habit1Checkbox)
        habit2Checkbox = findViewById(R.id.habit2Checkbox)
        habit3Checkbox = findViewById(R.id.habit3Checkbox)

        habit1Checkbox.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                Toast.makeText(this, "Great! Keep drinking water 💧", Toast.LENGTH_SHORT).show()
            }
        }

        habit2Checkbox.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                Toast.makeText(this, "Awesome! Learning is growing 📚", Toast.LENGTH_SHORT).show()
            }
        }

        habit3Checkbox.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                Toast.makeText(this, "Perfect! Stay active 🏃", Toast.LENGTH_SHORT).show()
            }
        }
    }
}