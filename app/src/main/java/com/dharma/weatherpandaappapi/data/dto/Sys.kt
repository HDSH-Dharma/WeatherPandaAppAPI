package com.dharma.weatherpandaappapi.data.dto

import com.google.gson.annotations.SerializedName

data class Sys(
    @SerializedName("country") val country: String,
    @SerializedName("sunrise") val sunrise: Long,
    @SerializedName("sunset") val sunset: Long,
    @SerializedName("type") val type: Int? = null,
    @SerializedName("id") val id: Int? = null
)