package com.example.mytodojournal

import android.app.AlarmManager
import android.app.DatePickerDialog
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mytodojournal.database.AppDatabase
import com.example.mytodojournal.database.Task
import com.example.mytodojournal.receivers.AlarmReceiver
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class AddEditTaskActivity : AppCompatActivity() {

    private lateinit var taskTitleInput: TextInputEditText
    private lateinit var taskDescriptionInput: TextInputEditText
    private lateinit var categorySpinner: Spinner
    private lateinit var priorityRadioGroup: RadioGroup
    private lateinit var selectDateButton: Button
    private lateinit var recurringCheckbox: CheckBox
    private lateinit var saveTaskButton: Button
    private lateinit var cancelButton: Button
    private lateinit var screenTitle: TextView

    private lateinit var database: AppDatabase
    private var userId: Int = -1
    private var selectedDueDate: Long = 0
    private var editTaskId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_task)

        database = AppDatabase.getInstance(this)
        val prefs = getSharedPreferences("MyToDoPrefs", MODE_PRIVATE)
        userId = prefs.getInt("user_id", -1)

        // Initialize views
        screenTitle = findViewById(R.id.screenTitle)
        taskTitleInput = findViewById(R.id.taskTitleInput)
        taskDescriptionInput = findViewById(R.id.taskDescriptionInput)
        categorySpinner = findViewById(R.id.categorySpinner)
        priorityRadioGroup = findViewById(R.id.priorityRadioGroup)
        selectDateButton = findViewById(R.id.selectDateButton)
        recurringCheckbox = findViewById(R.id.recurringCheckbox)
        saveTaskButton = findViewById(R.id.saveTaskButton)
        cancelButton = findViewById(R.id.cancelButton)

        // Setup category spinner
        val categories = arrayOf("Work", "Home", "Health", "Study", "Custom")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        categorySpinner.adapter = adapter

        // Check if editing existing task
        editTaskId = intent.getIntExtra("task_id", -1)
        if (editTaskId != -1) {
            screenTitle.text = "Edit Task"
            loadTaskData()
        }

        // Date picker
        selectDateButton.setOnClickListener {
            showDatePicker()
        }

        // Save button
        saveTaskButton.setOnClickListener {
            saveTask()
        }

        // Cancel button
        cancelButton.setOnClickListener {
            finish()
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()

        val datePickerDialog = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                calendar.set(year, month, dayOfMonth)
                selectedDueDate = calendar.timeInMillis

                val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                selectDateButton.text = sdf.format(calendar.time)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        datePickerDialog.datePicker.minDate = System.currentTimeMillis()
        datePickerDialog.show()
    }

    private fun saveTask() {
        val title = taskTitleInput.text.toString().trim()
        val description = taskDescriptionInput.text.toString().trim()
        val category = categorySpinner.selectedItem.toString()

        // Get selected priority
        val selectedPriorityId = priorityRadioGroup.checkedRadioButtonId
        val selectedPriorityButton = findViewById<RadioButton>(selectedPriorityId)
        val priority = selectedPriorityButton.text.toString()

        val isRecurring = recurringCheckbox.isChecked

        // Validation
        if (title.isEmpty()) {
            Toast.makeText(this, "Please enter task title", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedDueDate == 0L) {
            Toast.makeText(this, "Please select due date", Toast.LENGTH_SHORT).show()
            return
        }

        // Save in coroutine
        lifecycleScope.launch {
            if (editTaskId == -1) {
                // Create new task
                val newTask = Task(
                    userId = userId,
                    title = title,
                    description = description,
                    category = category,
                    priority = priority,
                    dueDate = selectedDueDate,
                    isRecurring = isRecurring,
                    recurrencePattern = if (isRecurring) "daily" else "",
                    isCompleted = false,
                    createdDate = System.currentTimeMillis()
                )

                val taskId = database.taskDao().insertTask(newTask)

                // Schedule reminder notification
                scheduleTaskReminder(taskId.toInt(), title, description, selectedDueDate)

            } else {
                // Update existing task
                val task = database.taskDao().getTaskById(editTaskId)
                task?.let {
                    val updatedTask = it.copy(
                        title = title,
                        description = description,
                        category = category,
                        priority = priority,
                        dueDate = selectedDueDate,
                        isRecurring = isRecurring
                    )
                    database.taskDao().updateTask(updatedTask)

                    // Reschedule reminder
                    scheduleTaskReminder(editTaskId, title, description, selectedDueDate)
                }
            }

            Toast.makeText(this@AddEditTaskActivity, "Task saved successfully!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun scheduleTaskReminder(taskId: Int, title: String, description: String, dueDate: Long) {
        // Schedule notification 1 hour before due date
        val reminderTime = dueDate - (60 * 60 * 1000) // 1 hour before

        if (reminderTime <= System.currentTimeMillis()) {
            return // Don't schedule past reminders
        }

        val intent = Intent(this, AlarmReceiver::class.java).apply {
            putExtra("task_title", title)
            putExtra("task_description", description)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            this,
            taskId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.setExact(AlarmManager.RTC_WAKEUP, reminderTime, pendingIntent)
    }

    private fun loadTaskData() {
        lifecycleScope.launch {
            val task = database.taskDao().getTaskById(editTaskId)

            task?.let {
                taskTitleInput.setText(it.title)
                taskDescriptionInput.setText(it.description)

                // Set category
                val categories = arrayOf("Work", "Home", "Health", "Study", "Custom")
                val categoryIndex = categories.indexOf(it.category)
                if (categoryIndex != -1) {
                    categorySpinner.setSelection(categoryIndex)
                }

                // Set priority
                when (it.priority) {
                    "Low" -> priorityRadioGroup.check(R.id.lowPriority)
                    "High" -> priorityRadioGroup.check(R.id.highPriority)
                    else -> priorityRadioGroup.check(R.id.mediumPriority)
                }

                // Set due date
                selectedDueDate = it.dueDate
                val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                selectDateButton.text = sdf.format(it.dueDate)

                recurringCheckbox.isChecked = it.isRecurring
            }
        }
    }
}