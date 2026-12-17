package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.WeatherViewModel
import com.example.ui.screens.WeatherDashboardScreen
import com.example.ui.theme.IranWeatherTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            IranWeatherTheme {
                val viewModel: WeatherViewModel = viewModel(
                    factory = WeatherViewModel.Factory(applicationContext)
                )
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                WeatherDashboardScreen(
                    uiState = uiState,
                    onRefresh = viewModel::refresh,
                    onOpenCitySelector = viewModel::openCitySelector,
                    onCloseCitySelector = viewModel::closeCitySelector,
                    onSelectCity = viewModel::selectCity,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onSearchQueryChange = viewModel::updateSearchQuery
                )
            }
        }
    }
}
