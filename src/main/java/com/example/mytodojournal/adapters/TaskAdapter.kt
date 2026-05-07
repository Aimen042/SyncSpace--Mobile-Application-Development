package com.example.mytodojournal.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.mytodojournal.R
import com.example.mytodojournal.database.Task
import java.text.SimpleDateFormat
import java.util.*

class TaskAdapter(
    private var tasks: List<Task>,
    private val listener: OnTaskClickListener)
    : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {
    interface OnTaskClickListener {
        fun onTaskClick(task: Task)
        fun onTaskChecked(task: Task, isChecked: Boolean)
        fun onTaskDelete(task: Task)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.task_item, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]

        holder.taskTitle.text = task.title
        holder.taskDescription.text = task.description
        holder.taskCategory.text = task.category
        holder.taskPriority.text = task.priority
        holder.taskCheckbox.isChecked = task.isCompleted

        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        holder.taskDueDate.text = "Due: ${sdf.format(task.dueDate)}"

        holder.itemView.setOnClickListener {
            listener.onTaskClick(task)
        }

        holder.taskCheckbox.setOnCheckedChangeListener { _, isChecked ->
            listener.onTaskChecked(task, isChecked)
        }

        holder.deleteButton.setOnClickListener {
            listener.onTaskDelete(task)
        }
    }

    override fun getItemCount(): Int = tasks.size

    fun updateTasks(newTasks: List<Task>) {
        this.tasks = newTasks
        notifyDataSetChanged()
    }

    class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val taskCheckbox: CheckBox = itemView.findViewById(R.id.taskCheckbox)
        val taskTitle: TextView = itemView.findViewById(R.id.taskTitle)
        val taskDescription: TextView = itemView.findViewById(R.id.taskDescription)
        val taskCategory: TextView = itemView.findViewById(R.id.taskCategory)
        val taskPriority: TextView = itemView.findViewById(R.id.taskPriority)
        val taskDueDate: TextView = itemView.findViewById(R.id.taskDueDate)
        val deleteButton: Button = itemView.findViewById(R.id.deleteTaskButton)
    }
}