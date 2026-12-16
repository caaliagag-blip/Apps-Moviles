package com.example.alertatemprana.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.alertatemprana.model.LoginResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sesionDataStore by preferencesDataStore(
    name = "sesion_usuario"
)

class SesionDataStore(private val context: Context) {

    companion object {
        val ID_KEY = longPreferencesKey("usuario_id")
        val NOMBRE_KEY = stringPreferencesKey("nombre")
        val EMAIL_KEY = stringPreferencesKey("email")
        val ROL_KEY = stringPreferencesKey("rol")
        val TOKEN_KEY = stringPreferencesKey("token")
    }

    val tokenFlow: Flow<String?> =
        context.sesionDataStore.data.map { preferences ->
            preferences[TOKEN_KEY]
        }

    val nombreFlow: Flow<String> =
        context.sesionDataStore.data.map { preferences ->
            preferences[NOMBRE_KEY] ?: ""
        }

    val emailFlow: Flow<String> =
        context.sesionDataStore.data.map { preferences ->
            preferences[EMAIL_KEY] ?: ""
        }

    val rolFlow: Flow<String> =
        context.sesionDataStore.data.map { preferences ->
            preferences[ROL_KEY] ?: ""
        }

    val sesionActivaFlow: Flow<Boolean> =
        context.sesionDataStore.data.map { preferences ->
            !preferences[TOKEN_KEY].isNullOrBlank()
        }

    suspend fun guardarSesion(usuario: LoginResponse) {

        context.sesionDataStore.edit { preferences ->

            preferences[ID_KEY] = usuario.id
            preferences[NOMBRE_KEY] = usuario.nombre
            preferences[EMAIL_KEY] = usuario.email
            preferences[ROL_KEY] = usuario.rol
            preferences[TOKEN_KEY] = usuario.token
        }
    }

    suspend fun actualizarNombre(nombre: String) {

        context.sesionDataStore.edit { preferences ->
            preferences[NOMBRE_KEY] = nombre
        }
    }

    suspend fun cerrarSesion() {

        context.sesionDataStore.edit { preferences ->
            preferences.clear()
        }
    }
}