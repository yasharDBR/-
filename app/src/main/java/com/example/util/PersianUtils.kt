package com.example.util

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.roundToInt

enum class WeatherConditionType {
    CLEAR,
    PARTLY_CLOUDY,
    CLOUDY,
    FOG,
    DRIZZLE,
    RAIN,
    SNOW,
    THUNDERSTORM
}

data class JalaliDate(
    val year: Int,
    val month: Int,
    val day: Int,
    val dayOfWeekIndex: Int // 0 = Saturday (شنبه) ... 6 = Friday (جمعه)
) {
    val monthNameFa: String
        get() = PersianUtils.jalaliMonths[month - 1]

    val dayOfWeekNameFa: String
        get() = PersianUtils.persianWeekdays[dayOfWeekIndex]

    fun formattedFullFa(): String {
        return "$dayOfWeekNameFa، ${PersianUtils.toPersianDigits(day)} $monthNameFa ${PersianUtils.toPersianDigits(year)}"
    }

    fun formattedShortFa(): String {
        return "${PersianUtils.toPersianDigits(day)} $monthNameFa"
    }
}

object PersianUtils {

    val jalaliMonths = listOf(
        "فروردین",
        "اردیبهشت",
        "خرداد",
        "تیر",
        "مرداد",
        "شهریور",
        "مهر",
        "آبان",
        "آذر",
        "دی",
        "بهمن",
        "اسفند"
    )

