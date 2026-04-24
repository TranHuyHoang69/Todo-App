package com.example.room_navigation.domain.usecase

import com.example.room_navigation.domain.Result
import com.example.room_navigation.domain.model.Task
import com.example.room_navigation.domain.repository.TaskRepository  // phải là dòng này
import javax.inject.Inject

class ToggleTaskUseCase @Inject constructor(
    private val repository: TaskRepository
) {
    suspend operator fun invoke(task: Task): Result<Unit> {
        return repository.updateTask(task.copy(isDone = !task.isDone))
    }
}