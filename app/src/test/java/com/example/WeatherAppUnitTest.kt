package com.example

import com.example.data.IranCities
import com.example.data.WeatherRepository
import com.example.data.model.CityWeatherForecast
import com.example.data.remote.CurrentWeatherDto
import com.example.data.remote.DailyWeatherDto
import com.example.data.remote.HourlyWeatherDto
import com.example.data.remote.OpenMeteoApi
import com.example.data.remote.OpenMeteoResponse
import com.example.util.PersianUtils
import com.example.util.WeatherConditionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WeatherAppUnitTest {

    @Test
    fun `jalali conversion handles Nowruz and leap years accurately`() {
        val nowruz1403 = PersianUtils.gregorianToJalali(2024, 3, 20)
        assertEquals(1403, nowruz1403.year)
        assertEquals(1, nowruz1403.month)
        assertEquals(1, nowruz1403.day)
        assertEquals("فروردین", nowruz1403.monthNameFa)

        val nowruz1404 = PersianUtils.gregorianToJalali(2025, 3, 21)
        assertEquals(1404, nowruz1404.year)
        assertEquals(1, nowruz1404.month)
        assertEquals(1, nowruz1404.day)

        val azar1405 = PersianUtils.gregorianToJalali(2026, 12, 17)
        assertEquals(1405, azar1405.year)
        assertEquals(9, azar1405.month)
        assertEquals(26, azar1405.day)
        assertEquals("آذر", azar1405.monthNameFa)
        assertEquals("پنج‌شنبه", azar1405.dayOfWeekNameFa)
    }

    @Test
    fun `persian digits and temperature formatting work for positive and negative values`() {
        assertEquals("۲۴°", PersianUtils.formatTemperature(24.2))
        assertEquals("−۳°", PersianUtils.formatTemperature(-2.8))
        assertEquals("۰°", PersianUtils.formatTemperature(0.0))
        assertEquals("۱۴:۳۰", PersianUtils.extractHourFa("2026-12-17T14:30"))
    }

    @Test
    fun `iranian cities catalog contains at least 33 unique cities with Tehran default`() {
        assertTrue(IranCities.all.size >= 33)
        assertEquals("tehran", IranCities.defaultCity.id)
        assertEquals("تهران", IranCities.defaultCity.nameFa)
        val uniqueIds = IranCities.all.map { it.id }.toSet()
        assertEquals(IranCities.all.size, uniqueIds.size)
        assertTrue(IranCities.all.all { it.latitude in 24.0..40.0 && it.longitude in 44.0..64.0 })
    }

    @Test
    fun `weather mapping slices next 24 hours from current time and 7 daily forecasts`() {
        val hourlyTimes = (0 until 48).map { h ->
            val day = if (h < 24) 17 else 18
            val hour = (h % 24).toString().padStart(2, '0')
            "2026-12-${day}T$hour:00"
        }
        val response = OpenMeteoResponse(
            current = CurrentWeatherDto(
                time = "2026-12-17T10:15",
                temperature2m = 13.4,
                relativeHumidity2m = 48,
                apparentTemperature = 11.8,
                isDay = 1,
                weatherCode = 2,
                surfacePressure = 890.0,
                windSpeed10m = 14.2,
                visibility = 18000.0
            ),
            hourly = HourlyWeatherDto(
                time = hourlyTimes,
                temperature2m = List(48) { it.toDouble() },
                weatherCode = List(48) { 2 },
                isDay = List(48) { 1 },
                precipitationProbability = List(48) { 20 }
            ),
            daily = DailyWeatherDto(
                time = (17..23).map { "2026-12-$it" },
                weatherCode = List(7) { 0 },
                temperature2mMax = List(7) { 16.0 },
                temperature2mMin = List(7) { 5.0 },
                sunrise = List(7) { "2026-12-17T07:05" },
                sunset = List(7) { "2026-12-17T16:52" },
                uvIndexMax = List(7) { 3.5 },
                precipitationProbabilityMax = List(7) { 10 }
            )
        )

        val mapped = WeatherRepository.mapResponseToForecast(
            city = IranCities.defaultCity,
            response = response,
            fetchedAtMillis = 1_700_000_000_000L
        )

        assertEquals(24, mapped.hourlyNext24.size)
        assertEquals("2026-12-17T10:00", mapped.hourlyNext24.first().isoTime)
        assertEquals(7, mapped.daily7Days.size)
        assertEquals(WeatherConditionType.PARTLY_CLOUDY, PersianUtils.weatherCodeToConditionType(mapped.weatherCode))

        val moshi = OpenMeteoApi.createMoshi()
        val adapter = moshi.adapter(CityWeatherForecast::class.java)
        val roundTrip = adapter.fromJson(adapter.toJson(mapped))
        assertNotNull(roundTrip)
        assertEquals(mapped.cityId, roundTrip?.cityId)
        assertEquals(mapped.daily7Days.size, roundTrip?.daily7Days?.size)
    }
}
