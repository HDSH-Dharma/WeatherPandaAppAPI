package com.dharma.weatherpandaappapi.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.dharma.weatherpandaappapi.R
import com.dharma.weatherpandaappapi.data.dto.WeatherResponse
import com.dharma.weatherpandaappapi.data.preferences.UserPreferencesRepository
import com.dharma.weatherpandaappapi.data.repository.WeatherRepository
import com.dharma.weatherpandaappapi.ui.model.WeatherUiModel
import com.dharma.weatherpandaappapi.ui.model.WeatherUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

class WeatherViewModel(
    private val repository: WeatherRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Empty)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private val _lastSearchedCity = MutableStateFlow("")
    val lastSearchedCity: StateFlow<String> = _lastSearchedCity.asStateFlow()

    init {
        viewModelScope.launch {
            val lastCity = repository.getLastCity().first()
            _lastSearchedCity.value = lastCity
            if (lastCity.isNotBlank()) {
                fetchWeather(lastCity)
            }
        }
    }

    fun fetchWeather(city: String) {
        _uiState.value = WeatherUiState.Loading
        viewModelScope.launch {
            try {
                val dto: WeatherResponse = repository.getWeather(city)

                val uiModel = mapDtoToUiModel(dto)

                _uiState.value = WeatherUiState.Success(uiModel)

            } catch (e: Exception) {
                _uiState.value = WeatherUiState.Error(e.message ?: "City Not Found")
            }
        }
    }


    private fun formatTime(epochSeconds: Long, timezoneShift: Int, pattern: String, useLocalTime: Boolean = false): String {
        val tz = if (useLocalTime) {
            TimeZone.getTimeZone("GMT+7") // WIB/Surabaya
        } else {
            TimeZone.getTimeZone("GMT").apply {
                rawOffset = timezoneShift * 1000 // Timezone kota dari API
            }
        }
        val timePattern = SimpleDateFormat(pattern, Locale.US)
        timePattern.timeZone = tz
        return try {
            val date = Date(epochSeconds * 1000L)
            timePattern.format(date)
        } catch (e: Exception) {
            ""
        }
    }

    private fun getPandaIcon(condition: String): Int {
        return when (condition) {
            "Clear" -> R.drawable.blue_and_black_bold_typography_quote_poster_3
            "Rain" -> R.drawable.blue_and_black_bold_typography_quote_poster_2
            "Clouds" -> R.drawable.blue_and_black_bold_typography_quote_poster
            else -> R.drawable.blue_and_black_bold_typography_quote_poster // Default
        }
    }

    private fun getIconUrl(iconId: String): String {
        return "https://openweathermap.org/img/wn/$iconId@2x.png"
    }

    private fun mapDtoToUiModel(dto: WeatherResponse): WeatherUiModel {

        val weatherCondition = dto.weather.firstOrNull()?.main ?: "Unknown"
        val iconId = dto.weather.firstOrNull()?.icon ?: ""
        val timezone = dto.timezone

        val metrics = listOf(
            Triple("HUMIDITY", "${dto.main.humidity}%", R.drawable.icon_humidity),
            Triple("WIND", "${dto.wind.speed.roundToInt()} km/h", R.drawable.icon_wind),
            Triple("FEELS LIKE", "${dto.main.feelsLike.roundToInt()}°C", R.drawable.icon_feels_like),
            Triple("RAIN FALL", "${dto.snow?.oneHour ?: dto.rain?.oneHour ?: 0.0} mm", R.drawable.vector_2),
            Triple("PRESSURE", "${dto.main.pressure} hPa", R.drawable.devices),
            Triple("CLOUDS", "${dto.clouds.all}%", R.drawable.cloud)
        )

        return WeatherUiModel(
            city = "${dto.name}, ${dto.sys.country}",
            date = formatTime(dto.dt, timezone, "MMMM dd"),
            lastUpdated = "Updated as of ${formatTime(dto.dt, timezone, "h:mm a", useLocalTime = true)}",
            iconUrl = getIconUrl(iconId),
            temperature = "${dto.main.temp.roundToInt()}°C",
            weatherCondition = weatherCondition,
            pandaIconRes = getPandaIcon(weatherCondition),
            metrics = metrics,
            sunrise = formatTime(dto.sys.sunrise, timezone, "h:mm a"),
            sunset = formatTime(dto.sys.sunset, timezone, "h:mm a")
        )
    }
}