package com.example.room_navigation.model

import com.example.room_navigation.domain.model.Task


sealed class TodoEvent {
    data class OnTaskTitleChange(val value: String) : TodoEvent()
    object OnAddTask : TodoEvent()
    data class OnToggleTask(val task: Task) : TodoEvent()
    data class OnDeleteTask(val task: Task) : TodoEvent()
    data class OnFilteredChange(val filter: FilteredType) : TodoEvent()
    object OnDeleteDoneTask : TodoEvent()
    object OnClearAllTask : TodoEvent()
    object OnClearInput : TodoEvent()
    data class OnSelectedTask(val task: Task) : TodoEvent()

    object OnFetchFromApi: TodoEvent()

    object OnLogout: TodoEvent()
}