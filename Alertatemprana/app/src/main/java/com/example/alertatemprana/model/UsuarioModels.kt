package com.example.alertatemprana.model

// Los cuatro roles de usuario
enum class RolUsuario(val etiqueta: String) {
    ADMINISTRADOR("Administrador"),
    SUPERVISOR("Supervisor / Agrónomo"),
    OPERARIO("Operario de Terreno"),
    INVITADO("Auditor / Invitado")
}

// Datos del usuario recibidos desde el backend
data class UsuarioDto(
    val id: Long,
    val nombre: String,
    val email: String,
    val rol: String
)

// Solicitud de registro
data class RegistroRequest(
    val nombre: String,
    val email: String,
    val password: String
)

// Solicitud de inicio de sesión
data class LoginRequest(
    val email: String,
    val password: String
)

// Respuesta del inicio de sesión
data class LoginResponse(
    val id: Long,
    val nombre: String,
    val email: String,
    val rol: String,
    val token: String
)

// Solicitud de actualización de perfil
data class PerfilRequest(
    val nombre: String,
    val password: String
)

// Solicitud de cambio de contraseña
data class CambiarPasswordRequest(
    val passwordActual: String,
    val nuevaPassword: String
)

// Respuesta de mensaje del servidor
data class MensajeResponse(
    val mensaje: String
)

// Estado reactivo del formulario de registro
data class RegistroUiState(
    val nombre: String = "",
    val correo: String = "",
    val clave: String = "",
    val confirmarClave: String = "",
    val aceptaTerminos: Boolean = false,
    val errores: RegistroErrores = RegistroErrores(),
    val mensajeServidor: String? = null,
    val cargando: Boolean = false
)

// Errores individuales por campo
data class RegistroErrores(
    val nombre: String? = null,
    val correo: String? = null,
    val clave: String? = null,
    val confirmarClave: String? = null,
    val terminos: String? = null
)

// Estado reactivo del formulario de login
data class LoginUiState(
    val correo: String = "",
    val clave: String = "",
    val errorCorreo: String? = null,
    val errorClave: String? = null,
    val errorGeneral: String? = null,
    val cargando: Boolean = false
)

// Estado reactivo del formulario de mediciones
data class MedicionFormUiState(
    val temperatura: String = "",
    val humedad: String = "",
    val observacion: String = "",
    val fotoEvidenciaUri: String? = null,
    val errorTemperatura: String? = null,
    val errorHumedad: String? = null,
    val errorObservacion: String? = null
)