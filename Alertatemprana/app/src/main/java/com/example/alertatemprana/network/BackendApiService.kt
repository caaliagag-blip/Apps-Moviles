package com.example.alertatemprana.network

import retrofit2.Response
import retrofit2.http.*

interface BackendApiService {

    @GET("api/mediciones")
    suspend fun obtenerMediciones(): List<MedicionDto>

    @POST("api/mediciones")
    suspend fun crearMedicion(@Body medicion: MedicionDto): MedicionDto

    @PUT("api/mediciones/{id}")
    suspend fun actualizarMedicion(
        @Path("id") id: Long,
        @Body medicion: MedicionDto
    ): MedicionDto

    @DELETE("api/mediciones/{id}")
    suspend fun eliminarMedicion(@Path("id") id: Long): Response<Unit>
}