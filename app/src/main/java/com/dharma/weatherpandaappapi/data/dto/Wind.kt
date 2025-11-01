package com.dharma.weatherpandaappapi.data.dto

import com.google.gson.annotations.SerializedName

data class Wind(
    @SerializedName("deg") val deg: Int,
    @SerializedName("gust") val gust: Double? = null,
    @SerializedName("speed") val speed: Double
)