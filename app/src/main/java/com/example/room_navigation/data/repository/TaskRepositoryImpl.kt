package com.example.room_navigation.data.repository

import com.example.room_navigation.data.local.TaskDao
import com.example.room_navigation.data.local.TaskEntity
import com.example.room_navigation.data.local.toDomain
import com.example.room_navigation.data.local.toEntity
import com.example.room_navigation.data.remote.RetrofitInstance
import com.example.room_navigation.domain.Result
import com.example.room_navigation.domain.model.Task
import com.example.room_navigation.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class TaskRepositoryImpl @Inject constructor(
    private val dao: TaskDao
) : TaskRepository {

    override fun getAllTasks(): Flow<Result<List<Task>>> = flow {
        emit(Result.Loading)
        try {
            dao.getAllTasksSortedByNew().collect { entities ->
                emit(Result.Success(entities.map { it.toDomain() }))
            }
        } catch (e: Exception) {
            emit(Result.Error(e.message ?: "Lỗi không xác định"))
        }
    }

    override suspend fun insertTask(task: Task): Result<Unit> {
        return try {
            dao.insertTask(task.toEntity())
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e.message ?: "Lỗi khi thêm task")
        }
    }

    override suspend fun updateTask(task: Task): Result<Unit> {
        return try {
            dao.updateTask(task.toEntity())
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e.message ?: "Lỗi khi cập nhật task")
        }
    }

    override suspend fun deleteTask(task: Task): Result<Unit> {
        return try {
            dao.deleteTask(task.toEntity())
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e.message ?: "Lỗi khi xóa task")
        }
    }

    override suspend fun deleteDoneTask(): Result<Unit> {
        return try {
            dao.deleteDoneTask()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e.message ?: "Lỗi khi xóa task đã xong")
        }
    }

    override suspend fun clearAll(): Result<Unit> {
        return try {
            dao.clearAll()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e.message ?: "Lỗi khi xóa tất cả")
        }
    }

    override suspend fun checkTaskExists(title: String): Int {
        return dao.checkTaskExists(title)
    }

    override suspend fun fetchTodosFromApi(): Result<List<Task>> {
        return try {
            val todos = RetrofitInstance.api.getTodos()
            Result.Success(todos.map {
                Task(
                    id = it.id,
                    title = it.title,
                    isDone = it.completed
                )
            })
        } catch (e: Exception) {
            Result.Error(e.message ?: "Lỗi kết nối API")
        }
    }

    override suspend fun getTaskById(id: Int): Task? {
        return try {
            dao.getTaskById(id)?.toDomain()
        }catch (e: Exception){
            null
        }
    }
}