package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.IranianCity
import com.example.data.model.CityWeatherForecast
import com.example.data.model.DailyWeatherItem
import com.example.data.model.HourlyWeatherItem
import com.example.ui.WeatherUiState
import com.example.ui.components.CitySelectorSheet
import com.example.ui.components.DynamicWeatherBackdrop
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassSectionHeader
import com.example.ui.components.TemperatureRangeBar
import com.example.ui.components.WeatherConditionIcon
import com.example.ui.theme.WeatherThemeColors
import com.example.ui.theme.paletteForCondition
import com.example.util.PersianUtils
import com.example.util.WeatherConditionType
import java.util.Calendar
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherDashboardScreen(
    uiState: WeatherUiState,
    onRefresh: () -> Unit,
    onOpenCitySelector: () -> Unit,
    onCloseCitySelector: () -> Unit,
    onSelectCity: (IranianCity) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit
) {
    val forecast = uiState.forecast
    val condition = forecast?.let { PersianUtils.weatherCodeToConditionType(it.weatherCode) }
        ?: WeatherConditionType.CLEAR
    val isDay = forecast?.isDay ?: true
    val targetPalette = paletteForCondition(condition, isDay)

    val topColor by animateColorAsState(targetPalette.gradientTop, tween(650), label = "top")
    val midColor by animateColorAsState(targetPalette.gradientMiddle, tween(650), label = "mid")
    val botColor by animateColorAsState(targetPalette.gradientBottom, tween(650), label = "bot")
    val accentColor by animateColorAsState(targetPalette.accent, tween(650), label = "accent")

    val animatedPalette = targetPalette.copy(
        gradientTop = topColor,
        gradientMiddle = midColor,
        gradientBottom = botColor,
        accent = accentColor
    )

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            DynamicWeatherBackdrop(
                condition = condition,
                isDay = isDay,
                gradientColors = listOf(
                    animatedPalette.gradientTop,
                    animatedPalette.gradientMiddle,
                    animatedPalette.gradientBottom
                )
            )

            PullToRefreshBox(
                isRefreshing = uiState.isRefreshing && forecast != null,
                onRefresh = onRefresh,
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val isWide = maxWidth >= 600.dp

                    LazyColumn(
                        modifier = Modifier
                            .widthIn(max = 760.dp)
                            .align(Alignment.TopCenter)
                            .fillMaxSize()
                            .navigationBarsPadding(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item(key = "top_bar") {
                            DashboardTopBar(
                                selectedCity = uiState.selectedCity,
                                isFavorite = uiState.favoriteCityIds.contains(uiState.selectedCity.id),
                                isRefreshing = uiState.isRefreshing,
                                palette = animatedPalette,
                                onOpenCitySelector = onOpenCitySelector,
                                onToggleFavorite = { onToggleFavorite(uiState.selectedCity.id) },
                                onRefresh = onRefresh
                            )
                        }

                        if (uiState.favoriteCities.isNotEmpty()) {
                            item(key = "favorite_strip") {
                                FavoriteCitiesRow(
                                    favoriteCities = uiState.favoriteCities,
                                    selectedCityId = uiState.selectedCity.id,
                                    palette = animatedPalette,
                                    onSelectCity = onSelectCity
                                )
                            }
                        }

                        item(key = "status_banner") {
                            AnimatedVisibility(
                                visible = uiState.statusMessageFa != null,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically()
                            ) {
                                uiState.statusMessageFa?.let { msg ->
                                    OfflineStatusBanner(
                                        message = msg,
                                        palette = animatedPalette,
                                        onRetry = onRefresh
                                    )
                                }
                            }
                        }

                        when {
                            uiState.isLoading && forecast == null -> {
                                item(key = "loading_state") {
                                    LoadingWeatherCard(
                                        cityNameFa = uiState.selectedCity.nameFa,
                                        palette = animatedPalette
                                    )
                                }
                            }

                            forecast == null -> {
                                item(key = "empty_error_state") {
                                    NoCacheErrorCard(
                                        errorMessage = uiState.statusMessageFa
                                            ?: stringResource(R.string.network_error_no_cache),
                                        palette = animatedPalette,
                                        onRetry = onRefresh,
                                        onSelectOtherCity = onOpenCitySelector
                                    )
                                }
                            }

                            else -> {
                                item(key = "hero_card") {
                                    HeroWeatherCard(
                                        city = uiState.selectedCity,
                                        forecast = forecast,
                                        isOfflineFallback = uiState.isOfflineFallback,
                                        palette = animatedPalette
                                    )
                                }

                                if (forecast.hourlyNext24.isNotEmpty()) {
                                    item(key = "hourly_strip") {
                                        HourlyForecastCard(
                                            hourlyItems = forecast.hourlyNext24,
                                            palette = animatedPalette
                                        )
                                    }
                                }

                                if (forecast.daily7Days.isNotEmpty()) {
                                    item(key = "daily_forecast") {
                                        DailyForecastCard(
                                            dailyItems = forecast.daily7Days,
                                            palette = animatedPalette
                                        )
                                    }
                                }

                                item(key = "details_grid") {
                                    WeatherMetricsGrid(
                                        forecast = forecast,
                                        isWide = isWide,
                                        palette = animatedPalette
                                    )
                                }

                                item(key = "footer_spacer") {
                                    Spacer(modifier = Modifier.height(12.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (uiState.isCitySheetOpen) {
        CitySelectorSheet(
            selectedCity = uiState.selectedCity,
            favoriteCityIds = uiState.favoriteCityIds,
            favoriteCities = uiState.favoriteCities,
            filteredCities = uiState.filteredCities,
            searchQuery = uiState.citySearchQuery,
            accentColor = animatedPalette.accent,
            onSearchQueryChange = onSearchQueryChange,
            onSelectCity = onSelectCity,
            onToggleFavorite = onToggleFavorite,
            onDismiss = onCloseCitySelector
        )
    }
}

@Composable
private fun DashboardTopBar(
    selectedCity: IranianCity,
    isFavorite: Boolean,
    isRefreshing: Boolean,
    palette: WeatherThemeColors,
    onOpenCitySelector: () -> Unit,
    onToggleFavorite: () -> Unit,
    onRefresh: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            modifier = Modifier
                .weight(1f, fill = false)
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(20.dp))
                .clickable(onClick = onOpenCitySelector)
                .testTag("city_selector_button"),
            shape = RoundedCornerShape(20.dp),
            color = palette.cardSurface,
            border = BorderStroke(1.dp, palette.cardBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = selectedCity.nameFa,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "استان ${selectedCity.provinceFa}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.subtleText.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = stringResource(R.string.open_city_selector),
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.testTag("favorite_toggle_button")
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                    contentDescription = stringResource(
                        if (isFavorite) R.string.remove_from_favorites else R.string.add_to_favorites
                    ),
                    tint = if (isFavorite) Color(0xFFFFD166) else Color.White
                )
            }

            IconButton(
                onClick = onRefresh,
                enabled = !isRefreshing,
                modifier = Modifier.testTag("refresh_button")
            ) {
                if (isRefreshing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = stringResource(R.string.refresh),
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun FavoriteCitiesRow(
    favoriteCities: List<IranianCity>,
    selectedCityId: String,
    palette: WeatherThemeColors,
    onSelectCity: (IranianCity) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(items = favoriteCities, key = { it.id }) { city ->
            val selected = city.id == selectedCityId
            Surface(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50))
                    .clickable { onSelectCity(city) }
                    .testTag("quick_city_chip_${city.id}"),
                shape = RoundedCornerShape(50),
                color = if (selected) palette.accent.copy(alpha = 0.28f) else palette.cardSurface,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (selected) palette.accent else palette.cardBorder
                )
            ) {
                Text(
                    text = city.nameFa,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun OfflineStatusBanner(
    message: String,
    palette: WeatherThemeColors,
    onRetry: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("offline_status_banner"),
        shape = RoundedCornerShape(18.dp),
        color = palette.warningBannerBg,
        border = BorderStroke(1.dp, palette.warningBannerBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.CloudOff,
                contentDescription = null,
                tint = Color(0xFFFFE082),
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
            TextButton(
                onClick = onRetry,
                modifier = Modifier.testTag("banner_retry_button")
            ) {
                Text(
                    text = stringResource(R.string.retry),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFFFFE082)
                )
            }
        }
    }
}

@Composable
private fun HeroWeatherCard(
    city: IranianCity,
    forecast: CityWeatherForecast,
    isOfflineFallback: Boolean,
    palette: WeatherThemeColors
) {
    val jalaliToday = PersianUtils.parseIsoDateToJalali(forecast.currentTimeIso) ?: run {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Tehran"))
        PersianUtils.gregorianToJalali(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }
    val condition = PersianUtils.weatherCodeToConditionType(forecast.weatherCode)
    val description = PersianUtils.weatherCodeToPersianDescription(forecast.weatherCode, forecast.isDay)

    GlassCard(
        palette = palette,
        cornerRadius = 28.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hero_weather_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = jalaliToday.formattedFullFa(),
                style = MaterialTheme.typography.titleMedium,
                color = palette.subtleText
            )
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
            ) {
                Text(
                    text = if (forecast.isDay) stringResource(R.string.day_label) else stringResource(R.string.night_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.accent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = PersianUtils.formatTemperature(forecast.currentTemp),
                    style = MaterialTheme.typography.displayLarge,
                    color = Color.White
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
            }

            WeatherConditionIcon(
                condition = condition,
                isDay = forecast.isDay,
                size = 96.dp
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "بیشینه: ${PersianUtils.formatTemperature(forecast.todayMaxTemp)}",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White
            )
            Text(
                text = "کمینه: ${PersianUtils.formatTemperature(forecast.todayMinTemp)}",
                style = MaterialTheme.typography.bodyLarge,
                color = palette.subtleText
            )
            Text(
                text = "${stringResource(R.string.feels_like)}: ${PersianUtils.formatTemperature(forecast.apparentTemp)}",
                style = MaterialTheme.typography.bodyLarge,
                color = palette.subtleText
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${stringResource(R.string.last_updated)} ${PersianUtils.formatTimestampTehranFa(forecast.fetchedAtEpochMillis)}",
                style = MaterialTheme.typography.labelMedium,
                color = palette.subtleText.copy(alpha = 0.85f)
            )
            if (isOfflineFallback) {
                Surface(
                    shape = CircleShape,
                    color = Color(0x44FFB703)
                ) {
                    Text(
                        text = stringResource(R.string.offline_banner_title),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFFE082),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HourlyForecastCard(
    hourlyItems: List<HourlyWeatherItem>,
    palette: WeatherThemeColors
) {
    GlassCard(
        palette = palette,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hourly_forecast_card")
    ) {
        GlassSectionHeader(
            title = stringResource(R.string.hourly_forecast_title),
            icon = Icons.Default.Schedule,
            palette = palette
        )
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(hourlyItems.size) { index ->
                val item = hourlyItems[index]
                val isNow = index == 0
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (isNow) palette.accent.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.08f),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isNow) palette.accent.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.14f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .width(74.dp)
                            .padding(vertical = 12.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isNow) stringResource(R.string.now) else PersianUtils.extractHourFa(item.isoTime),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isNow) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isNow) palette.accent else palette.subtleText
                        )

                        WeatherConditionIcon(
                            condition = PersianUtils.weatherCodeToConditionType(item.weatherCode),
                            isDay = item.isDay,
                            size = 34.dp
                        )

                        Text(
                            text = if (item.precipitationProbability > 0) {
                                PersianUtils.formatPrecipitationProb(item.precipitationProbability)
                            } else {
                                " "
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF7CE8FF)
                        )

                        Text(
                            text = PersianUtils.formatTemperature(item.temperature),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyForecastCard(
    dailyItems: List<DailyWeatherItem>,
    palette: WeatherThemeColors
) {
    val weekMin = dailyItems.minOfOrNull { it.minTemp } ?: 0.0
    val weekMax = dailyItems.maxOfOrNull { it.maxTemp } ?: 30.0

    GlassCard(
        palette = palette,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_forecast_card")
    ) {
        GlassSectionHeader(
            title = stringResource(R.string.daily_forecast_title),
            icon = Icons.Default.CalendarToday,
            palette = palette
        )
        Spacer(modifier = Modifier.height(10.dp))

        dailyItems.forEachIndexed { index, item ->
            val condition = PersianUtils.weatherCodeToConditionType(item.weatherCode)
            val dayLabel = PersianUtils.formatIsoWeekdayFa(item.isoDate, index)
            val jalaliShort = PersianUtils.formatIsoDateShortFa(item.isoDate)
            val desc = PersianUtils.weatherCodeToPersianDescription(item.weatherCode, isDay = true)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.width(86.dp)) {
                    Text(
                        text = dayLabel,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = if (index == 0) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = Color.White
                    )
                    Text(
                        text = jalaliShort,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.subtleText.copy(alpha = 0.8f)
                    )
                }

                WeatherConditionIcon(
                    condition = condition,
                    isDay = true,
                    size = 30.dp
                )

                Spacer(modifier = Modifier.width(8.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = desc,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.subtleText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (item.precipitationProbability >= 10) {
                        Text(
                            text = "احتمال بارش: ${PersianUtils.formatPrecipitationProb(item.precipitationProbability)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF7CE8FF)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = PersianUtils.formatTemperature(item.minTemp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.subtleText,
                    modifier = Modifier.width(34.dp),
                    textAlign = TextAlign.End
                )

                Spacer(modifier = Modifier.width(6.dp))

                TemperatureRangeBar(
                    dayMin = item.minTemp,
                    dayMax = item.maxTemp,
                    weekMin = weekMin,
                    weekMax = weekMax,
                    accentColor = palette.accent,
                    modifier = Modifier.width(58.dp)
                )

                Spacer(modifier = Modifier.width(6.dp))

                Text(
                    text = PersianUtils.formatTemperature(item.maxTemp),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier.width(36.dp),
                    textAlign = TextAlign.Start
                )
            }

            if (index < dailyItems.lastIndex) {
                HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
            }
        }
    }
}

@Composable
private fun WeatherMetricsGrid(
    forecast: CityWeatherForecast,
    isWide: Boolean,
    palette: WeatherThemeColors
) {
    val metrics = listOf(
        Triple(
            stringResource(R.string.humidity),
            PersianUtils.formatHumidity(forecast.humidity),
            Icons.Default.WaterDrop
        ),
        Triple(
            stringResource(R.string.wind_speed),
            PersianUtils.formatWindSpeed(forecast.windSpeedKmh),
            Icons.Default.Air
        ),
        Triple(
            stringResource(R.string.uv_index),
            PersianUtils.formatUvIndex(forecast.todayUvMax),
            Icons.Default.WbSunny
        ),
        Triple(
            stringResource(R.string.pressure),
            PersianUtils.formatPressure(forecast.surfacePressureHpa),
            Icons.Default.Compress
        ),
        Triple(
            stringResource(R.string.visibility),
            PersianUtils.formatVisibilityKm(forecast.visibilityMeters),
            Icons.Default.Visibility
        ),
        Triple(
            stringResource(R.string.sunrise_sunset),
            "${stringResource(R.string.sunrise)} ${PersianUtils.extractTimeOnlyFa(forecast.sunriseIso)} • ${stringResource(R.string.sunset)} ${PersianUtils.extractTimeOnlyFa(forecast.sunsetIso)}",
            Icons.Default.WbTwilight
        )
    )

    val columns = if (isWide) 3 else 2
    val rows = metrics.chunked(columns)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { (title, value, icon) ->
                    MetricTile(
                        title = title,
                        value = value,
                        icon = icon,
                        palette = palette,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rowItems.size < columns) {
                    repeat(columns - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricTile(
    title: String,
    value: String,
    icon: ImageVector,
    palette: WeatherThemeColors,
    modifier: Modifier = Modifier
) {
    GlassCard(
        palette = palette,
        cornerRadius = 20.dp,
        modifier = modifier
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = palette.subtleText
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun LoadingWeatherCard(
    cityNameFa: String,
    palette: WeatherThemeColors
) {
    GlassCard(
        palette = palette,
        cornerRadius = 28.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp)
            .testTag("loading_weather_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CircularProgressIndicator(
                color = palette.accent,
                modifier = Modifier.size(44.dp)
            )
            Text(
                text = "در حال دریافت وضعیت آب‌وهوای $cityNameFa…",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun NoCacheErrorCard(
    errorMessage: String,
    palette: WeatherThemeColors,
    onRetry: () -> Unit,
    onSelectOtherCity: () -> Unit
) {
    GlassCard(
        palette = palette,
        cornerRadius = 28.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp)
            .testTag("error_no_cache_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 32.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CloudOff,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(34.dp)
                )
            }
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = Color(0xFF0A1D33)
                    ),
                    modifier = Modifier.testTag("retry_button")
                ) {
                    Text(
                        text = stringResource(R.string.retry),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
                TextButton(
                    onClick = onSelectOtherCity,
                    modifier = Modifier.testTag("error_select_city_button")
                ) {
                    Text(
                        text = stringResource(R.string.open_city_selector),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }
        }
    }
}
