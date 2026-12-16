package com.example.alertatemprana.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object BackendClient {

    private const val URL_USUARIOS =
        "http://10.0.2.2:8081/"

    private const val URL_MEDICIONES =
        "http://10.0.2.2:8082/"

    private val usuariosRetrofit: Retrofit =
        Retrofit.Builder()
            .baseUrl(URL_USUARIOS)
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()

    private val medicionesRetrofit: Retrofit =
        Retrofit.Builder()
            .baseUrl(URL_MEDICIONES)
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()

    val usuarioApi: UsuarioApiService =
        usuariosRetrofit.create(
            UsuarioApiService::class.java
        )

    val medicionApi: MedicionApiService =
        medicionesRetrofit.create(
            MedicionApiService::class.java
        )
}