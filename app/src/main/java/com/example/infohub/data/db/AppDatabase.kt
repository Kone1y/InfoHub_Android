package com.example.infohub.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.infohub.data.db.dao.ArticleDao
import com.example.infohub.data.db.dao.WeatherCacheDao
import com.example.infohub.data.db.entity.ArticleEntity
import com.example.infohub.data.db.entity.WeatherCacheEntity

@Database(
    entities = [ArticleEntity::class, WeatherCacheEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun articleDao(): ArticleDao
    abstract fun weatherCacheDao(): WeatherCacheDao
}
