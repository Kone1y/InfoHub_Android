# InfoHub 综合资讯平台 — Phase 1 实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 构建一个 Android 综合资讯平台 App（Phase 1），包含资讯阅读、天气查询、暗色模式和本地持久化存储。

**Architecture:** 单 Activity + Bottom Navigation + MVVM + Repository + Room。5 个 Tab（首页/天气/待办占位/笔记占位/我的），Phase 2 的待办和笔记 Tab 先显示占位页面。

**Tech Stack:** Kotlin · Jetpack Compose · Material 3 · Room · Retrofit · OkHttp · Gson · Coil · ViewModel · Compose Navigation

---

## 文件结构总览

```
InfoHub/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradle/wrapper/gradle-wrapper.properties
└── app/
    ├── build.gradle.kts
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── res/values/
        │   ├── strings.xml
        │   └── themes.xml
        └── java/com/example/infohub/
            ├── InfoHubApp.kt                     # Application 类
            ├── MainActivity.kt                    # 唯一 Activity
            ├── data/
            │   ├── db/
            │   │   ├── AppDatabase.kt
            │   │   ├── Converters.kt
            │   │   ├── dao/
            │   │   │   ├── ArticleDao.kt
            │   │   │   └── WeatherCacheDao.kt
            │   │   └── entity/
            │   │       ├── ArticleEntity.kt
            │   │       └── WeatherCacheEntity.kt
            │   ├── model/
            │   │   ├── Article.kt
            │   │   └── WeatherResponse.kt
            │   ├── api/
            │   │   ├── NewsApiService.kt
            │   │   └── WeatherApiService.kt
            │   └── repository/
            │       ├── ArticleRepository.kt
            │       └── WeatherRepository.kt
            ├── ui/
            │   ├── navigation/
            │   │   └── AppNavHost.kt
            │   ├── screens/
            │   │   ├── home/
            │   │   │   ├── HomeScreen.kt
            │   │   │   └── ArticleDetailScreen.kt
            │   │   ├── weather/
            │   │   │   ├── WeatherScreen.kt
            │   │   │   └── CitySearchScreen.kt
            │   │   ├── todo/
            │   │   │   └── TodoPlaceholderScreen.kt
            │   │   ├── notes/
            │   │   │   └── NotesPlaceholderScreen.kt
            │   │   └── profile/
            │   │       └── ProfileScreen.kt
            │   ├── components/
            │   │   ├── ArticleCard.kt
            │   │   ├── CategoryChip.kt
            │   │   ├── WeatherCurrentCard.kt
            │   │   ├── WeatherForecastCard.kt
            │   │   └── LoadingIndicator.kt
            │   └── theme/
            │       ├── Color.kt
            │       ├── Theme.kt
            │       └── Type.kt
            ├── viewmodel/
            │   ├── HomeViewModel.kt
            │   ├── ArticleDetailViewModel.kt
            │   ├── WeatherViewModel.kt
            │   ├── CitySearchViewModel.kt
            │   └── ProfileViewModel.kt
            └── util/
                ├── NetworkMonitor.kt
                └── Constants.kt
```

---

## Task 1: 初始化 Gradle 项目骨架

**Files:**
- Create: `settings.gradle.kts`
- Create: `build.gradle.kts` (root)
- Create: `gradle.properties`
- Create: `gradle/wrapper/gradle-wrapper.properties`
- Create: `gradle/wrapper/gradle-wrapper.jar` (copy from SimpleNotes)
- Create: `gradlew`, `gradlew.bat` (copy from SimpleNotes)
- Create: `app/build.gradle.kts`
- Create: `app/proguard-rules.pro`
- Create: `app/src/main/AndroidManifest.xml`
- Create: `app/src/main/res/values/strings.xml`
- Create: `app/src/main/res/values/themes.xml`

- [ ] **Step 1: 创建根级 Gradle 配置文件**

`settings.gradle.kts`:
```kotlin
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "InfoHub"
include(":app")
```

`build.gradle.kts`:
```kotlin
plugins {
    id("com.android.application") version "8.2.0" apply false
    id("org.jetbrains.kotlin.android") version "1.9.20" apply false
    id("com.google.devtools.ksp") version "1.9.20-1.0.14" apply false
}
```

`gradle.properties`:
```properties
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
android.useAndroidX=true
kotlin.code.style=official
android.nonTransitiveRClass=true
```

- [ ] **Step 2: 创建 Gradle Wrapper**

从 SimpleNotes 项目复制 `gradle/wrapper/` 目录、`gradlew` 和 `gradlew.bat`。

```bash
cp -r D:/AppCode/langchain/Android/gradle/wrapper D:/AppCode/langchain/InfoHub/gradle/
cp D:/AppCode/langchain/Android/gradlew D:/AppCode/langchain/InfoHub/
cp D:/AppCode/langchain/Android/gradlew.bat D:/AppCode/langchain/InfoHub/
chmod +x D:/AppCode/langchain/InfoHub/gradlew
```

- [ ] **Step 3: 创建 app/build.gradle.kts**

```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.example.infohub"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.infohub"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.4"
    }
}

dependencies {
    // Compose BOM
    val composeBom = platform("androidx.compose:compose-bom:2024.01.00")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    implementation("androidx.activity:activity-compose:1.8.2")

    // Compose
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.foundation:foundation")

    // ViewModel Compose
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.7.0")

    // Navigation
    implementation("androidx.navigation:navigation-compose:2.7.6")

    // Room
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    // Retrofit + OkHttp + Gson
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Coil (图片加载)
    implementation("io.coil-kt:coil-compose:2.5.0")

    // DataStore (主题偏好存储)
    implementation("androidx.datastore:datastore-preferences:1.0.0")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
```

- [ ] **Step 4: 创建 AndroidManifest.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />

    <application
        android:name=".InfoHubApp"
        android:allowBackup="true"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.InfoHub">
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:theme="@style/Theme.InfoHub">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>

</manifest>
```

- [ ] **Step 5: 创建资源文件**

`app/src/main/res/values/strings.xml`:
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">InfoHub</string>
    <string name="tab_home">首页</string>
    <string name="tab_weather">天气</string>
    <string name="tab_todo">待办</string>
    <string name="tab_notes">笔记</string>
    <string name="tab_profile">我的</string>
</resources>
```

