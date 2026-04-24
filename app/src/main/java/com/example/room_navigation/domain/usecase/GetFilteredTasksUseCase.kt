package com.example.room_navigation.domain.usecase

import com.example.room_navigation.domain.Result
import com.example.room_navigation.domain.model.Task
import com.example.room_navigation.domain.repository.TaskRepository  // phải là dòng này
import com.example.room_navigation.model.FilteredType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class GetFilteredTasksUseCase @Inject constructor(
    private val repository: TaskRepository
) {
    operator fun invoke(filter: Flow<FilteredType>): Flow<List<Task>> {
        return combine(repository.getAllTasks(), filter) { result, currentFilter ->
            val tasks = when (result) {
                is Result.Success -> result.data
                else -> emptyList()
            }
            when (currentFilter) {
                FilteredType.ALL  -> tasks
                FilteredType.DONE -> tasks.filter { it.isDone }
                FilteredType.TODO -> tasks.filter { !it.isDone }
            }
        }
    }
}