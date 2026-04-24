package com.example.room_navigation.di

import android.content.Context
import androidx.room.Room
import com.example.room_navigation.data.local.AppDatabase
import com.example.room_navigation.data.local.TaskDao
import com.example.room_navigation.data.local.UserPreferences
import com.example.room_navigation.data.remote.FirestoreService
import com.example.room_navigation.data.repository.AuthRepositoryImpl
import com.example.room_navigation.data.repository.TaskRepositoryImpl
import com.example.room_navigation.domain.repository.AuthRepository
import com.example.room_navigation.domain.repository.TaskRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    // dùng @Binds để bind interface → implementation
    @Binds
    @Singleton
    abstract fun bindTaskRepository(
        impl: TaskRepositoryImpl
    ): TaskRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: AuthRepositoryImpl
    ): AuthRepository

    companion object {
        @Provides
        @Singleton
        fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
            return Room.databaseBuilder(
                context,
                AppDatabase::class.java,
                "to-db"
            ).build()
        }

        @Provides
        @Singleton
        fun provideTaskDao(database: AppDatabase): TaskDao {
            return database.taskDao()
        }

        @Provides
        @Singleton
        fun provideUserPreferences(@ApplicationContext context: Context): UserPreferences{
            return UserPreferences(context)
        }

        @Provides
        @Singleton
        fun provideFirebaseAuth(): FirebaseAuth{
            return FirebaseAuth.getInstance()
        }

        @Provides
        @Singleton
        fun provideFirestore(): FirebaseFirestore{
            return FirebaseFirestore.getInstance()
        }
    }
}