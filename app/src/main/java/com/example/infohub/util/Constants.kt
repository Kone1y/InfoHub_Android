package com.example.infohub.util

object Constants {
    const val NEWS_API_BASE_URL = "https://newsapi.org/v2/"
    const val WEATHER_API_BASE_URL = "https://api.openweathermap.org/data/2.5/"

    // Replace with your real API keys
    const val NEWS_API_KEY = "YOUR_NEWS_API_KEY"
    const val WEATHER_API_KEY = "YOUR_WEATHER_API_KEY"

    const val DEFAULT_CITY = "Beijing"
    const val WEATHER_CACHE_EXPIRY_MS = 30 * 60 * 1000L // 30 minutes
}
