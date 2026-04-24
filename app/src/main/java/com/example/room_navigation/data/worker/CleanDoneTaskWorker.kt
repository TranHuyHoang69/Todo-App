package com.example.room_navigation.data.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.room_navigation.domain.repository.TaskRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject


@HiltWorker
class CleanDoneTaskWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val repository: TaskRepository
): CoroutineWorker(context,workerParams) {

    override suspend fun doWork(): Result {
        return try {
            repository.deleteDoneTask()
            Result.success()
        }catch (e: Exception){
            Result.failure()
        }
    }
}