    val persianWeekdays = listOf(
        "شنبه",
        "یکشنبه",
        "دوشنبه",
        "سه‌شنبه",
        "چهارشنبه",
        "پنج‌شنبه",
        "جمعه"
    )

    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    fun toPersianDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(persianDigits[ch - '0'])
            } else if (ch == '-') {
                sb.append('−')
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toPersianDigits(number: Int): String = toPersianDigits(number.toString())

    fun formatTemperature(tempCelsius: Double): String {
        val rounded = tempCelsius.roundToInt()
        return if (rounded < 0) {
            "−${toPersianDigits(-rounded)}°"
        } else {
            "${toPersianDigits(rounded)}°"
        }
    }

    fun formatSignedNumber(value: Int): String {
        return if (value < 0) "−${toPersianDigits(-value)}" else toPersianDigits(value)
    }

    fun formatWindSpeed(kmh: Double): String {
        return "${toPersianDigits(kmh.roundToInt())} کیلومتر/ساعت"
    }

    fun formatHumidity(percent: Int): String {
        return "${toPersianDigits(percent)}٪"
    }

    fun formatPrecipitationProb(percent: Int): String {
        return "${toPersianDigits(percent)}٪"
    }

    fun formatPressure(hpa: Double): String {
        return "${toPersianDigits(hpa.roundToInt())} هکتوپاسکال"
    }

    fun formatVisibilityKm(meters: Double): String {
        val km = (meters / 1000.0).roundToInt().coerceAtLeast(1)
        return "${toPersianDigits(km)} کیلومتر"
    }

    fun formatUvIndex(uv: Double): String {
        val rounded = (uv * 10).roundToInt() / 10.0
        val label = when {
            rounded < 3.0 -> "کم"
            rounded < 6.0 -> "متوسط"
            rounded < 8.0 -> "زیاد"
            rounded < 11.0 -> "بسیار زیاد"
            else -> "خطرناک"
        }
        val numStr = if (rounded % 1.0 == 0.0) {
            toPersianDigits(rounded.toInt())
        } else {
            toPersianDigits(rounded.toString().replace('.', '٫'))
        }
        return "$numStr ($label)"
    }

    fun extractHourFa(isoDateTime: String): String {
        // Expects "YYYY-MM-DDTHH:MM"
        val timePart = isoDateTime.substringAfter('T', "00:00")
        val hhmm = timePart.take(5)
        return toPersianDigits(hhmm)
    }

    fun extractTimeOnlyFa(isoDateTime: String): String {
        val timePart = isoDateTime.substringAfter('T', "")
        return if (timePart.length >= 5) toPersianDigits(timePart.take(5)) else "—"
    }

    fun gregorianToJalali(gYear: Int, gMonth: Int, gDay: Int): JalaliDate {
        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gMonth > 2) gYear + 1 else gYear
        var days = 355666 + (365 * gYear) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400) + gDay + gdm[gMonth - 1]
        var jy = -1595 + (33 * (days / 12053))
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + (days / 31)
            jd = 1 + (days % 31)
        } else {
            jm = 7 + ((days - 186) / 30)
            jd = 1 + ((days - 186) % 30)
        }

        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Tehran")).apply {
            clear()
            set(gYear, gMonth - 1, gDay, 12, 0, 0)
        }
        val persianDow = when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SATURDAY -> 0
            Calendar.SUNDAY -> 1
            Calendar.MONDAY -> 2
            Calendar.TUESDAY -> 3
            Calendar.WEDNESDAY -> 4
            Calendar.THURSDAY -> 5
            Calendar.FRIDAY -> 6
            else -> 0
        }

        return JalaliDate(year = jy, month = jm, day = jd, dayOfWeekIndex = persianDow)
    }

    fun parseIsoDateToJalali(isoDate: String): JalaliDate? {
        val dateOnly = isoDate.substringBefore('T')
        val parts = dateOnly.split('-')
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toIntOrNull() ?: return null
        if (m !in 1..12 || d !in 1..31) return null
        return gregorianToJalali(y, m, d)
    }

    fun formatIsoDateShortFa(isoDate: String): String {
        return parseIsoDateToJalali(isoDate)?.formattedShortFa() ?: toPersianDigits(isoDate)
    }

    fun formatIsoWeekdayFa(isoDate: String, index: Int): String {
        if (index == 0) return "امروز"
        if (index == 1) return "فردا"
        return parseIsoDateToJalali(isoDate)?.dayOfWeekNameFa ?: ""
    }

    fun formatTimestampTehranFa(epochMillis: Long): String {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Tehran")).apply {
            timeInMillis = epochMillis
        }
        val jalali = gregorianToJalali(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
        val hour = cal.get(Calendar.HOUR_OF_DAY).toString().padStart(2, '0')
        val minute = cal.get(Calendar.MINUTE).toString().padStart(2, '0')
        return "${jalali.formattedShortFa()}، ساعت ${toPersianDigits("$hour:$minute")}"
    }

    fun weatherCodeToPersianDescription(code: Int, isDay: Boolean = true): String {
        return when (code) {
            0 -> if (isDay) "آفتابی و صاف" else "آسمان صاف"
            1 -> "عمدتاً صاف"
            2 -> "نیمه‌ابری"
            3 -> "تمام‌ابری"
            45, 48 -> "مه‌آلود"
            51 -> "نم‌نم باران خفیف"
            53 -> "نم‌نم باران متوسط"
            55 -> "نم‌نم باران شدید"
            56, 57 -> "باران یخ‌زده خفیف"
            61 -> "باران خفیف"
            63 -> "باران متوسط"
            65 -> "باران شدید"
            66, 67 -> "باران یخ‌زده"
            71 -> "برف خفیف"
            73 -> "برف متوسط"
            75 -> "برف شدید"
            77 -> "دانه‌های برف"
            80 -> "رگبار خفیف"
            81 -> "رگبار متوسط"
            82 -> "رگبار شدید"
            85, 86 -> "رگبار برف"
            95 -> "رعد و برق"
            96, 99 -> "طوفان همراه با تگرگ"
            else -> "شرایط متغیر"
        }
    }

    fun weatherCodeToConditionType(code: Int): WeatherConditionType {
        return when (code) {
            0, 1 -> WeatherConditionType.CLEAR
            2 -> WeatherConditionType.PARTLY_CLOUDY
            3 -> WeatherConditionType.CLOUDY
            45, 48 -> WeatherConditionType.FOG
            51, 53, 55, 56, 57 -> WeatherConditionType.DRIZZLE
            61, 63, 65, 66, 67, 80, 81, 82 -> WeatherConditionType.RAIN
            71, 73, 75, 77, 85, 86 -> WeatherConditionType.SNOW
            95, 96, 99 -> WeatherConditionType.THUNDERSTORM
            else -> WeatherConditionType.PARTLY_CLOUDY
        }
    }
}