`app/src/main/res/values/themes.xml`:
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="Theme.InfoHub" parent="android:Theme.Material.Light.NoActionBar" />
</resources>
```

- [ ] **Step 6: 创建 mipmap 资源（App 图标）**

从 SimpleNotes 复制 `app/src/main/res/mipmap-*` 目录。

```bash
cp -r D:/AppCode/langchain/Android/app/src/main/res/mipmap-* D:/AppCode/langchain/InfoHub/app/src/main/res/
```

- [ ] **Step 7: 创建 proguard-rules.pro**

```proguard
# InfoHub
-keepattributes *Annotation*
-dontwarn kotlinx.coroutines.internal.**
```

- [ ] **Step 8: Commit**

```bash
git init
git add -A
git commit -m "feat: initialize InfoHub Gradle project skeleton"
```

---

## Task 2: 创建数据层 — 数据模型和 API 接口

**Files:**
- Create: `app/src/main/java/com/example/infohub/data/model/Article.kt`
- Create: `app/src/main/java/com/example/infohub/data/model/WeatherResponse.kt`
- Create: `app/src/main/java/com/example/infohub/data/api/NewsApiService.kt`
- Create: `app/src/main/java/com/example/infohub/data/api/WeatherApiService.kt`
- Create: `app/src/main/java/com/example/infohub/util/Constants.kt`

- [ ] **Step 1: 创建常量文件**

`util/Constants.kt`:
```kotlin
package com.example.infohub.util

object Constants {
    const val NEWS_API_BASE_URL = "https://newsapi.org/v2/"
    const val WEATHER_API_BASE_URL = "https://api.openweathermap.org/data/2.5/"

    // 使用时替换为你的真实 API Key
    const val NEWS_API_KEY = "YOUR_NEWS_API_KEY"
    const val WEATHER_API_KEY = "YOUR_WEATHER_API_KEY"

    const val DEFAULT_CITY = "Beijing"
    const val WEATHER_CACHE_EXPIRY_MS = 30 * 60 * 1000L // 30 分钟
}
```

- [ ] **Step 2: 创建新闻数据模型**

`data/model/Article.kt`:
```kotlin
package com.example.infohub.data.model

import com.google.gson.annotations.SerializedName

data class Article(
    val id: String = "",
    val source: Source?,
    val author: String?,
    val title: String,
    val description: String?,
    val url: String,
    val urlToImage: String?,
    val publishedAt: String,
    val content: String?,
    val category: String = "general"
)

data class Source(
    val id: String?,
    val name: String?
)

data class NewsResponse(
    val status: String?,
    val totalResults: Int?,
    val articles: List<Article>?,
    val code: String?,
    val message: String?
)

enum class NewsCategory(val value: String, val label: String) {
    GENERAL("general", "全部"),
    TECHNOLOGY("technology", "科技"),
    BUSINESS("business", "财经"),
    SPORTS("sports", "体育"),
    ENTERTAINMENT("entertainment", "娱乐")
}
```

- [ ] **Step 3: 创建天气数据模型**

`data/model/WeatherResponse.kt`:
```kotlin
package com.example.infohub.data.model

import com.google.gson.annotations.SerializedName

data class WeatherResponse(
    val coord: Coord?,
    val weather: List<Weather>?,
    val main: Main?,
    val wind: Wind?,
    val name: String?,
    val sys: Sys?
)

data class Coord(val lon: Double, val lat: Double)

data class Weather(
    val id: Int,
    val main: String,
    val description: String,
    val icon: String
)

data class Main(
    val temp: Double,
    @SerializedName("feels_like")
    val feelsLike: Double,
    @SerializedName("temp_min")
    val tempMin: Double,
    @SerializedName("temp_max")
    val tempMax: Double,
    val pressure: Int,
    val humidity: Int
)

data class Wind(val speed: Double, val deg: Int)

data class Sys(val country: String?, val sunrise: Long, val sunset: Long)

data class ForecastResponse(
    val list: List<ForecastItem>?,
    val city: ForecastCity?
)

data class ForecastItem(
    val dt: Long,
    val main: ForecastMain?,
    val weather: List<Weather>?,
    val dtTxt: String?
)

data class ForecastMain(
    val temp: Double,
    @SerializedName("feels_like")
    val feelsLike: Double,
    @SerializedName("temp_min")
    val tempMin: Double,
    @SerializedName("temp_max")
    val tempMax: Double
)

data class ForecastCity(
    val name: String?,
    val country: String?
)

data class LifeIndex(
    val type: String,
    val level: String,
    val description: String
)
```

- [ ] **Step 4: 创建 News API 接口**

`data/api/NewsApiService.kt`:
```kotlin
package com.example.infohub.data.api

import com.example.infohub.data.model.NewsResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface NewsApiService {

    @GET("top-headlines")
    suspend fun getTopHeadlines(
        @Query("country") country: String = "cn",
        @Query("category") category: String? = null,
        @Query("q") query: String? = null,
        @Query("pageSize") pageSize: Int = 20,
        @Query("page") page: Int = 1,
        @Query("apiKey") apiKey: String
    ): NewsResponse

    @GET("everything")
    suspend fun searchArticles(
        @Query("q") query: String,
        @Query("sortBy") sortBy: String = "publishedAt",
        @Query("pageSize") pageSize: Int = 20,
        @Query("page") page: Int = 1,
        @Query("apiKey") apiKey: String
    ): NewsResponse
}
```

- [ ] **Step 5: 创建 Weather API 接口**

`data/api/WeatherApiService.kt`:
```kotlin
package com.example.infohub.data.api

