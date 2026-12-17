package com.example.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class HourlyWeatherItem(
    val isoTime: String,
    val temperature: Double,
    val weatherCode: Int,
    val isDay: Boolean,
    val precipitationProbability: Int
)

@JsonClass(generateAdapter = true)
data class DailyWeatherItem(
    val isoDate: String,
    val weatherCode: Int,
    val maxTemp: Double,
    val minTemp: Double,
    val precipitationProbability: Int,
    val uvIndexMax: Double,
    val sunriseIso: String,
    val sunsetIso: String
)

@JsonClass(generateAdapter = true)
data class CityWeatherForecast(
    val cityId: String,
    val cityNameFa: String,
    val currentTimeIso: String,
    val currentTemp: Double,
    val apparentTemp: Double,
    val humidity: Int,
    val windSpeedKmh: Double,
    val surfacePressureHpa: Double,
    val visibilityMeters: Double,
    val weatherCode: Int,
    val isDay: Boolean,
    val todayMaxTemp: Double,
    val todayMinTemp: Double,
    val todayUvMax: Double,
    val todayPrecipitationProb: Int,
    val sunriseIso: String,
    val sunsetIso: String,
    val hourlyNext24: List<HourlyWeatherItem>,
    val daily7Days: List<DailyWeatherItem>,
    val fetchedAtEpochMillis: Long
)
