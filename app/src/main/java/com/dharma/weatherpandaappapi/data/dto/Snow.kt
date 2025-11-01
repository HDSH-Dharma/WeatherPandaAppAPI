package com.dharma.weatherpandaappapi.data.dto

import com.google.gson.annotations.SerializedName

data class Snow(
    @SerializedName("1h") val oneHour: Double? = null
)