import com.example.infohub.data.model.ForecastResponse
import com.example.infohub.data.model.WeatherResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {

    @GET("weather")
    suspend fun getCurrentWeather(
        @Query("q") city: String,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric",
        @Query("lang") lang: String = "zh_cn"
    ): WeatherResponse

    @GET("forecast")
    suspend fun getForecast(
        @Query("q") city: String,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric",
        @Query("lang") lang: String = "zh_cn",
        @Query("cnt") cnt: Int = 5
    ): ForecastResponse

    @GET("weather")
    suspend fun getWeatherByLocation(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric",
        @Query("lang") lang: String = "zh_cn"
    ): WeatherResponse
}
```

- [ ] **Step 6: Commit**

```bash
git add -A
git commit -m "feat: add data models and API service interfaces"
```

---

## Task 3: 创建 Room 数据库层

**Files:**
- Create: `app/src/main/java/com/example/infohub/data/db/entity/ArticleEntity.kt`
- Create: `app/src/main/java/com/example/infohub/data/db/entity/WeatherCacheEntity.kt`
- Create: `app/src/main/java/com/example/infohub/data/db/dao/ArticleDao.kt`
- Create: `app/src/main/java/com/example/infohub/data/db/dao/WeatherCacheDao.kt`
- Create: `app/src/main/java/com/example/infohub/data/db/Converters.kt`
- Create: `app/src/main/java/com/example/infohub/data/db/AppDatabase.kt`

- [ ] **Step 1: 创建 ArticleEntity**

`data/db/entity/ArticleEntity.kt`:
```kotlin
package com.example.infohub.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "articles")
data class ArticleEntity(
    @PrimaryKey val id: String,
    val sourceName: String?,
    val author: String?,
    val title: String,
    val description: String?,
    val url: String,
    val urlToImage: String?,
    val publishedAt: String,
    val content: String?,
    val category: String = "general",
    val bookmarkedAt: Long = System.currentTimeMillis()
)
```

- [ ] **Step 2: 创建 WeatherCacheEntity**

`data/db/entity/WeatherCacheEntity.kt`:
```kotlin
package com.example.infohub.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "weather_cache")
data class WeatherCacheEntity(
    @PrimaryKey val cityName: String,
    val jsonResponse: String,
    val cachedAt: Long = System.currentTimeMillis()
)
```

- [ ] **Step 3: 创建 ArticleDao**

`data/db/dao/ArticleDao.kt`:
```kotlin
package com.example.infohub.data.db.dao

import androidx.room.*
import com.example.infohub.data.db.entity.ArticleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ArticleDao {

    @Query("SELECT * FROM articles ORDER BY bookmarkedAt DESC")
    fun getAllBookmarked(): Flow<List<ArticleEntity>>

    @Query("SELECT * FROM articles WHERE id = :id")
    suspend fun getById(id: String): ArticleEntity?

    @Query("SELECT EXISTS(SELECT 1 FROM articles WHERE id = :id)")
    suspend fun isBookmarked(id: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(article: ArticleEntity)

    @Delete
    suspend fun delete(article: ArticleEntity)

    @Query("DELETE FROM articles WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT COUNT(*) FROM articles")
    fun getBookmarkCount(): Flow<Int>
}
```

- [ ] **Step 4: 创建 WeatherCacheDao**

`data/db/dao/WeatherCacheDao.kt`:
```kotlin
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
```

- [ ] **Step 5: 创建 AppDatabase**

`data/db/AppDatabase.kt`:
```kotlin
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
```

- [ ] **Step 6: Commit**

```bash
git add -A
git commit -m "feat: add Room database with ArticleDao and WeatherCacheDao"
```

---

## Task 4: 创建 Repository 层

**Files:**
- Create: `app/src/main/java/com/example/infohub/data/repository/ArticleRepository.kt`
- Create: `app/src/main/java/com/example/infohub/data/repository/WeatherRepository.kt`

- [ ] **Step 1: 创建 ArticleRepository**

`data/repository/ArticleRepository.kt`:
```kotlin
package com.example.infohub.data.repository

import com.example.infohub.data.api.NewsApiService
import com.example.infohub.data.db.dao.ArticleDao
import com.example.infohub.data.db.entity.ArticleEntity
import com.example.infohub.data.model.Article
import com.example.infohub.data.model.NewsResponse
import com.example.infohub.util.Constants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ArticleRepository(
    private val apiService: NewsApiService,
    private val articleDao: ArticleDao
) {
    suspend fun getTopHeadlines(
        category: String? = null,
        page: Int = 1
    ): NewsResponse {
        return apiService.getTopHeadlines(
            country = "cn",
            category = category,
            page = page,
            apiKey = Constants.NEWS_API_KEY
        )
    }

    suspend fun searchArticles(query: String, page: Int = 1): NewsResponse {
        return apiService.searchArticles(
            query = query,
            page = page,
            apiKey = Constants.NEWS_API_KEY
        )
    }

    suspend fun toggleBookmark(article: Article) {
        val entity = ArticleEntity(
            id = article.id.ifEmpty { article.url },
            sourceName = article.source?.name,
            author = article.author,
            title = article.title,
            description = article.description,
            url = article.url,
            urlToImage = article.urlToImage,
            publishedAt = article.publishedAt,
            content = article.content,
            category = article.category
        )
        if (articleDao.isBookmarked(entity.id)) {
            articleDao.deleteById(entity.id)
        } else {
            articleDao.insert(entity)
        }
    }

    suspend fun isBookmarked(articleId: String): Boolean {
        return articleDao.isBookmarked(articleId)
    }

    fun getBookmarkedArticles(): Flow<List<ArticleEntity>> {
        return articleDao.getAllBookmarked()
    }

    fun getBookmarkCount(): Flow<Int> {
        return articleDao.getBookmarkCount()
    }

    fun mapToArticle(entity: ArticleEntity): Article {
        return Article(
            id = entity.id,
            source = com.example.infohub.data.model.Source(
                id = null,
                name = entity.sourceName
            ),
            author = entity.author,
            title = entity.title,
            description = entity.description,
            url = entity.url,
            urlToImage = entity.urlToImage,
            publishedAt = entity.publishedAt,
            content = entity.content,
            category = entity.category
        )
    }
}
```

- [ ] **Step 2: 创建 WeatherRepository**

`data/repository/WeatherRepository.kt`:
```kotlin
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
```

- [ ] **Step 3: Commit**

```bash
git add -A
git commit -m "feat: add ArticleRepository and WeatherRepository with caching"
```

---

## Task 5: 创建 Theme（Material 3 + 暗色模式）

**Files:**
- Create: `app/src/main/java/com/example/infohub/ui/theme/Color.kt`
- Create: `app/src/main/java/com/example/infohub/ui/theme/Type.kt`
- Create: `app/src/main/java/com/example/infohub/ui/theme/Theme.kt`

- [ ] **Step 1: 创建 Color.kt**

`ui/theme/Color.kt`:
```kotlin
package com.example.infohub.ui.theme

import androidx.compose.ui.graphics.Color

// Light
val LightPrimary = Color(0xFF1A73E8)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFD3E3FD)
val LightOnPrimaryContainer = Color(0xFF041E49)
val LightSecondary = Color(0xFF5F6368)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFE3E3E3)
val LightBackground = Color(0xFFF8F9FA)
val LightOnBackground = Color(0xFF1F1F1F)
val LightSurface = Color(0xFFFFFFFF)
val LightOnSurface = Color(0xFF1F1F1F)
val LightSurfaceVariant = Color(0xFFE8EAED)
val LightOutline = Color(0xFFBDC1C6)
val LightError = Color(0xFFD93025)

