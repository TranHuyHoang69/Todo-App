package com.example.room_navigation.domain.usecase

import com.example.room_navigation.data.remote.FirestoreService
import com.example.room_navigation.domain.repository.TaskRepository
import com.example.room_navigation.domain.Result
import kotlinx.coroutines.flow.Flow
import com.example.room_navigation.domain.model.Task
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class SyncTasksUseCase @Inject constructor(
    private val firestoreService: FirestoreService,
    private val repository: TaskRepository
) {
    //sync từ firestore xuống boom
    suspend fun syncFromCloud(userId: String){
        val result = firestoreService.observeTasks(userId).first()
        if(result is Result.Success){
            result.data.forEach { task ->
                val count = repository.checkTaskExists(task.title)
                if (count == 0) repository.insertTask(task)
            }
        }
    }

    //push task lên cloud
    suspend fun pushToCloud(userId: String, task: Task): Result<Unit>{
        return firestoreService.addTask(userId,task)
    }

    fun observeCloudTasks(userId: String): Flow<Result<List<Task>>>{
        return firestoreService.observeTasks(userId)
    }
}