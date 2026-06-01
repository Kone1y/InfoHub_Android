package com.example.infohub.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String = "",         // HTML rich text content
    val plainText: String = "",      // plain text for search
    val tags: String = "",           // comma-separated tags
    val category: String = "default",
    val isPinned: Boolean = false,
    val colorIndex: Int = 0,         // index into color palette
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
