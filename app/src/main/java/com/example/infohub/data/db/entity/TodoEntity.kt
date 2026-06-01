package com.example.infohub.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "todos")
data class TodoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val dueDate: Long? = null,       // timestamp, null = no due date
    val dueTime: Long? = null,       // timestamp for time-of-day
    val isCompleted: Boolean = false,
    val priority: Int = 0,           // 0=none, 1=low, 2=medium, 3=high
    val repeatMode: Int = 0,         // 0=none, 1=daily, 2=weekly, 3=monthly, 4=yearly
    val reminderMinutesBefore: Int = 0, // 0=no reminder
    val category: String = "default",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
