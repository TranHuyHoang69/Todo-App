package com.example.room_navigation.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.room_navigation.data.local.UserPreferences
import com.example.room_navigation.domain.Result
import com.example.room_navigation.domain.model.Task
import com.example.room_navigation.domain.repository.AuthRepository
import com.example.room_navigation.domain.repository.TaskRepository
import com.example.room_navigation.domain.usecase.AddTaskUseCase
import com.example.room_navigation.domain.usecase.DeleteTaskUseCase
import com.example.room_navigation.domain.usecase.GetFilteredTasksUseCase
import com.example.room_navigation.domain.usecase.ScheduleCleanWorkerUseCase
import com.example.room_navigation.domain.usecase.SyncTasksUseCase
import com.example.room_navigation.domain.usecase.ToggleTaskUseCase
import com.example.room_navigation.model.FilteredType
import com.example.room_navigation.model.TodoEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.collections.emptyList

@HiltViewModel
class TodoViewModel @Inject constructor(
    private val addTaskUseCase: AddTaskUseCase,
    private val getFilteredTasksUseCase: GetFilteredTasksUseCase,
    private val toggleTaskUseCase: ToggleTaskUseCase,
    private val deleteTaskUseCase: DeleteTaskUseCase,
    private val repository: TaskRepository,  // dùng interface từ domain
    private val userPreferences: UserPreferences,
    private val scheduleCleanWorkerUseCase: ScheduleCleanWorkerUseCase,
    private val syncTasksUseCase: SyncTasksUseCase,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _filter = MutableStateFlow(FilteredType.ALL)
    private val _taskTitle = MutableStateFlow("")
    private val _errorMessage = MutableStateFlow("")
    private val _selectedTask = MutableStateFlow<Task?>(null)
    private val _isLoading = MutableStateFlow(false)
    private val _globalError = MutableStateFlow("")
    private val _detailTask = MutableStateFlow<Task?>(null)

    init {
        scheduleCleanWorkerUseCase()
        //đọc filter khi khởi động
        viewModelScope.launch {
            userPreferences.filterFlow.collect {savedFilter ->
                _filter.value = savedFilter
            }
        }
        viewModelScope.launch {
            authRepository.observeAuthState().collect { user ->
                if (user != null){
                    syncFormCloud()
                }
            }
        }
    }

    private fun syncFormCloud(){
        val userId = authRepository.currentUser?.uid ?: return
        viewModelScope.launch {
            syncTasksUseCase.syncFromCloud(userId)
        }
    }

    val filteredTasks: StateFlow<List<Task>> = getFilteredTasksUseCase(_filter)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList<Task>()  // thêm <Task>
        )

    val totalCount = repository.getAllTasks()
        .map { if (it is Result.Success) it.data.size else 0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val doneCount = repository.getAllTasks()
        .map { if (it is Result.Success) it.data.count { t -> t.isDone } else 0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val todoCount = repository.getAllTasks()
        .map { if (it is Result.Success) it.data.count { t -> !t.isDone } else 0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val filter: StateFlow<FilteredType> = _filter
    val taskTitle: StateFlow<String> = _taskTitle
    val errorMessage: StateFlow<String> = _errorMessage
    val selectedTask: StateFlow<Task?> = _selectedTask
    val isLoading: StateFlow<Boolean> = _isLoading
    val globalError: StateFlow<String> = _globalError
    val detailTask: StateFlow<Task?> = _detailTask

    fun onEvent(event: TodoEvent) {
        when (event) {
            is TodoEvent.OnAddTask -> {
                viewModelScope.launch {
                    _isLoading.value = true
                    val title = _taskTitle.value.trim()
                    when (addTaskUseCase(title)) {
                        AddTaskUseCase.Result.Success -> {
                            // push lên cloud
                            val userId = authRepository.currentUser?.uid
                            if (userId != null) {
                                syncTasksUseCase.pushToCloud(
                                    userId = userId,
                                    task = com.example.room_navigation.domain.model.Task(
                                        title = title,
                                        isDone = false
                                    )
                                )
                            }
                            _taskTitle.value = ""
                            _errorMessage.value = ""
                        }
                        AddTaskUseCase.Result.EmptyTitle -> {
                            _errorMessage.value = "Không được để trống công việc"
                        }
                        AddTaskUseCase.Result.TaskAlreadyExists -> {
                            _errorMessage.value = "Công việc đã tồn tại"
                        }
                        is AddTaskUseCase.Result.Error -> {
                            _globalError.value = "Lỗi hệ thống, thử lại sau"
                        }
                    }
                    _isLoading.value = false
                }
            }

            is TodoEvent.OnToggleTask -> {
                viewModelScope.launch {
                    val result = toggleTaskUseCase(event.task)
                    if (result is Result.Error) _globalError.value = result.message
                }
            }

            is TodoEvent.OnDeleteTask -> {
                viewModelScope.launch {
                    val result = deleteTaskUseCase(event.task)
                    if (result is Result.Error) _globalError.value = result.message
                }
            }

            is TodoEvent.OnDeleteDoneTask -> {
                viewModelScope.launch {
                    val result = repository.deleteDoneTask()
                    if (result is Result.Error) _globalError.value = result.message
                }
            }

            is TodoEvent.OnClearAllTask -> {
                viewModelScope.launch {
                    val result = repository.clearAll()
                    if (result is Result.Error) _globalError.value = result.message
                }
            }

            is TodoEvent.OnTaskTitleChange -> {
                _taskTitle.value = event.value
                _errorMessage.value = ""
            }

            is TodoEvent.OnFilteredChange -> {
                _filter.value = event.filter
                viewModelScope.launch {
                    userPreferences.saveFilter(event.filter)
                }
            }

            is TodoEvent.OnSelectedTask -> {
                _selectedTask.value = event.task
            }

            is TodoEvent.OnClearInput -> {
                _taskTitle.value = ""
                _errorMessage.value = ""
            }

            is TodoEvent.OnFetchFromApi -> {
                viewModelScope.launch {
                    _isLoading.value = true
                    _globalError.value = ""
                    when (val result = repository.fetchTodosFromApi()) {
                        is Result.Success -> {
                            result.data.take(20).forEach { task ->
                                val count = repository.checkTaskExists(task.title)
                                if (count == 0) repository.insertTask(task) // dùng Task, không phải TaskEntity
                            }
                        }
                        is Result.Error -> {
                            _globalError.value = "Lỗi API: ${result.message}"
                        }
                        else -> {}
                    }
                    _isLoading.value = false
                }
            }

            is TodoEvent.OnLogout -> {
                viewModelScope.launch {
                    repository.clearAll()
                    authRepository.logout()
                }
            }
        }
    }

    fun clearGlobalError() {
        _globalError.value = ""
    }

    suspend fun loadTaskById(id: Int){
        viewModelScope.launch {
            _detailTask.value = repository.getTaskById(id)
        }
    }

}