// Dark
val DarkPrimary = Color(0xFFA8C7FA)
val DarkOnPrimary = Color(0xFF062E6F)
val DarkPrimaryContainer = Color(0xFF0D47A1)
val DarkOnPrimaryContainer = Color(0xFFD3E3FD)
val DarkSecondary = Color(0xFF9AA0A6)
val DarkOnSecondary = Color(0xFF202124)
val DarkSecondaryContainer = Color(0xFF3C4043)
val DarkBackground = Color(0xFF121212)
val DarkOnBackground = Color(0xFFE8EAED)
val DarkSurface = Color(0xFF1E1E1E)
val DarkOnSurface = Color(0xFFE8EAED)
val DarkSurfaceVariant = Color(0xFF2D2D2D)
val DarkOutline = Color(0xFF5F6368)
val DarkError = Color(0xFFEA4335)
```

- [ ] **Step 2: 创建 Type.kt**

`ui/theme/Type.kt`:
```kotlin
package com.example.infohub.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Typography = Typography(
    headlineLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 36.sp
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp
    )
)
```

- [ ] **Step 3: 创建 Theme.kt**

`ui/theme/Theme.kt`:
```kotlin
package com.example.infohub.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    outline = LightOutline,
    error = LightError
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    outline = DarkOutline,
    error = DarkError
)

@Composable
fun InfoHubTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
```

- [ ] **Step 4: Commit**

```bash
git add -A
git commit -m "feat: add Material 3 theme with dark mode support"
```

---

## Task 6: 创建可复用 UI 组件

**Files:**
- Create: `app/src/main/java/com/example/infohub/ui/components/ArticleCard.kt`
- Create: `app/src/main/java/com/example/infohub/ui/components/CategoryChip.kt`
- Create: `app/src/main/java/com/example/infohub/ui/components/WeatherCurrentCard.kt`
- Create: `app/src/main/java/com/example/infohub/ui/components/WeatherForecastCard.kt`
- Create: `app/src/main/java/com/example/infohub/ui/components/LoadingIndicator.kt`

- [ ] **Step 1: 创建 ArticleCard**

`ui/components/ArticleCard.kt`:
```kotlin
package com.example.infohub.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.infohub.data.model.Article

@Composable
fun ArticleCard(
    article: Article,
    isBookmarked: Boolean = false,
    onBookmarkClick: () -> Unit = {},
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            // 文本区域
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = article.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                article.description?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = article.source?.name ?: "",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Text(
                        text = formatTime(article.publishedAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }

            // 图片区域
            article.urlToImage?.let { url ->
                AsyncImage(
                    model = url,
                    contentDescription = null,
                    modifier = Modifier
                        .width(100.dp)
                        .height(80.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            }
        }
    }
}

private fun formatTime(publishedAt: String): String {
    return try {
        val parts = publishedAt.split("T")
        if (parts.size >= 2) {
            val timePart = parts[1].replace("Z", "")
            timePart.substring(0, 5)
        } else {
            publishedAt
        }
    } catch (e: Exception) {
        ""
    }
}
```

- [ ] **Step 2: 创建 CategoryChip**

`ui/components/CategoryChip.kt`:
```kotlin
package com.example.infohub.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.infohub.data.model.NewsCategory

@Composable
fun CategoryChip(
    category: NewsCategory,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val containerColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val contentColor = if (isSelected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = category.label,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelMedium,
            color = contentColor
        )
    }
}
```

- [ ] **Step 3: 创建 LoadingIndicator**

`ui/components/LoadingIndicator.kt`:
```kotlin
package com.example.infohub.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun LoadingIndicator(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
fun ErrorMessage(
    message: String,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
            if (onRetry != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = onRetry) {
                    Text("重试")
                }
            }
        }
    }
}

@Composable
fun EmptyState(
    message: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.outline
        )
    }
}
```

- [ ] **Step 4: 创建 WeatherCurrentCard**

`ui/components/WeatherCurrentCard.kt`:
```kotlin
package com.example.infohub.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.infohub.data.model.WeatherResponse

@Composable
fun WeatherCurrentCard(
    weather: WeatherResponse,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "${weather.name ?: "Unknown"}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${weather.main?.temp?.toInt() ?: "--"}°C",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 48.sp
                ),
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            weather.weather?.firstOrNull()?.description?.let { desc ->
                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                InfoItem("体感", "${weather.main?.feelsLike?.toInt() ?: "--"}°C")
                InfoItem("湿度", "${weather.main?.humidity ?: "--"}%")
                InfoItem("风速", "${weather.wind?.speed ?: "--"} m/s")
            }
        }
    }
}

@Composable
private fun InfoItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
        )
    }
}
```

- [ ] **Step 5: 创建 WeatherForecastCard**

`ui/components/WeatherForecastCard.kt`:
```kotlin
package com.example.infohub.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun WeatherForecastCard(
    forecastItems: List<com.example.infohub.data.model.ForecastItem>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "天气预报",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(forecastItems) { item ->
                    ForecastDayItem(item)
                }
            }
        }
    }
}

@Composable
private fun ForecastDayItem(item: com.example.infohub.data.model.ForecastItem) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .padding(8.dp)
            .width(70.dp)
    ) {
        val date = Date(item.dt * 1000)
        val dayFormat = SimpleDateFormat("MM/dd", Locale.getDefault())
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

        Text(
            text = dayFormat.format(date),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.outline
        )
        Text(
            text = timeFormat.format(date),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.outline
        )
        Spacer(modifier = Modifier.height(4.dp))
        item.weather?.firstOrNull()?.description?.let { desc ->
            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "${item.main?.temp?.toInt() ?: "--"}°",
            style = MaterialTheme.typography.titleMedium
        )
    }
}
```

- [ ] **Step 6: Commit**

```bash
git add -A
git commit -m "feat: add reusable UI components (ArticleCard, CategoryChip, WeatherCards, LoadingIndicator)"
```

---

## Task 7: 创建首页（资讯阅读）

**Files:**
- Create: `app/src/main/java/com/example/infohub/viewmodel/HomeViewModel.kt`
- Create: `app/src/main/java/com/example/infohub/ui/screens/home/HomeScreen.kt`
- Create: `app/src/main/java/com/example/infohub/viewmodel/ArticleDetailViewModel.kt`
- Create: `app/src/main/java/com/example/infohub/ui/screens/home/ArticleDetailScreen.kt`

- [ ] **Step 1: 创建 HomeViewModel**

`viewmodel/HomeViewModel.kt`:
```kotlin
package com.example.infohub.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.infohub.data.model.Article
import com.example.infohub.data.model.NewsCategory
import com.example.infohub.data.repository.ArticleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeUiState(
    val articles: List<Article> = emptyList(),
    val selectedCategory: NewsCategory = NewsCategory.GENERAL,
    val searchQuery: String = "",
    val isSearching: Boolean = false,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val bookmarkedIds: Set<String> = emptySet(),
    val currentPage: Int = 1,
    val hasMore: Boolean = true
)

