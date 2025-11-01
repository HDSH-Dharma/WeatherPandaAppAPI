package com.dharma.weatherpandaappapi.ui.model

import com.dharma.weatherpandaappapi.R

data class WeatherUiModel(
    val city: String = "",
    val date: String = "",
    val lastUpdated: String = "",
    val iconUrl: String = "",
    val temperature: String = "",
    val weatherCondition: String = "Unknown",
    val pandaIconRes: Int = R.drawable.blue_and_black_bold_typography_quote_poster,
    val metrics: List<Triple<String, String, Int>> = emptyList(),
    val sunrise: String = "", // "5:22 AM"
    val sunset: String = "" // "5:29 PM"
)
sealed class WeatherUiState {
    object Empty : WeatherUiState()
    object Loading : WeatherUiState()
    data class Success(val data: WeatherUiModel) : WeatherUiState()
    data class Error(val message: String) : WeatherUiState()
}