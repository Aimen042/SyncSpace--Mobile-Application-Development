package com.example.mytodojournal.database
import androidx.room.*
@Dao
interface TaskDao {
    @Insert
    suspend fun insertTask(task: Task): Long
    @Update
    suspend fun updateTask(task: Task)
    @Delete
    suspend fun deleteTask(task: Task)
    @Query("SELECT * FROM tasks WHERE userId = :userId ORDER BY dueDate ASC")
    suspend fun getAllTasksForUser(userId: Int): List<Task>
    @Query("SELECT * FROM tasks WHERE userId = :userId AND isCompleted = 0 ORDER BY dueDate ASC")
    suspend fun getIncompleteTasks(userId: Int): List<Task>
    @Query("SELECT * FROM tasks WHERE userId = :userId AND isCompleted = 1")
    suspend fun getCompletedTasks(userId: Int): List<Task>
    @Query("SELECT * FROM tasks WHERE taskId = :taskId")
    suspend fun getTaskById(taskId: Int): Task?
    @Query("SELECT * FROM tasks WHERE userId = :userId AND category = :category")
    suspend fun getTasksByCategory(userId: Int, category: String): List<Task>
