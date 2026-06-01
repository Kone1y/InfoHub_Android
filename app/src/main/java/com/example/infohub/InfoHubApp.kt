package com.example.infohub

import android.app.Application
import androidx.room.Room
import com.example.infohub.data.db.AppDatabase
import com.example.infohub.data.db.migration.Migration_1_2
import com.example.infohub.data.api.NewsApiService
import com.example.infohub.data.api.WeatherApiService
import com.example.infohub.data.repository.ArticleRepository
import com.example.infohub.data.repository.WeatherRepository
import com.example.infohub.util.Constants
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class InfoHubApp : Application() {

    val database: AppDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "infohub_database"
        )
            .addMigrations(Migration_1_2)
            .fallbackToDestructiveMigration()
            .build()
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private val gson: Gson by lazy {
        GsonBuilder()
            .setDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'")
            .create()
    }

    val newsApiService: NewsApiService by lazy {
        Retrofit.Builder()
            .baseUrl(Constants.NEWS_API_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(NewsApiService::class.java)
    }

    val weatherApiService: WeatherApiService by lazy {
        Retrofit.Builder()
            .baseUrl(Constants.WEATHER_API_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(WeatherApiService::class.java)
    }

    val articleRepository: ArticleRepository by lazy {
        ArticleRepository(newsApiService, database.articleDao())
    }

    val weatherRepository: WeatherRepository by lazy {
        WeatherRepository(weatherApiService, database.weatherCacheDao(), gson)
    }
}
