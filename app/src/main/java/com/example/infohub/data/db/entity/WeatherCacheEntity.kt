package com.example.infohub.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "weather_cache")
data class WeatherCacheEntity(
    @PrimaryKey val cityName: String,
    val jsonResponse: String,
    val cachedAt: Long = System.currentTimeMillis()
)
