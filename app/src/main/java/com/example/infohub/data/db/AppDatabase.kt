package com.example.infohub.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.infohub.data.db.dao.ArticleDao
import com.example.infohub.data.db.dao.NoteDao
import com.example.infohub.data.db.dao.TodoDao
import com.example.infohub.data.db.dao.WeatherCacheDao
import com.example.infohub.data.db.entity.ArticleEntity
import com.example.infohub.data.db.entity.NoteEntity
import com.example.infohub.data.db.entity.TodoEntity
import com.example.infohub.data.db.entity.WeatherCacheEntity

@Database(
    entities = [
        ArticleEntity::class,
        WeatherCacheEntity::class,
        TodoEntity::class,
        NoteEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun articleDao(): ArticleDao
    abstract fun weatherCacheDao(): WeatherCacheDao
    abstract fun todoDao(): TodoDao
    abstract fun noteDao(): NoteDao
}
