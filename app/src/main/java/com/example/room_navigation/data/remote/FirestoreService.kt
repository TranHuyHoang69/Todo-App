package com.example.room_navigation.data.remote

import com.example.room_navigation.domain.model.Task
import com.example.room_navigation.domain.Result
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirestoreService @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private fun taskCollection(userId: String) = firestore.collection("users").document(userId).collection("tasks")

    fun observeTasks(userId: String): Flow<Result<List<Task>>> = callbackFlow {
        val listener = taskCollection(userId).addSnapshotListener { snapshot, error ->
            if(error != null){
                trySend(Result.Error(error.message ?: "Lỗi Firestore"))
                return@addSnapshotListener
            }

            val tasks = snapshot?.documents?.map { doc ->
                Task(
                    title = doc.getString("title") ?: "",
                    isDone = doc.getBoolean("isDone") ?: false
                )
            }?: emptyList()
            trySend(Result.Success(tasks))
        }
        awaitClose { listener.remove() }
    }

    suspend fun addTask(userId: String,task: Task): Result<Unit>{
        return try {
            taskCollection(userId).document(task.title).set(
                mapOf(
                    "title" to task.title,
                    "isDone" to task.isDone
                )
            ).await()
            Result.Success(Unit)
        }catch (e: Exception){
            Result.Error(e.message ?: "Lỗi khi thêm task")
        }
    }

    suspend fun updateTask(userId: String, task: Task): Result<Unit>{
        return try {
            taskCollection(userId).document(task.title).update(
                mapOf(
                    "isDone" to task.isDone
                )
            ).await()
            Result.Success(Unit)
        }catch (e : Exception){
            Result.Error(e.message ?: "Lỗi khi sửa task")
        }
    }

    suspend fun deleteTask(userId: String, task: Task): Result<Unit>{
        return try{
            taskCollection(userId).document(task.title).delete().await()
            Result.Success(Unit)
        }catch (e: Exception){
            Result.Error(e.message ?: "Lỗi khi xoá")
        }
    }

}