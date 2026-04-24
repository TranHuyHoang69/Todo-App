// data/local/TaskMapper.kt
package com.example.room_navigation.data.local

import com.example.room_navigation.domain.model.Task

// Entity → Domain
fun TaskEntity.toDomain(): Task {
    return Task(
        id = this.id,
        title = this.title,
        isDone = this.isDone
    )
}

// Domain → Entity
fun Task.toEntity(): TaskEntity {
    return TaskEntity(
        id = this.id,
        title = this.title,
        isDone = this.isDone
    )
}