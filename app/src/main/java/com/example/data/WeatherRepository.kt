package com.example.data

import com.example.data.local.WeatherPreferencesStore
import com.example.data.model.CityWeatherForecast
import com.example.data.model.DailyWeatherItem
import com.example.data.model.HourlyWeatherItem
import com.example.data.remote.OpenMeteoApi
import com.example.data.remote.OpenMeteoResponse
import kotlinx.coroutines.flow.Flow
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

data class WeatherFetchResult(
    val forecast: CityWeatherForecast?,
    val isOfflineFallback: Boolean,
    val statusMessageFa: String?
)

class WeatherRepository(
    private val api: OpenMeteoApi,
    private val store: WeatherPreferencesStore
) {
    val selectedCityId: Flow<String> = store.selectedCityId
    val favoriteCityIds: Flow<Set<String>> = store.favoriteCityIds

    suspend fun selectCity(cityId: String) {
        store.saveSelectedCityId(cityId)
    }

    suspend fun toggleFavorite(cityId: String) {
        store.toggleFavoriteCity(cityId)
    }

    suspend fun getCachedWeather(cityId: String): CityWeatherForecast? {
        return store.getCachedWeather(cityId)
    }

    suspend fun fetchWeather(city: IranianCity): WeatherFetchResult {
        return try {
            val response = api.getForecast(
                latitude = city.latitude,
                longitude = city.longitude
            )
            val mapped = mapResponseToForecast(city, response, System.currentTimeMillis())
            store.saveCachedWeather(city.id, mapped)
            WeatherFetchResult(
                forecast = mapped,
                isOfflineFallback = false,
                statusMessageFa = null
            )
        } catch (e: Exception) {
            val cached = store.getCachedWeather(city.id)
            val errorReason = when (e) {
                is UnknownHostException -> "اتصال اینترنت برقرار نیست."
                is SocketTimeoutException -> "پاسخی از سرور هواشناسی دریافت نشد (پایان زمان انتظار)."
                is IOException -> "خطا در ارتباط با شبکه رخ داد."
                else -> "دریافت اطلاعات جوی با خطا مواجه شد."
            }
            if (cached != null) {
                WeatherFetchResult(
                    forecast = cached,
                    isOfflineFallback = true,
                    statusMessageFa = "$errorReason آخرین داده‌های ذخیره‌شده نمایش داده می‌شود."
                )
            } else {
                WeatherFetchResult(
                    forecast = null,
                    isOfflineFallback = true,
                    statusMessageFa = "$errorReason لطفاً اتصال اینترنت خود را بررسی کرده و دوباره تلاش کنید."
                )
            }
        }
    }

    companion object {
        fun mapResponseToForecast(
            city: IranianCity,
            response: OpenMeteoResponse,
            fetchedAtMillis: Long
        ): CityWeatherForecast {
            val current = response.current
            val hourly = response.hourly
            val daily = response.daily

            val currentTimeIso = current?.time ?: ""
            val currentHourPrefix = currentTimeIso.take(13) // "YYYY-MM-DDTHH"

            val hourlyItems = buildList {
                if (hourly != null) {
                    val count = minOf(
                        hourly.time.size,
                        hourly.temperature2m.size,
                        hourly.weatherCode.size
                    )
                    val startIndex = hourly.time.indexOfFirst { it >= currentHourPrefix }
                        .let { if (it >= 0) it else 0 }
                    val endIndex = minOf(count, startIndex + 24)
                    for (i in startIndex until endIndex) {
                        add(
                            HourlyWeatherItem(
                                isoTime = hourly.time[i],
                                temperature = hourly.temperature2m[i],
                                weatherCode = hourly.weatherCode[i],
                                isDay = (hourly.isDay.getOrNull(i) ?: 1) == 1,
                                precipitationProbability = hourly.precipitationProbability.getOrNull(i) ?: 0
                            )
                        )
                    }
                }
            }

            val dailyItems = buildList {
                if (daily != null) {
                    val count = minOf(
                        daily.time.size,
                        daily.weatherCode.size,
                        daily.temperature2mMax.size,
                        daily.temperature2mMin.size
                    )
                    for (i in 0 until minOf(count, 7)) {
                        add(
                            DailyWeatherItem(
                                isoDate = daily.time[i],
                                weatherCode = daily.weatherCode[i],
                                maxTemp = daily.temperature2mMax[i],
                                minTemp = daily.temperature2mMin[i],
                                precipitationProbability = daily.precipitationProbabilityMax.getOrNull(i) ?: 0,
                                uvIndexMax = daily.uvIndexMax.getOrNull(i) ?: 0.0,
                                sunriseIso = daily.sunrise.getOrNull(i) ?: "",
                                sunsetIso = daily.sunset.getOrNull(i) ?: ""
                            )
                        )
                    }
                }
            }

            val today = dailyItems.firstOrNull()

            return CityWeatherForecast(
                cityId = city.id,
                cityNameFa = city.nameFa,
                currentTimeIso = currentTimeIso,
                currentTemp = current?.temperature2m ?: 0.0,
                apparentTemp = current?.apparentTemperature ?: current?.temperature2m ?: 0.0,
                humidity = current?.relativeHumidity2m ?: 0,
                windSpeedKmh = current?.windSpeed10m ?: 0.0,
                surfacePressureHpa = current?.surfacePressure ?: 1013.0,
                visibilityMeters = current?.visibility ?: 10000.0,
                weatherCode = current?.weatherCode ?: 0,
                isDay = (current?.isDay ?: 1) == 1,
                todayMaxTemp = today?.maxTemp ?: (current?.temperature2m ?: 0.0),
                todayMinTemp = today?.minTemp ?: (current?.temperature2m ?: 0.0),
                todayUvMax = today?.uvIndexMax ?: 0.0,
                todayPrecipitationProb = today?.precipitationProbability ?: 0,
                sunriseIso = today?.sunriseIso ?: "",
                sunsetIso = today?.sunsetIso ?: "",
                hourlyNext24 = hourlyItems,
                daily7Days = dailyItems,
                fetchedAtEpochMillis = fetchedAtMillis
            )
        }
    }
}
