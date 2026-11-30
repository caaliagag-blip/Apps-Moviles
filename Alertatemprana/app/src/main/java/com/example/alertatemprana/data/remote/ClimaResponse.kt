
package com.example.alertatemprana.data.remote

import com.google.gson.annotations.SerializedName

data class ClimaResponse(
    val current: CurrentWeather
)

data class CurrentWeather(
    @SerializedName("temperature_2m")
    val temperatura: Double,
    @SerializedName("relative_humidity_2m")
    val humedad: Int
)