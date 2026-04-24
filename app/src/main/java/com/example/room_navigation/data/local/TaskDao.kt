    package com.example.room_navigation.data.local

    import androidx.room.Dao
    import androidx.room.Delete
    import androidx.room.Insert
    import androidx.room.Query
    import androidx.room.Update
    import kotlinx.coroutines.flow.Flow

    @Dao
    interface TaskDao {
        @Query("SELECT * FROM tasks")
        fun GetAllTasks(): Flow<List<TaskEntity>>

        @Insert
        suspend fun insertTask(task: TaskEntity)

        @Update
        suspend fun updateTask(task: TaskEntity)

        @Delete
        suspend fun deleteTask(task: TaskEntity)

        @Query("Delete FROM tasks")
        suspend fun clearAll()

        @Query("DELETE FROM tasks WHERE isDone = 1")
        suspend fun deleteDoneTask()

        @Query("SELECT COUNT(*) FROM tasks WHERE LOWER(title) = LOWER(:title)")
        suspend fun checkTaskExists(title: String): Int

        @Query("SELECT * FROM tasks ORDER BY id DESC")
        fun getAllTasksSortedByNew(): Flow<List<TaskEntity>>

        @Query("SELECT * FROM tasks ORDER BY id ASC, isDone DESC")
        fun getAllTasksSorted(): Flow<List<TaskEntity>>

        @Query("SELECT * FROM tasks WHERE id = :id")
        suspend fun getTaskById(id: Int): TaskEntity?
    }