package com.example.alertatemprana.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenMeteoApi {
    @GET("v1/forecast")
    suspend fun obtenerClimaActual(
        @Query("latitude") latitud: Double = -33.45,   // Santiago por defecto
        @Query("longitude") longitud: Double = -70.66,
        @Query("current") variables: String = "temperature_2m,relative_humidity_2m"
    ): ClimaResponse
}

object RetrofitClimaClient {
    private const val BASE_URL = "https://api.open-meteo.com/"

    val api: OpenMeteoApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenMeteoApi::class.java)
    }
}