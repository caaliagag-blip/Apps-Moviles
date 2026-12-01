package com.example.alertatemprana.network

data class MedicionDto(
    val id: Long? = null,
    val galponId: Int,
    val nombreGalpon: String,
    val temperatura: Double,
    val humedad: Double,
    val estado: String,
    val fechaHora: String
)
