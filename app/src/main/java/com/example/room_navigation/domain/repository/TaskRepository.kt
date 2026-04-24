package com.example.room_navigation.domain.repository

import com.example.room_navigation.domain.Result
import com.example.room_navigation.domain.model.Task
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun getAllTasks(): Flow<Result<List<Task>>>
    suspend fun insertTask(task: Task): Result<Unit>
    suspend fun updateTask(task: Task): Result<Unit>
    suspend fun deleteTask(task: Task): Result<Unit>
    suspend fun deleteDoneTask(): Result<Unit>
    suspend fun clearAll(): Result<Unit>
    suspend fun checkTaskExists(title: String): Int
    suspend fun fetchTodosFromApi(): Result<List<Task>>

    suspend fun getTaskById(id: Int): Task?
}