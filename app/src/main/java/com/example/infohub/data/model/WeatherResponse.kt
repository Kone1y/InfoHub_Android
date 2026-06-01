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
