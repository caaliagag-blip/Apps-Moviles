package com.example.alertatemprana.data.repository

import com.example.alertatemprana.model.UsuarioDto
import com.example.alertatemprana.model.RegistroRequest
import com.example.alertatemprana.model.LoginRequest
import com.example.alertatemprana.model.LoginResponse
import com.example.alertatemprana.model.PerfilRequest
import com.example.alertatemprana.model.CambiarPasswordRequest
import com.example.alertatemprana.model.MensajeResponse
import com.example.alertatemprana.network.BackendClient
import retrofit2.Response

class UsuarioRepository {

    private val usuarioApi = BackendClient.usuarioApi

    suspend fun registrar(
        nombre: String,
        email: String,
        password: String
    ): Response<UsuarioDto> {

        val solicitud = RegistroRequest(
            nombre = nombre,
            email = email,
            password = password
        )

        return usuarioApi.registrar(solicitud)
    }

    suspend fun login(
        email: String,
        password: String
    ): Response<LoginResponse> {

        val solicitud = LoginRequest(
            email = email,
            password = password
        )

        return usuarioApi.login(solicitud)
    }

    suspend fun actualizarPerfil(
        token: String,
        nombre: String,
        password: String
    ): Response<UsuarioDto> {

        val solicitud = PerfilRequest(
            nombre = nombre,
            password = password
        )

        return usuarioApi.actualizarPerfil(
            token = "Bearer $token",
            solicitud = solicitud
        )
    }

    suspend fun cambiarPassword(
        token: String,
        passwordActual: String,
        nuevaPassword: String
    ): Response<MensajeResponse> {

        val solicitud = CambiarPasswordRequest(
            passwordActual = passwordActual,
            nuevaPassword = nuevaPassword
        )

        return usuarioApi.cambiarPassword(
            token = "Bearer $token",
            solicitud = solicitud
        )
    }
}