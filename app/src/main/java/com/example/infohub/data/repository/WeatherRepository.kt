package com.example.infohub.data.repository

import com.example.infohub.data.api.WeatherApiService
import com.example.infohub.data.db.dao.WeatherCacheDao
import com.example.infohub.data.db.entity.WeatherCacheEntity
import com.example.infohub.data.model.ForecastResponse
import com.example.infohub.data.model.WeatherResponse
import com.example.infohub.util.Constants
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WeatherRepository(
    private val apiService: WeatherApiService,
    private val weatherCacheDao: WeatherCacheDao,
    private val gson: Gson
) {
    suspend fun getCurrentWeather(city: String): WeatherResponse {
        val cached = weatherCacheDao.get("current_$city")
        val now = System.currentTimeMillis()
        if (cached != null && (now - cached.cachedAt) < Constants.WEATHER_CACHE_EXPIRY_MS) {
            return withContext(Dispatchers.IO) {
                gson.fromJson(cached.jsonResponse, WeatherResponse::class.java)
            }
        }

        val response = apiService.getCurrentWeather(
            city = city,
            apiKey = Constants.WEATHER_API_KEY
        )

        weatherCacheDao.insert(
            WeatherCacheEntity(
                cityName = "current_$city",
                jsonResponse = gson.toJson(response),
                cachedAt = now
            )
        )

        return response
    }

    suspend fun getForecast(city: String): ForecastResponse {
        val cached = weatherCacheDao.get("forecast_$city")
        val now = System.currentTimeMillis()
        if (cached != null && (now - cached.cachedAt) < Constants.WEATHER_CACHE_EXPIRY_MS) {
            return withContext(Dispatchers.IO) {
                gson.fromJson(cached.jsonResponse, ForecastResponse::class.java)
            }
        }

        val response = apiService.getForecast(
            city = city,
            apiKey = Constants.WEATHER_API_KEY
        )

        weatherCacheDao.insert(
            WeatherCacheEntity(
                cityName = "forecast_$city",
                jsonResponse = gson.toJson(response),
                cachedAt = now
            )
        )

        return response
    }
}
