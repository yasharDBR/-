package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.util.WeatherConditionType

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

data class WeatherThemeColors(
    val gradientTop: Color,
    val gradientMiddle: Color,
    val gradientBottom: Color,
    val accent: Color,
    val cardSurface: Color,
    val cardBorder: Color,
    val subtleText: Color,
    val warningBannerBg: Color,
    val warningBannerBorder: Color
)

fun paletteForCondition(
    condition: WeatherConditionType,
    isDay: Boolean
): WeatherThemeColors {
    return when {
        condition == WeatherConditionType.CLEAR && isDay -> WeatherThemeColors(
            gradientTop = Color(0xFF0C3B78),
            gradientMiddle = Color(0xFF1A66B4),
            gradientBottom = Color(0xFF4CA5E4),
            accent = Color(0xFFFFD166),
            cardSurface = Color(0x2BFFFFFF),
            cardBorder = Color(0x47FFFFFF),
            subtleText = Color(0xFFE3F2FD),
            warningBannerBg = Color(0x38FFB703),
            warningBannerBorder = Color(0x88FFD166)
        )

        condition == WeatherConditionType.CLEAR && !isDay -> WeatherThemeColors(
            gradientTop = Color(0xFF060D21),
            gradientMiddle = Color(0xFF102042),
            gradientBottom = Color(0xFF1E3766),
            accent = Color(0xFFBFD7FF),
            cardSurface = Color(0x1EFFFFFF),
            cardBorder = Color(0x36FFFFFF),
            subtleText = Color(0xFFCBD9F2),
            warningBannerBg = Color(0x33F59E0B),
            warningBannerBorder = Color(0x7AFBBF24)
        )

        condition == WeatherConditionType.PARTLY_CLOUDY && isDay -> WeatherThemeColors(
            gradientTop = Color(0xFF1B4B7A),
            gradientMiddle = Color(0xFF3373A5),
            gradientBottom = Color(0xFF609AC3),
            accent = Color(0xFFFFDC73),
            cardSurface = Color(0x28FFFFFF),
            cardBorder = Color(0x44FFFFFF),
            subtleText = Color(0xFFE1EEF8),
            warningBannerBg = Color(0x38FFB703),
            warningBannerBorder = Color(0x88FFD166)
        )

        condition == WeatherConditionType.PARTLY_CLOUDY && !isDay -> WeatherThemeColors(
            gradientTop = Color(0xFF0D172B),
            gradientMiddle = Color(0xFF1B2E4D),
            gradientBottom = Color(0xFF2D4870),
            accent = Color(0xFFA7C7E7),
            cardSurface = Color(0x20FFFFFF),
            cardBorder = Color(0x38FFFFFF),
            subtleText = Color(0xFFD0DEEE),
            warningBannerBg = Color(0x33F59E0B),
            warningBannerBorder = Color(0x7AFBBF24)
        )

        condition == WeatherConditionType.CLOUDY || condition == WeatherConditionType.FOG -> WeatherThemeColors(
            gradientTop = if (isDay) Color(0xFF2D4053) else Color(0xFF131D27),
            gradientMiddle = if (isDay) Color(0xFF476076) else Color(0xFF223140),
            gradientBottom = if (isDay) Color(0xFF6C859B) else Color(0xFF324558),
            accent = Color(0xFFB8D4E8),
            cardSurface = Color(0x24FFFFFF),
            cardBorder = Color(0x3DFFFFFF),
            subtleText = Color(0xFFDCE6EE),
            warningBannerBg = Color(0x36F59E0B),
            warningBannerBorder = Color(0x80FBBF24)
        )

        condition == WeatherConditionType.DRIZZLE || condition == WeatherConditionType.RAIN -> WeatherThemeColors(
            gradientTop = if (isDay) Color(0xFF122C42) else Color(0xFF091826),
            gradientMiddle = if (isDay) Color(0xFF1F496B) else Color(0xFF122C44),
            gradientBottom = if (isDay) Color(0xFF31668B) else Color(0xFF1D405E),
            accent = Color(0xFF64DFDF),
            cardSurface = Color(0x22FFFFFF),
            cardBorder = Color(0x3CFFFFFF),
            subtleText = Color(0xFFD3EBF5),
            warningBannerBg = Color(0x36F59E0B),
            warningBannerBorder = Color(0x80FBBF24)
        )

        condition == WeatherConditionType.SNOW -> WeatherThemeColors(
            gradientTop = if (isDay) Color(0xFF29496B) else Color(0xFF15273B),
            gradientMiddle = if (isDay) Color(0xFF446D94) else Color(0xFF223D59),
            gradientBottom = if (isDay) Color(0xFF709AC0) else Color(0xFF35587B),
            accent = Color(0xFFE0F4FF),
            cardSurface = Color(0x2BFFFFFF),
            cardBorder = Color(0x4DFFFFFF),
            subtleText = Color(0xFFEAF6FF),
            warningBannerBg = Color(0x38F59E0B),
            warningBannerBorder = Color(0x88FCD34D)
        )

        else -> WeatherThemeColors( // THUNDERSTORM
            gradientTop = Color(0xFF110E24),
            gradientMiddle = Color(0xFF221D45),
            gradientBottom = Color(0xFF352D66),
            accent = Color(0xFFFFE066),
            cardSurface = Color(0x22FFFFFF),
            cardBorder = Color(0x3DFFFFFF),
            subtleText = Color(0xFFDAD4F5),
            warningBannerBg = Color(0x38F59E0B),
            warningBannerBorder = Color(0x88FFE066)
        )
    }
}
