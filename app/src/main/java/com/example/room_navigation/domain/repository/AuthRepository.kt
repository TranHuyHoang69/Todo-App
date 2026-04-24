package com.example.room_navigation.domain.repository

import com.example.room_navigation.domain.model.User
import kotlinx.coroutines.flow.Flow
import com.example.room_navigation.domain.Result

interface AuthRepository {
    val currentUser: User?
    val isLoggedIn: Boolean

    suspend fun loginWithEmail(email: String, password: String): Result<User>
    suspend fun registerWithEmail(email: String,displayName: String, password: String): Result<User>
    suspend fun logout(): Result<Unit>
    fun observeAuthState(): Flow<User?>
}