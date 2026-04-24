package com.example.room_navigation.model

import com.example.room_navigation.data.local.TaskEntity


data class TodoUiState(
    val tasks: List<TaskEntity> = listOf(
        TaskEntity(1,"Kotlin"),
        TaskEntity(2,"Android"),
        TaskEntity(3,"ViewModel")
    ),
    val taskTitle: String = "",
    val errorMessage: String = "",
    val filter: FilteredType = FilteredType.ALL,
    val selectedTask: TaskEntity? = null,

    //API
    val isLoading: Boolean = false,
    val apiError: String = ""
){
    val filteredTasks: List<TaskEntity>
        get() = when(filter){
            FilteredType.ALL -> tasks
            FilteredType.DONE -> tasks.filter { it.isDone }
            FilteredType.TODO -> tasks.filter { !it.isDone }
        }
    val emptyMessage: String get() = when(filter){
        FilteredType.ALL -> "Chưa có công việc nào"
        FilteredType.DONE -> "Không có công việc nào hoàn thành"
        FilteredType.TODO -> "Không có công việc nào chưa hoàn thành"
    }

    val totalCount: Int get() = tasks.size

    val doneCount: Int get() = tasks.count { it.isDone }

    val todoCount: Int get() = tasks.count {!it.isDone}
}

