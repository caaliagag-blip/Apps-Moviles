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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// Estado del formulario de perfil
data class PerfilUiState(
    val nombre: String = "",
    val clavePerfil: String = "",
    val claveActual: String = "",
    val nuevaClave: String = "",
    val confirmarNuevaClave: String = "",
    val cargando: Boolean = false,
    val error: String? = null,
    val mensajeExito: String? = null
)

class UsuarioViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: UsuarioRepository = UsuarioRepository(),
    private val sesionDataStore: SesionDataStore = SesionDataStore(application)
) : AndroidViewModel(application) {

    private val _loginState = MutableStateFlow(LoginUiState())
    val loginState = _loginState.asStateFlow()

    private val _registroState = MutableStateFlow(RegistroUiState())
    val registroState = _registroState.asStateFlow()

    private val _perfilState = MutableStateFlow(PerfilUiState())
    val perfilState = _perfilState.asStateFlow()

    val sesionActiva = sesionDataStore.sesionActivaFlow
    val nombreUsuario = sesionDataStore.nombreFlow
    val emailUsuario = sesionDataStore.emailFlow
    val rolUsuario = sesionDataStore.rolFlow

    // ==========================================
    // CAMPOS DEL INICIO DE SESIÓN
    // ==========================================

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
            } else null

        val errorClave =
            if (estado.clave.isBlank()) {
                "Ingresa tu contraseña"
            } else null

        _loginState.update {
            it.copy(
                errorCorreo = errorCorreo,
                errorClave = errorClave,
                errorGeneral = null
            )
        }

        if (errorCorreo != null || errorClave != null) return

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
                        errorGeneral = "No se pudo conectar con el servidor"
                    )
                }
            } finally {
                _loginState.update {
                    it.copy(cargando = false)
                }
            }
        }
    }

    // ==========================================
    // CAMPOS DEL REGISTRO
    // ==========================================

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
                errores = it.errores.copy(confirmarClave = null),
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
        ) return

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
                        mensajeServidor = "No se pudo conectar con el servidor"
                    )
                }
            } finally {
                _registroState.update {
                    it.copy(cargando = false)
                }
            }
        }
    }

    // ==========================================
    // GESTIÓN DEL PERFIL
    // ==========================================

    // Cargar el nombre almacenado en DataStore

    fun cargarPerfil() {
        if (_perfilState.value.cargando) return

        viewModelScope.launch {
            val nombre = sesionDataStore.nombreFlow.first()
            _perfilState.value = PerfilUiState(nombre = nombre)
        }
    }

    // Actualización de los campos

    fun actualizarNombrePerfil(nombre: String) {
        _perfilState.update {
            it.copy(
                nombre = nombre,
                error = null,
                mensajeExito = null
            )
        }
    }

    fun actualizarClavePerfil(clave: String) {
        _perfilState.update {
            it.copy(
                clavePerfil = clave,
                error = null,
                mensajeExito = null
            )
        }
    }

    fun actualizarClaveActual(clave: String) {
        _perfilState.update {
            it.copy(
                claveActual = clave,
                error = null,
                mensajeExito = null
            )
        }
    }

    fun actualizarNuevaClave(clave: String) {
        _perfilState.update {
            it.copy(
                nuevaClave = clave,
                error = null,
                mensajeExito = null
            )
        }
    }

    fun actualizarConfirmarNuevaClave(clave: String) {
        _perfilState.update {
            it.copy(
                confirmarNuevaClave = clave,
                error = null,
                mensajeExito = null
            )
        }
    }

    // Actualizar el nombre del usuario en el backend

    fun guardarPerfil() {
        val estado = _perfilState.value

        if (estado.cargando) return

        val error = when {
            estado.nombre.isBlank() ->
                "Ingresa tu nombre"

            estado.clavePerfil.isBlank() ->
                "Ingresa tu contraseña actual"

            else -> null
        }

        if (error != null) {
            _perfilState.update {
                it.copy(error = error, mensajeExito = null)
            }
            return
        }

        _perfilState.update {
            it.copy(
                cargando = true,
                error = null,
                mensajeExito = null
            )
        }

        viewModelScope.launch {
            try {
                val token = sesionDataStore.tokenFlow.first()

                if (token.isNullOrBlank()) {
                    _perfilState.update {
                        it.copy(error = "Inicia sesión nuevamente")
                    }
                    return@launch
                }

                val respuesta = repository.actualizarPerfil(
                    token = token,
                    nombre = estado.nombre.trim(),
                    password = estado.clavePerfil
                )

                val usuario = respuesta.body()

                if (respuesta.isSuccessful && usuario != null) {

                    // Actualizar el nombre de la sesión local
                    sesionDataStore.actualizarNombre(usuario.nombre)

                    _perfilState.update {
                        it.copy(
                            nombre = usuario.nombre,
                            clavePerfil = "",
                            mensajeExito = "Perfil actualizado correctamente"
                        )
                    }

                } else {
                    val mensaje = when (respuesta.code()) {
                        400 -> "Revisa los datos ingresados"
                        401 -> "Contraseña incorrecta o sesión expirada"
                        403 -> "No tienes permisos para esta operación"
                        404 -> "Usuario no encontrado"
                        else -> "No se pudo actualizar el perfil"
                    }

                    _perfilState.update {
                        it.copy(error = mensaje)
                    }
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _perfilState.update {
                    it.copy(
                        error = "No se pudo confirmar la actualización del perfil"
                    )
                }
            } finally {
                _perfilState.update {
                    it.copy(cargando = false)
                }
            }
        }
    }

    // ==========================================
    // CAMBIO DE CONTRASEÑA
    // ==========================================

    fun cambiarPassword() {
        val estado = _perfilState.value

        if (estado.cargando) return

        val error = when {
            estado.claveActual.isBlank() ->
                "Ingresa tu contraseña actual"

            estado.nuevaClave.isBlank() ->
                "Ingresa una nueva contraseña"

            estado.nuevaClave.length < 8 ->
                "La contraseña debe tener al menos 8 caracteres"

            estado.nuevaClave == estado.claveActual ->
                "La nueva contraseña debe ser diferente"

            estado.nuevaClave != estado.confirmarNuevaClave ->
                "Las contraseñas deben coincidir"

            else -> null
        }

        if (error != null) {
            _perfilState.update {
                it.copy(error = error, mensajeExito = null)
            }
            return
        }

        _perfilState.update {
            it.copy(
                cargando = true,
                error = null,
                mensajeExito = null
            )
        }

        viewModelScope.launch {
            try {
                val token = sesionDataStore.tokenFlow.first()

                if (token.isNullOrBlank()) {
                    _perfilState.update {
                        it.copy(error = "Inicia sesión nuevamente")
                    }
                    return@launch
                }

                val respuesta = repository.cambiarPassword(
                    token = token,
                    passwordActual = estado.claveActual,
                    nuevaPassword = estado.nuevaClave
                )

                if (respuesta.isSuccessful) {
                    _perfilState.update {
                        it.copy(
                            clavePerfil = "",
                            claveActual = "",
                            nuevaClave = "",
                            confirmarNuevaClave = "",
                            mensajeExito = "Contraseña actualizada correctamente"
                        )
                    }

                } else {
                    val mensaje = when (respuesta.code()) {
                        400 -> "Revisa los datos ingresados"
                        401 -> "Contraseña incorrecta o sesión expirada"
                        403 -> "No tienes permisos para esta operación"
                        404 -> "Usuario no encontrado"
                        else -> "No se pudo cambiar la contraseña"
                    }

                    _perfilState.update {
                        it.copy(error = mensaje)
                    }
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _perfilState.update {
                    it.copy(
                        error = "No se pudo confirmar el cambio de contraseña"
                    )
                }
            } finally {
                _perfilState.update {
                    it.copy(cargando = false)
                }
            }
        }
    }

    // Limpiar los mensajes del perfil

    fun limpiarMensajesPerfil() {
        _perfilState.update {
            it.copy(
                error = null,
                mensajeExito = null
            )
        }
    }

    // ==========================================
    // CIERRE DE SESIÓN
    // ==========================================

    fun cerrarSesion() {
        if (_perfilState.value.cargando) return

        viewModelScope.launch {
            sesionDataStore.cerrarSesion()

            _loginState.value = LoginUiState()
            _registroState.value = RegistroUiState()
            _perfilState.value = PerfilUiState()
        }
    }
}
