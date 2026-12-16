package com.example.alertatemprana.viewmodel

import android.app.Application
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.alertatemprana.data.local.SesionDataStore
import com.example.alertatemprana.data.repository.UsuarioRepository
import com.example.alertatemprana.model.LoginUiState
import com.example.alertatemprana.model.RegistroUiState
import com.example.alertatemprana.model.RegistroErrores
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class UsuarioViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = UsuarioRepository()

    private val sesionDataStore = SesionDataStore(application)

    private val _loginState = MutableStateFlow(LoginUiState())
    val loginState = _loginState.asStateFlow()

    private val _registroState = MutableStateFlow(RegistroUiState())
    val registroState = _registroState.asStateFlow()

    val sesionActiva = sesionDataStore.sesionActivaFlow
    val nombreUsuario = sesionDataStore.nombreFlow
    val emailUsuario = sesionDataStore.emailFlow
    val rolUsuario = sesionDataStore.rolFlow

    // Campos del inicio de sesión

    fun actualizarCorreoLogin(correo: String) {
        _loginState.update {
            it.copy(
                correo = correo,
                errorCorreo = null,
                errorGeneral = null
            )
        }
    }

    fun actualizarClaveLogin(clave: String) {
        _loginState.update {
            it.copy(
                clave = clave,
                errorClave = null,
                errorGeneral = null
            )
        }
    }

    // Inicio de sesión

    fun iniciarSesion() {

        val estado = _loginState.value

        if (estado.cargando) return

        val correo = estado.correo.trim()

        val errorCorreo =
            if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
                "Ingresa un correo válido"
            } else {
                null
            }

        val errorClave =
            if (estado.clave.isBlank()) {
                "Ingresa tu contraseña"
            } else {
                null
            }

        _loginState.update {
            it.copy(
                errorCorreo = errorCorreo,
                errorClave = errorClave,
                errorGeneral = null
            )
        }

        if (errorCorreo != null || errorClave != null) {
            return
        }

        _loginState.update {
            it.copy(cargando = true)
        }

        viewModelScope.launch {

            try {

                val respuesta = repository.login(
                    email = correo,
                    password = estado.clave
                )

                val usuario = respuesta.body()

                if (respuesta.isSuccessful && usuario != null) {

                    sesionDataStore.guardarSesion(usuario)

                    _loginState.value = LoginUiState()

                } else {

                    val mensaje = when (respuesta.code()) {
                        400 -> "Datos incorrectos"
                        401 -> "Correo o contraseña incorrectos"
                        403 -> "Acceso denegado"
                        else -> "Error del servidor"
                    }

                    _loginState.update {
                        it.copy(errorGeneral = mensaje)
                    }
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _loginState.update {
                    it.copy(
                        errorGeneral =
                            "No se pudo conectar con el servidor"
                    )
                }

            } finally {

                _loginState.update {
                    it.copy(cargando = false)
                }
            }
        }
    }

    // Campos del registro

    fun actualizarNombreRegistro(nombre: String) {
        _registroState.update {
            it.copy(
                nombre = nombre,
                errores = it.errores.copy(nombre = null),
                mensajeServidor = null
            )
        }
    }

    fun actualizarCorreoRegistro(correo: String) {
        _registroState.update {
            it.copy(
                correo = correo,
                errores = it.errores.copy(correo = null),
                mensajeServidor = null
            )
        }
    }

    fun actualizarClaveRegistro(clave: String) {
        _registroState.update {
            it.copy(
                clave = clave,
                errores = it.errores.copy(clave = null),
                mensajeServidor = null
            )
        }
    }

    fun actualizarConfirmarClave(clave: String) {
        _registroState.update {
            it.copy(
                confirmarClave = clave,
                errores = it.errores.copy(
                    confirmarClave = null
                ),
                mensajeServidor = null
            )
        }
    }

    fun actualizarTerminos(aceptado: Boolean) {
        _registroState.update {
            it.copy(
                aceptaTerminos = aceptado,
                errores = it.errores.copy(terminos = null)
            )
        }
    }

    // Registro de usuario

    fun registrarUsuario(onRegistroExitoso: () -> Unit) {

        val estado = _registroState.value

        if (estado.cargando) return

        val errores = RegistroErrores(

            nombre = if (estado.nombre.isBlank()) {
                "Ingresa tu nombre"
            } else null,

            correo = if (
                !Patterns.EMAIL_ADDRESS.matcher(
                    estado.correo.trim()
                ).matches()
            ) {
                "Ingresa un correo válido"
            } else null,

            clave = if (estado.clave.length < 8) {
                "La contraseña debe tener al menos 8 caracteres"
            } else null,

            confirmarClave = if (
                estado.confirmarClave.isBlank() ||
                estado.clave != estado.confirmarClave
            ) {
                "Las contraseñas deben coincidir"
            } else null,

            terminos = if (!estado.aceptaTerminos) {
                "Debes aceptar los términos"
            } else null
        )

        _registroState.update {
            it.copy(
                errores = errores,
                mensajeServidor = null
            )
        }

        if (
            errores.nombre != null ||
            errores.correo != null ||
            errores.clave != null ||
            errores.confirmarClave != null ||
            errores.terminos != null
        ) {
            return
        }

        _registroState.update {
            it.copy(cargando = true)
        }

        viewModelScope.launch {

            try {

                val respuesta = repository.registrar(
                    nombre = estado.nombre.trim(),
                    email = estado.correo.trim(),
                    password = estado.clave
                )

                if (respuesta.isSuccessful) {

                    _registroState.value = RegistroUiState()

                    onRegistroExitoso()

                } else {

                    val mensaje = when (respuesta.code()) {
                        400 -> "Revisa los datos ingresados"
                        409 -> "El correo ya está registrado"
                        else -> "No se pudo registrar el usuario"
                    }

                    _registroState.update {
                        it.copy(mensajeServidor = mensaje)
                    }
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _registroState.update {
                    it.copy(
                        mensajeServidor =
                            "No se pudo conectar con el servidor"
                    )
                }

            } finally {

                _registroState.update {
                    it.copy(cargando = false)
                }
            }
        }
    }

    // Cierre de sesión

    fun cerrarSesion() {

        viewModelScope.launch {

            sesionDataStore.cerrarSesion()

            _loginState.value = LoginUiState()
            _registroState.value = RegistroUiState()
        }
    }
}