package com.example.infohub.data.db.dao

import androidx.room.*
import com.example.infohub.data.db.entity.WeatherCacheEntity

@Dao
interface WeatherCacheDao {

    @Query("SELECT * FROM weather_cache WHERE cityName = :cityName")
    suspend fun get(cityName: String): WeatherCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(cache: WeatherCacheEntity)

    @Query("DELETE FROM weather_cache WHERE cachedAt < :expiry")
    suspend fun deleteExpired(expiry: Long)
}