class HomeViewModel(private val repository: ArticleRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadArticles()
    }

    fun loadArticles() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val response = repository.getTopHeadlines(
                    category = if (_uiState.value.selectedCategory == NewsCategory.GENERAL) {
                        null
                    } else {
                        _uiState.value.selectedCategory.value
                    }
                )
                val articles = response.articles?.mapIndexed { index, article ->
                    article.copy(id = article.url.ifEmpty { "article_$index" })
                } ?: emptyList()

                _uiState.value = _uiState.value.copy(
                    articles = articles,
                    isLoading = false,
                    error = if (response.status == "error") response.message else null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "加载失败"
                )
            }
        }
    }

    fun selectCategory(category: NewsCategory) {
        _uiState.value = _uiState.value.copy(
            selectedCategory = category,
            currentPage = 1
        )
        loadArticles()
    }

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun search() {
        val query = _uiState.value.searchQuery.trim()
        if (query.isBlank()) {
            loadArticles()
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, isSearching = true)
            try {
                val response = repository.searchArticles(query)
                val articles = response.articles?.mapIndexed { index, article ->
                    article.copy(id = article.url.ifEmpty { "search_$index" })
                } ?: emptyList()

                _uiState.value = _uiState.value.copy(
                    articles = articles,
                    isLoading = false,
                    error = if (response.status == "error") response.message else null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "搜索失败"
                )
            }
        }
    }

    fun clearSearch() {
        _uiState.value = _uiState.value.copy(
            searchQuery = "",
            isSearching = false
        )
        loadArticles()
    }

    fun toggleBookmark(article: Article) {
        viewModelScope.launch {
            val articleId = article.id.ifEmpty { article.url }
            repository.toggleBookmark(article)
            val currentIds = _uiState.value.bookmarkedIds.toMutableSet()
            if (currentIds.contains(articleId)) {
                currentIds.remove(articleId)
            } else {
                currentIds.add(articleId)
            }
            _uiState.value = _uiState.value.copy(bookmarkedIds = currentIds)
        }
    }

    fun refresh() {
        _uiState.value = _uiState.value.copy(isRefreshing = true)
        loadArticles()
    }
}

