package com.example.room_navigation.domain.usecase

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.room_navigation.data.worker.CleanDoneTaskWorker
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class ScheduleCleanWorkerUseCase @Inject constructor(
    @ApplicationContext private val context: Context
) {
    operator fun invoke(){
        val workRequest = PeriodicWorkRequestBuilder<CleanDoneTaskWorker>(
            repeatInterval = 1,
            repeatIntervalTimeUnit = TimeUnit.DAYS
        ).build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "clean_done_tasks",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }
}