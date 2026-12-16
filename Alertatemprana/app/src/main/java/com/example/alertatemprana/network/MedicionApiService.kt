package com.example.alertatemprana.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface MedicionApiService {

    @GET("api/mediciones")
    suspend fun obtenerMediciones(
        @Header("Authorization") token: String
    ): Response<List<MedicionDto>>

    @GET("api/mediciones/{id}")
    suspend fun obtenerMedicion(
        @Header("Authorization") token: String,
        @Path("id") id: Long
    ): Response<MedicionDto>

    @POST("api/mediciones")
    suspend fun registrarMedicion(
        @Header("Authorization") token: String,
        @Body medicion: MedicionDto
    ): Response<MedicionDto>

    @PUT("api/mediciones/{id}")
    suspend fun actualizarMedicion(
        @Header("Authorization") token: String,
        @Path("id") id: Long,
        @Body medicion: MedicionDto
    ): Response<MedicionDto>

    @DELETE("api/mediciones/{id}")
    suspend fun eliminarMedicion(
        @Header("Authorization") token: String,
        @Path("id") id: Long
    ): Response<Unit>
}