package com.example.room_navigation.data.remote

import retrofit2.http.GET

interface TodoApiService {
    @GET("todos")
    suspend fun getTodos(): List<TodoApiModel>
}