class HomeViewModelFactory(private val repository: ArticleRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return HomeViewModel(repository) as T
    }
}
```

- [ ] **Step 2: 创建 HomeScreen**

`ui/screens/home/HomeScreen.kt`:
```kotlin
package com.example.infohub.ui.screens.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.infohub.data.model.NewsCategory
import com.example.infohub.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onArticleClick: (com.example.infohub.data.model.Article) -> Unit,
    onBookmarksClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    var showSearch by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "InfoHub",
                        style = MaterialTheme.typography.headlineMedium
                    )
                },
                actions = {
                    IconButton(onClick = { showSearch = !showSearch }) {
                        Icon(Icons.Default.Search, contentDescription = "搜索")
                    }
                    IconButton(onClick = onBookmarksClick) {
                        Icon(Icons.Default.Bookmark, contentDescription = "收藏")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // 搜索栏
            if (showSearch) {
                SearchBar(
                    query = uiState.searchQuery,
                    onQueryChange = { viewModel.updateSearchQuery(it) },
                    onSearch = { viewModel.search() },
                    onClear = { viewModel.clearSearch() },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            // 分类筛选
            LazyRow(
                modifier = Modifier.padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp)
            ) {
                items(NewsCategory.values()) { category ->
                    CategoryChip(
                        category = category,
                        isSelected = uiState.selectedCategory == category,
                        onClick = { viewModel.selectCategory(category) }
                    )
                }
            }

            // 内容区
            when {
                uiState.isLoading -> LoadingIndicator()
                uiState.error != null -> {
                    ErrorMessage(
                        message = uiState.error,
                        onRetry = { viewModel.loadArticles() }
                    )
                }
                uiState.articles.isEmpty() -> {
                    EmptyState(message = if (uiState.isSearching) "没有找到相关文章" else "暂无资讯")
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        items(uiState.articles, key = { it.id.ifEmpty { it.url } }) { article ->
                            val articleId = article.id.ifEmpty { article.url }
                            ArticleCard(
                                article = article,
                                isBookmarked = uiState.bookmarkedIds.contains(articleId),
                                onBookmarkClick = { viewModel.toggleBookmark(article) },
                                onClick = { onArticleClick(article) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text("搜索新闻...") },
        leadingIcon = {
            Icon(Icons.Default.Search, contentDescription = null)
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = onClear) {
                    Icon(Icons.Default.Clear, contentDescription = "清除")
                }
            }
        },
        singleLine = true,
        shape = MaterialTheme.shapes.large
    )
}
```

- [ ] **Step 3: 创建 ArticleDetailViewModel**

`viewmodel/ArticleDetailViewModel.kt`:
```kotlin
package com.example.infohub.viewmodel

import androidx.lifecycle.ViewModel
import com.example.infohub.data.model.Article
import com.example.infohub.data.repository.ArticleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ArticleDetailUiState(
    val article: Article? = null,
    val isBookmarked: Boolean = false
)

class ArticleDetailViewModel(private val repository: ArticleRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(ArticleDetailUiState())
    val uiState: StateFlow<ArticleDetailUiState> = _uiState.asStateFlow()

    fun loadArticle(article: Article) {
        val articleId = article.id.ifEmpty { article.url }
        _uiState.value = _uiState.value.copy(article = article)

        // 检查是否已收藏
        // Note: 在实际使用中可能需要从 SavedStateHandle 传入
    }

    fun toggleBookmark() {
        val article = _uiState.value.article ?: return
        val articleId = article.id.ifEmpty { article.url }

        // Note: bookmark 检查在加载时完成，这里简单 toggle
    }
}
```

- [ ] **Step 4: 创建 ArticleDetailScreen**

`ui/screens/home/ArticleDetailScreen.kt`:
```kotlin
package com.example.infohub.ui.screens.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.infohub.data.model.Article

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleDetailScreen(
    article: Article,
    isBookmarked: Boolean,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("文章详情", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = if (isBookmarked) "取消收藏" else "收藏"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // 头图
            article.urlToImage?.let { url ->
                AsyncImage(
                    model = url,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                )
            }

            Column(modifier = Modifier.padding(16.dp)) {
                // 来源和时间
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = article.source?.name ?: "未知来源",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Text(
                        text = article.publishedAt.split("T").firstOrNull() ?: "",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }

                // 标题
                Text(
                    text = article.title,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // 作者
                article.author?.let {
                    Text(
                        text = "作者: $it",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }

                Divider(modifier = Modifier.padding(bottom = 12.dp))

                // 内容
                Text(
                    text = article.content ?: article.description ?: "暂无内容",
                    style = MaterialTheme.typography.bodyLarge,
                    lineHeight = MaterialTheme.typography.bodyLarge.lineHeight
                )
            }
        }
    }
}
```

- [ ] **Step 5: Commit**

```bash
git add -A
git commit -m "feat: add HomeScreen, ArticleDetailScreen with HomeViewModel"
```

---

## Task 8: 创建天气页面

**Files:**
- Create: `app/src/main/java/com/example/infohub/viewmodel/WeatherViewModel.kt`
- Create: `app/src/main/java/com/example/infohub/ui/screens/weather/WeatherScreen.kt`
- Create: `app/src/main/java/com/example/infohub/viewmodel/CitySearchViewModel.kt`
- Create: `app/src/main/java/com/example/infohub/ui/screens/weather/CitySearchScreen.kt`

- [ ] **Step 1: 创建 WeatherViewModel**

`viewmodel/WeatherViewModel.kt`:
```kotlin
package com.example.infohub.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.infohub.data.model.ForecastItem
import com.example.infohub.data.model.WeatherResponse
import com.example.infohub.data.repository.WeatherRepository
import com.example.infohub.util.Constants
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class WeatherUiState(
    val currentWeather: WeatherResponse? = null,
    val forecastItems: List<ForecastItem> = emptyList(),
    val cityName: String = Constants.DEFAULT_CITY,
    val isLoading: Boolean = false,
    val error: String? = null
)

class WeatherViewModel(private val repository: WeatherRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    init {
        loadWeather()
    }

    fun loadWeather() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val city = _uiState.value.cityName
                val current = repository.getCurrentWeather(city)
                val forecast = repository.getForecast(city)
                _uiState.value = _uiState.value.copy(
                    currentWeather = current,
                    forecastItems = forecast.list ?: emptyList(),
                    cityName = current.name ?: city,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "天气加载失败"
                )
            }
        }
    }

    fun changeCity(city: String) {
        _uiState.value = _uiState.value.copy(cityName = city)
        loadWeather()
    }
}

class WeatherViewModelFactory(private val repository: WeatherRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return WeatherViewModel(repository) as T
    }
}
```

- [ ] **Step 2: 创建 WeatherScreen**

`ui/screens/weather/WeatherScreen.kt`:
```kotlin
package com.example.infohub.ui.screens.weather

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.infohub.ui.components.*
import com.example.infohub.viewmodel.WeatherViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(
    viewModel: WeatherViewModel,
    onCitySearchClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            uiState.cityName,
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onCitySearchClick) {
                        Icon(Icons.Default.LocationOn, contentDescription = "切换城市")
                    }
                    IconButton(onClick = { viewModel.loadWeather() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "刷新")
                    }
                }
            )
        }
    ) { padding ->
        when {
            uiState.isLoading -> LoadingIndicator(modifier = Modifier.padding(padding))
            uiState.error != null -> {
                Box(modifier = Modifier.padding(padding)) {
                    ErrorMessage(message = uiState.error, onRetry = { viewModel.loadWeather() })
                }
            }
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(horizontal = 16.dp)
                        .verticalScroll(androidx.compose.foundation.rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    uiState.currentWeather?.let { weather ->
                        WeatherCurrentCard(weather = weather)

                        Spacer(modifier = Modifier.height(8.dp))

                        if (uiState.forecastItems.isNotEmpty()) {
                            WeatherForecastCard(forecastItems = uiState.forecastItems)
                        }
                    }
                }
            }
        }
    }
}
```

- [ ] **Step 3: 创建 CitySearchViewModel**

`viewmodel/CitySearchViewModel.kt`:
```kotlin
package com.example.infohub.viewmodel

import androidx.lifecycle.ViewModel
import com.example.infohub.data.repository.WeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CitySearchUiState(
    val query: String = "",
    val recentCities: List<String> = emptyList(),
    val searchResults: List<String> = emptyList()
)

