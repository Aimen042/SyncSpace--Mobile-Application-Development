package com.example.mytodojournal

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mytodojournal.adapters.TaskAdapter
import com.example.mytodojournal.database.AppDatabase
import com.example.mytodojournal.database.Task
import kotlinx.coroutines.launch

class TodoListActivity : AppCompatActivity(), TaskAdapter.OnTaskClickListener {

    private lateinit var tasksRecyclerView: RecyclerView
    private lateinit var taskAdapter: TaskAdapter
    private lateinit var addTaskFab: Button
    private lateinit var database: AppDatabase
    private var userId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_todo_list)

        database = AppDatabase.getInstance(this)
        val prefs = getSharedPreferences("MyToDoPrefs", MODE_PRIVATE)
        userId = prefs.getInt("user_id", -1)

        tasksRecyclerView = findViewById(R.id.tasksRecyclerView)
        addTaskFab = findViewById(R.id.addTaskFab)

        tasksRecyclerView.layoutManager = LinearLayoutManager(this)
        taskAdapter = TaskAdapter(emptyList(), this)
        tasksRecyclerView.adapter = taskAdapter

        addTaskFab.setOnClickListener {
            startActivity(Intent(this, AddEditTaskActivity::class.java))
        }

        loadTasks()
    }

    private fun loadTasks() {
        lifecycleScope.launch {
            val tasks = database.taskDao().getAllTasksForUser(userId)
            taskAdapter.updateTasks(tasks)
        }
    }

    override fun onTaskClick(task: Task) {
        val intent = Intent(this, AddEditTaskActivity::class.java)
        intent.putExtra("task_id", task.taskId)
        startActivity(intent)
    }

    override fun onTaskChecked(task: Task, isChecked: Boolean) {
        lifecycleScope.launch {
            task.isCompleted = isChecked
            database.taskDao().updateTask(task)
        }
    }

    override fun onTaskDelete(task: Task) {
        lifecycleScope.launch {
            database.taskDao().deleteTask(task)
            loadTasks()
        }
    }

    override fun onResume() {
        super.onResume()
        loadTasks()
    }
}



