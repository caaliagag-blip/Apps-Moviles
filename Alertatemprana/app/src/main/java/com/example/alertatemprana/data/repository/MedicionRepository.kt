package com.example.alertatemprana.data.repository

import com.example.alertatemprana.network.BackendClient
import com.example.alertatemprana.network.MedicionDto
import retrofit2.Response

class MedicionRepository {

    private val medicionApi = BackendClient.medicionApi

    suspend fun obtenerMediciones(
        token: String
    ): Response<List<MedicionDto>> {

        return medicionApi.obtenerMediciones(
            token = "Bearer $token"
        )
    }

    suspend fun obtenerMedicion(
        token: String,
        id: Long
    ): Response<MedicionDto> {

        return medicionApi.obtenerMedicion(
            token = "Bearer $token",
            id = id
        )
    }

    suspend fun registrarMedicion(
        token: String,
        medicion: MedicionDto
    ): Response<MedicionDto> {

        return medicionApi.registrarMedicion(
            token = "Bearer $token",
            medicion = medicion
        )
    }

    suspend fun actualizarMedicion(
        token: String,
        id: Long,
        medicion: MedicionDto
    ): Response<MedicionDto> {

        return medicionApi.actualizarMedicion(
            token = "Bearer $token",
            id = id,
            medicion = medicion
        )
    }

    suspend fun eliminarMedicion(
        token: String,
        id: Long
    ): Response<Unit> {

        return medicionApi.eliminarMedicion(
            token = "Bearer $token",
            id = id
        )
    }
}