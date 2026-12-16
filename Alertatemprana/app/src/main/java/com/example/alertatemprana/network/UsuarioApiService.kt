package com.example.alertatemprana.network

import com.example.alertatemprana.model.UsuarioDto
import com.example.alertatemprana.model.RegistroRequest
import com.example.alertatemprana.model.LoginRequest
import com.example.alertatemprana.model.LoginResponse
import com.example.alertatemprana.model.PerfilRequest
import com.example.alertatemprana.model.CambiarPasswordRequest
import com.example.alertatemprana.model.MensajeResponse

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT

interface UsuarioApiService {

    @POST("api/usuarios/registro")
    suspend fun registrar(
        @Body solicitud: RegistroRequest
    ): Response<UsuarioDto>

    @POST("api/usuarios/login")
    suspend fun login(
        @Body solicitud: LoginRequest
    ): Response<LoginResponse>

    @PUT("api/usuarios/perfil")
    suspend fun actualizarPerfil(
        @Header("Authorization") token: String,
        @Body solicitud: PerfilRequest
    ): Response<UsuarioDto>

    @PUT("api/usuarios/recuperar")
    suspend fun cambiarPassword(
        @Header("Authorization") token: String,
        @Body solicitud: CambiarPasswordRequest
    ): Response<MensajeResponse>
}