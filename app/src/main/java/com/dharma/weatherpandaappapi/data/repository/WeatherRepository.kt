package com.dharma.weatherpandaappapi.data.repository

import com.dharma.weatherpandaappapi.data.dto.WeatherResponse
import com.dharma.weatherpandaappapi.data.preferences.UserPreferencesRepository
import com.dharma.weatherpandaappapi.data.service.WeatherAPIService


class WeatherRepository(
    private val apiService: WeatherAPIService,
    private val preferencesRepository: UserPreferencesRepository
) {

    suspend fun getWeather(city: String): WeatherResponse {
        val response = apiService.getCurrentWeather(cityName = city)

        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                // Jika sukses, SIMPAN kota ini
                preferencesRepository.saveLastCity(city)
                // Kembalikan DTO mentah
                return body
            }
        }
        throw Exception("Error ${response.code()}: ${response.message()}")
    }

    // Fungsi untuk mengambil kota terakhir (dibutuhkan oleh ViewModel)
    fun getLastCity() = preferencesRepository.lastCity

}