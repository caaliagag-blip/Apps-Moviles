
package com.example.alertatemprana.network

import android.os.Build
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object BackendClient {

    private val esEmulador =
        Build.FINGERPRINT.startsWith("generic") ||
                Build.FINGERPRINT.startsWith("unknown") ||
                Build.MODEL.contains("Emulator") ||
                Build.MODEL.contains("Android SDK built for") ||
                Build.HARDWARE.contains("goldfish") ||
                Build.HARDWARE.contains("ranchu")

    private val HOST =
        if (esEmulador) {
            "10.0.2.2"
        } else {
            "127.0.0.1"
        }

    private val URL_USUARIOS =
        "http://$HOST:8081/"

    private val URL_MEDICIONES =
        "http://$HOST:8082/"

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