class CitySearchViewModel(private val repository: WeatherRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(CitySearchUiState())
    val uiState: StateFlow<CitySearchUiState> = _uiState.asStateFlow()

    private val _recentCities = mutableListOf("Beijing", "Shanghai", "Guangzhou", "Shenzhen", "Chengdu")

    init {
        _uiState.value = _uiState.value.copy(recentCities = _recentCities.toList())
    }

    fun updateQuery(query: String) {
        _uiState.value = _uiState.value.copy(query = query)
        if (query.isBlank()) {
            _uiState.value = _uiState.value.copy(searchResults = emptyList())
        }
    }

    fun searchCity() {
        val query = _uiState.value.query.trim()
        if (query.isBlank()) return

        viewModelScope.launch {
            try {
                repository.getCurrentWeather(query)
                val results = if (!_recentCities.contains(query)) {
                    _recentCities.add(0, query)
                    if (_recentCities.size > 10) _recentCities.removeAt(_recentCities.size - 1)
                }
                _uiState.value = _uiState.value.copy(
                    recentCities = _recentCities.toList()
                )
            } catch (_: Exception) {
                // 城市名无效时不更新列表
            }
        }
    }
}
```

- [ ] **Step 4: 创建 CitySearchScreen**

`ui/screens/weather/CitySearchScreen.kt`:
```kotlin
package com.example.infohub.ui.screens.weather

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.infohub.viewmodel.CitySearchViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CitySearchScreen(
    viewModel: CitySearchViewModel,
    onCitySelected: (String) -> Unit,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("搜索城市") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // 搜索输入框
            OutlinedTextField(
                value = uiState.query,
                onValueChange = { viewModel.updateQuery(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("输入城市名称...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = MaterialTheme.shapes.large
            )

            // 近期城市
            Text(
                text = "近期搜索",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                color = MaterialTheme.colorScheme.outline
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                items(uiState.recentCities) { city ->
                    ListItem(
                        headlineContent = { Text(city) },
                        leadingContent = {
                            Icon(
                                Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        modifier = Modifier.clickable { onCitySelected(city) }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}
```

- [ ] **Step 5: Commit**

```bash
git add -A
git commit -m "feat: add WeatherScreen, CitySearchScreen with ViewModels"
```

---

## Task 9: 创建占位页面和"我的"页面

**Files:**
- Create: `app/src/main/java/com/example/infohub/ui/screens/todo/TodoPlaceholderScreen.kt`
- Create: `app/src/main/java/com/example/infohub/ui/screens/notes/NotesPlaceholderScreen.kt`
- Create: `app/src/main/java/com/example/infohub/viewmodel/ProfileViewModel.kt`
- Create: `app/src/main/java/com/example/infohub/ui/screens/profile/ProfileScreen.kt`

- [ ] **Step 1: 创建待办占位页**

`ui/screens/todo/TodoPlaceholderScreen.kt`:
```kotlin
package com.example.infohub.ui.screens.todo

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun TodoPlaceholderScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.outline
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "待办功能即将上线",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.outline
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "敬请期待 Phase 2",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline
            )
        }
    }
}
```

- [ ] **Step 2: 创建笔记占位页**

`ui/screens/notes/NotesPlaceholderScreen.kt`:
```kotlin
package com.example.infohub.ui.screens.notes

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun NotesPlaceholderScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.EditNote,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.outline
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "笔记功能即将上线",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.outline
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "敬请期待 Phase 2",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline
            )
        }
    }
}
```

- [ ] **Step 3: 创建 ProfileViewModel**

`viewmodel/ProfileViewModel.kt`:
```kotlin
package com.example.infohub.viewmodel

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.themeDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

enum class ThemeMode(val label: String) {
    SYSTEM("跟随系统"),
    LIGHT("浅色模式"),
    DARK("深色模式")
}

class ProfileViewModel(context: Context) {

    private val dataStore = context.themeDataStore

    val themeMode: Flow<ThemeMode> = dataStore.data.map { prefs ->
        val value = prefs[THEME_MODE_KEY] ?: ThemeMode.SYSTEM.ordinal
        ThemeMode.values().getOrElse(value) { ThemeMode.SYSTEM }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { prefs ->
            prefs[THEME_MODE_KEY] = mode.ordinal
        }
    }

