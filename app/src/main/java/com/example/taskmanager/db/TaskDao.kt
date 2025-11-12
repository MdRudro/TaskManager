package com.example.appsqlite.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface TaskDao {

    @Insert
    fun addTask(task: Task)

    @Update
    fun updateTask(task: Task)

    @Delete
    fun deleteTask(task: Task)

    @Query("SELECT * FROM Task ORDER BY id DESC")
    fun getAllTasks(): List<Task>

    @Query("SELECT * FROM Task WHERE title LIKE '%' || :searchQuery || '%'")
    fun searchTasks(searchQuery: String): List<Task>
}