package com.example.room_navigation.domain.usecase

import com.example.room_navigation.domain.Result
import com.example.room_navigation.domain.model.Task
import com.example.room_navigation.domain.repository.TaskRepository  // phải là dòng này
import javax.inject.Inject

class AddTaskUseCase @Inject constructor(
    private val repository: TaskRepository
) {
    sealed class Result {
        object Success : Result()
        object EmptyTitle : Result()
        object TaskAlreadyExists : Result()
        data class Error(val message: String) : Result()
    }

    suspend operator fun invoke(title: String): Result {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return Result.EmptyTitle

        val count = repository.checkTaskExists(trimmed)
        if (count > 0) return Result.TaskAlreadyExists

        return when (val result = repository.insertTask(Task(title = trimmed, isDone = false))) {
            is com.example.room_navigation.domain.Result.Success -> Result.Success
            is com.example.room_navigation.domain.Result.Error -> Result.Error(result.message)
            else -> Result.Error("Lỗi không xác định")
        }
    }
}