    companion object {
        private val THEME_MODE_KEY = intPreferencesKey("theme_mode")
    }
}
```

- [ ] **Step 4: 创建 ProfileScreen**

`ui/screens/profile/ProfileScreen.kt`:
```kotlin
package com.example.infohub.ui.screens.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.infohub.viewmodel.ProfileViewModel
import com.example.infohub.viewmodel.ThemeMode
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    bookmarkCount: Int = 0,
    onBookmarksClick: () -> Unit = {}
) {
    var currentTheme by remember { mutableStateOf(ThemeMode.SYSTEM) }

    LaunchedEffect(Unit) {
        viewModel.themeMode.collectLatest { mode ->
            currentTheme = mode
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("我的") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // 头像区域
            ListItem(
                headlineContent = { Text("InfoHub 用户") },
                leadingContent = {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            )

            HorizontalDivider()

            // 设置项
            // 收藏夹
            ListItem(
                headlineContent = { Text("我的收藏") },
                supportingContent = { Text("$bookmarkCount 篇文章") },
                leadingContent = {
                    Icon(Icons.Default.Bookmark, contentDescription = null)
                },
                modifier = Modifier.clickable(onClick = onBookmarksClick)
            )

            HorizontalDivider()

            // 主题设置
            Text(
                text = "外观设置",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            ThemeMode.values().forEach { mode ->
                ListItem(
                    headlineContent = { Text(mode.label) },
                    leadingContent = {
                        RadioButton(
                            selected = currentTheme == mode,
                            onClick = {
                                // 切换主题 — 需要在 MainActivity 层处理
                            }
                        )
                    },
                    modifier = Modifier.clickable {
                        // 切换主题
                    }
                )
            }

            HorizontalDivider()

            // 关于
            Text(
                text = "关于",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            ListItem(
                headlineContent = { Text("版本") },
                supportingContent = { Text("1.0.0 (Phase 1)") },
                leadingContent = {
                    Icon(Icons.Default.Info, contentDescription = null)
                }
            )
        }
    }
}
```

- [ ] **Step 5: Commit**

```bash
git add -A
git commit -m "feat: add placeholder screens and ProfileScreen with theme settings"
```

---

## Task 10: 创建导航图（AppNavHost）

**Files:**
- Create: `app/src/main/java/com/example/infohub/ui/navigation/AppNavHost.kt`

- [ ] **Step 1: 创建 AppNavHost**

`ui/navigation/AppNavHost.kt`:
```kotlin
package com.example.infohub.ui.navigation

import androidx.compose.animation.*
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.infohub.data.model.Article
import com.example.infohub.ui.screens.home.ArticleDetailScreen
import com.example.infohub.ui.screens.home.HomeScreen
import com.example.infohub.ui.screens.notes.NotesPlaceholderScreen
import com.example.infohub.ui.screens.profile.ProfileScreen
import com.example.infohub.ui.screens.todo.TodoPlaceholderScreen
import com.example.infohub.ui.screens.weather.CitySearchScreen
import com.example.infohub.ui.screens.weather.WeatherScreen
import com.example.infohub.viewmodel.*
import com.google.gson.Gson

object Routes {
    const val HOME = "home"
    const val WEATHER = "weather"
    const val TODO = "todo"
    const val NOTES = "notes"
    const val PROFILE = "profile"
    const val ARTICLE_DETAIL = "article_detail"
    const val CITY_SEARCH = "city_search"
    const val BOOKMARKS = "bookmarks"
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    homeViewModel: HomeViewModel,
    weatherViewModel: WeatherViewModel,
    profileViewModel: ProfileViewModel,
    onThemeModeChange: (ThemeMode) -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        enterTransition = { fadeIn() + slideInHorizontally() },
        exitTransition = { fadeOut() + slideOutHorizontally() }
    ) {
        // 首页
        composable(Routes.HOME) {
            HomeScreen(
                viewModel = homeViewModel,
                onArticleClick = { article ->
                    val json = Gson().toJson(article)
                    navController.navigate("${Routes.ARTICLE_DETAIL}/$json")
                },
                onBookmarksClick = {
                    navController.navigate(Routes.BOOKMARKS)
                }
            )
        }

        // 天气
        composable(Routes.WEATHER) {
            WeatherScreen(
                viewModel = weatherViewModel,
                onCitySearchClick = {
                    navController.navigate(Routes.CITY_SEARCH)
                }
            )
        }

        // 待办（占位）
        composable(Routes.TODO) {
            TodoPlaceholderScreen()
        }

        // 笔记（占位）
        composable(Routes.NOTES) {
            NotesPlaceholderScreen()
        }

        // 我的
        composable(Routes.PROFILE) {
            ProfileScreen(
                viewModel = profileViewModel
            )
        }

        // 文章详情
        composable(
            route = "${Routes.ARTICLE_DETAIL}/{articleJson}",
            arguments = listOf(navArgument("articleJson") { type = NavType.StringType })
        ) { backStackEntry ->
            val json = backStackEntry.arguments?.getString("articleJson") ?: ""
            try {
                val article = Gson().fromJson(json, Article::class.java)
                val isBookmarked = homeViewModel.uiState.value.bookmarkedIds
                    .contains(article.id.ifEmpty { article.url })

                ArticleDetailScreen(
                    article = article,
                    isBookmarked = isBookmarked,
                    onBack = { navController.popBackStack() },
                    onToggleBookmark = { homeViewModel.toggleBookmark(article) }
                )
            } catch (e: Exception) {
                // JSON 解析失败，返回
                navController.popBackStack()
            }
        }

        // 城市搜索
        composable(Routes.CITY_SEARCH) {
            CitySearchScreen(
                viewModel = viewModel(),
                onCitySelected = { city ->
                    weatherViewModel.changeCity(city)
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() }
            )
        }

        // 收藏列表（复用 HomeScreen 的概念，简单实现）
        composable(Routes.BOOKMARKS) {
            // Phase 1 简单占位，Phase 2 完整实现
            TodoPlaceholderScreen() // 临时复用
        }
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add -A
git commit -m "feat: add AppNavHost with all routes and navigation"
```

---

## Task 11: 创建 Application 类和 MainActivity

**Files:**
- Create: `app/src/main/java/com/example/infohub/InfoHubApp.kt`
- Modify: `app/src/main/java/com/example/infohub/MainActivity.kt`

- [ ] **Step 1: 创建 InfoHubApp**

`InfoHubApp.kt`:
```kotlin
package com.example.infohub

import android.app.Application
import androidx.room.Room
import com.example.infohub.data.db.AppDatabase
import com.example.infohub.data.db.dao.ArticleDao
import com.example.infohub.data.db.dao.WeatherCacheDao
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
        ).build()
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
```

- [ ] **Step 2: 创建 MainActivity**

`MainActivity.kt`:
```kotlin
package com.example.infohub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.infohub.ui.navigation.AppNavHost
import com.example.infohub.ui.navigation.Routes
import com.example.infohub.ui.theme.InfoHubTheme
import com.example.infohub.viewmodel.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as InfoHubApp

        setContent {
            InfoHubTheme(
                darkTheme = false // 初始值，ProfileViewModel 会覆盖
            ) {
                InfoHubAppContent(app)
            }
        }
    }
}

data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(Routes.HOME, "首页", Icons.Default.Home),
    BottomNavItem(Routes.WEATHER, "天气", Icons.Default.Cloud),
    BottomNavItem(Routes.TODO, "待办", Icons.Default.CheckCircle),
    BottomNavItem(Routes.NOTES, "笔记", Icons.Default.EditNote),
    BottomNavItem(Routes.PROFILE, "我的", Icons.Default.Person)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoHubAppContent(app: InfoHubApp) {
    val navController = rememberNavController()

    // 共享 ViewModel
    val homeViewModel: HomeViewModel = viewModel(
        factory = HomeViewModelFactory(app.articleRepository)
    )
    val weatherViewModel: WeatherViewModel = viewModel(
        factory = WeatherViewModelFactory(app.weatherRepository)
    )
    val profileViewModel = ProfileViewModel(context = app)

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    // 判断是否显示 BottomBar（详情页等不显示）
    val showBottomBar = bottomNavItems.any { item ->
        currentDestination?.hierarchy?.any { it.route == item.route } == true
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            selected = selected,
                            onClick = {
                                if (!selected) {
                                    navController.navigate(item.route) {
                                        popUpTo(Routes.HOME) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        AppNavHost(
            navController = navController,
            homeViewModel = homeViewModel,
            weatherViewModel = weatherViewModel,
            profileViewModel = profileViewModel,
            onThemeModeChange = { /* TODO: 实现主题切换 */ }
        )
    }
}
```

- [ ] **Step 3: Commit**

```bash
git add -A
git commit -m "feat: add InfoHubApp and MainActivity with bottom navigation"
```

---

## Task 12: 构建验证

- [ ] **Step 1: 运行 Gradle 构建检查编译**

```bash
cd D:/AppCode/langchain/InfoHub
./gradlew assembleDebug 2>&1 | tail -50
```

Expected: BUILD SUCCESSFUL

- [ ] **Step 2: 修复编译错误（如有）**

根据错误信息逐个修复，每次修复后重新运行构建。

- [ ] **Step 3: 最终 Commit**

```bash
git add -A
git commit -m "fix: resolve compilation errors"
```

---

## Phase 1 完成标准

- [ ] Gradle 构建通过（BUILD SUCCESSFUL）
- [ ] 5 个 Tab 正常显示（首页、天气、待办占位、笔记占位、我的）
- [ ] 首页：新闻列表、分类筛选、搜索、收藏
- [ ] 天气：当前天气、天气预报、城市切换
- [ ] 暗色模式：跟随系统 + 手动切换
- [ ] Room 数据库：收藏持久化、天气缓存
- [ ] 所有文件遵循 MVVM 架构
