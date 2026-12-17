package com.example.alertatemprana.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.alertatemprana.data.local.AppDatabase
import com.example.alertatemprana.data.local.EstadoDataStore
import com.example.alertatemprana.data.local.MedicionEntity
import com.example.alertatemprana.data.local.SesionDataStore
import com.example.alertatemprana.data.repository.GalponRepository
import com.example.alertatemprana.data.repository.MedicionRepository
import com.example.alertatemprana.domain.usecases.ValidateFormUseCase
import com.example.alertatemprana.model.MedicionFormState
import com.example.alertatemprana.network.MedicionDto
import com.example.alertatemprana.util.HapticFeedbackHelper
import com.example.alertatemprana.util.NotificacionHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Suppress("SpellCheckingInspection")
class GalponViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GalponRepository
    private val medicionRepository = MedicionRepository()
    private val sesionDataStore = SesionDataStore(application)
    private val estadoDataStore = EstadoDataStore(application)
    private val validator = ValidateFormUseCase()
    private val hapticHelper = HapticFeedbackHelper(application)
    private val notificacionHelper = NotificacionHelper(application)

    init {
        val dao = AppDatabase.getDatabase(application).galponDao()
        repository = GalponRepository(dao)
    }

    // HISTORIAL REMOTO

    private val _todasLasMediciones =
        MutableStateFlow<List<MedicionEntity>>(emptyList())

    val todasLasMediciones: StateFlow<List<MedicionEntity>> =
        _todasLasMediciones.asStateFlow()

    // MODO DE EMERGENCIA

    val modoEmergencia: StateFlow<Boolean> =
        estadoDataStore.modoEmergenciaFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    // EVIDENCIA FOTOGRÁFICA

    private val _evidenciaUri = MutableStateFlow<Uri?>(null)

    val evidenciaUri: StateFlow<Uri?> =
        _evidenciaUri.asStateFlow()

    // FORMULARIO

    private val _formState = MutableStateFlow(MedicionFormState())

    val formState: StateFlow<MedicionFormState> =
        _formState.asStateFlow()

    // CONFIRMACIÓN DE GUARDADO

    private val _mostrarMensaje = MutableStateFlow(false)

    val mostrarMensaje: StateFlow<Boolean> =
        _mostrarMensaje.asStateFlow()

    // ESTADO DE CARGA DEL FORMULARIO

    private val _cargando = MutableStateFlow(false)

    val cargando: StateFlow<Boolean> =
        _cargando.asStateFlow()

    // ESTADO DE CARGA DEL HISTORIAL

    private val _cargandoMediciones = MutableStateFlow(false)

    val cargandoMediciones: StateFlow<Boolean> =
        _cargandoMediciones.asStateFlow()

    // ERRORES DEL FORMULARIO

    private val _errorServidor = MutableStateFlow<String?>(null)

    val errorServidor: StateFlow<String?> =
        _errorServidor.asStateFlow()

    // ERRORES DEL HISTORIAL

    private val _errorMediciones = MutableStateFlow<String?>(null)

    val errorMediciones: StateFlow<String?> =
        _errorMediciones.asStateFlow()

    // MODO DE EDICIÓN

    private val _medicionEnEdicion =
        MutableStateFlow<MedicionEntity?>(null)

    val medicionEnEdicion: StateFlow<MedicionEntity?> =
        _medicionEnEdicion.asStateFlow()

    private val _modoEdicion = MutableStateFlow(false)

    val modoEdicion: StateFlow<Boolean> =
        _modoEdicion.asStateFlow()

    fun setEvidenciaUri(uri: Uri?) {
        _evidenciaUri.value = uri
    }

    fun alternarModoEmergencia() {
        viewModelScope.launch {
            val actual = modoEmergencia.value
            estadoDataStore.guardarModoEmergencia(!actual)
        }
    }

    // ACTUALIZACIÓN DE CAMPOS

    fun onGalponIdChange(value: String) {
        _formState.value = _formState.value.copy(
            galponId = value
        )
    }

    fun onNombreGalponChange(value: String) {
        _formState.value = _formState.value.copy(
            nombreGalpon = value
        )
    }

    fun onTemperaturaChange(value: String) {
        _formState.value = _formState.value.copy(
            temperatura = value
        )
    }

    fun onHumedadChange(value: String) {
        _formState.value = _formState.value.copy(
            humedad = value
        )
    }

    // PREPARAR NUEVA MEDICIÓN

    fun prepararNuevaMedicion() {

        if (_cargando.value) return

        _modoEdicion.value = false
        _medicionEnEdicion.value = null
        _formState.value = MedicionFormState()
        _errorServidor.value = null
        _mostrarMensaje.value = false
    }

    // PREPARAR EDICIÓN DE UNA MEDICIÓN EXISTENTE

    fun prepararEdicion(medicion: MedicionEntity) {

        if (_cargando.value) return

        _medicionEnEdicion.value = medicion
        _modoEdicion.value = true
        _errorServidor.value = null
        _mostrarMensaje.value = false

        _formState.value = MedicionFormState(
            galponId = medicion.galponId.toString(),
            nombreGalpon = medicion.nombreGalpon,
            temperatura = medicion.temperatura.toString(),
            humedad = medicion.humedad.toString()
        )

        _evidenciaUri.value = medicion.imagenUri?.let { Uri.parse(it) }
    }

    // CANCELAR EDICIÓN

    fun cancelarEdicion() {

        if (_cargando.value) return

        _modoEdicion.value = false
        _medicionEnEdicion.value = null
        _formState.value = MedicionFormState()
        _evidenciaUri.value = null
        _errorServidor.value = null
        _mostrarMensaje.value = false
    }

    // GUARDAR O ACTUALIZAR SEGÚN EL MODO

    fun guardarMedicion(): Boolean {

        if (_cargando.value) return false

        if (_modoEdicion.value) {
            return actualizarMedicion()
        }

        val currentState = _formState.value
        val valResult = validator(currentState)

        if (!valResult.isValid) {

            _formState.value = currentState.copy(
                errorGalponId = valResult.errorGalponId,
                errorNombreGalpon = valResult.errorNombreGalpon,
                errorTemperatura = valResult.errorTemperatura,
                errorHumedad = valResult.errorHumedad
            )

            return false
        }

        val tempVal =
            currentState.temperatura.toDoubleOrNull() ?: return false

        val humVal =
            currentState.humedad.toDoubleOrNull() ?: return false

        val galponIdVal =
            currentState.galponId.toIntOrNull() ?: return false

        val estadoCalc = calcularEstado(tempVal)

        val fecha = Date()

        val fechaLocal = SimpleDateFormat(
            "dd/MM/yyyy HH:mm",
            Locale.getDefault()
        ).format(fecha)

        val fechaBackend = SimpleDateFormat(
            "yyyy-MM-dd'T'HH:mm:ss",
            Locale.getDefault()
        ).format(fecha)

        val nuevaMedicion = MedicionEntity(
            galponId = galponIdVal,
            nombreGalpon = currentState.nombreGalpon,
            temperatura = tempVal,
            humedad = humVal,
            estado = estadoCalc,
            fechaHora = fechaLocal,
            imagenUri = _evidenciaUri.value?.toString()
        )

        val medicionDto = MedicionDto(
            galponId = galponIdVal,
            nombreGalpon = currentState.nombreGalpon,
            temperatura = tempVal,
            humedad = humVal,
            estado = estadoCalc,
            fechaHora = fechaBackend
        )

        _cargando.value = true
        _errorServidor.value = null
        _mostrarMensaje.value = false

        viewModelScope.launch {

            var guardadoRemoto = false

            try {

                val token = sesionDataStore.tokenFlow.first()

                if (token.isNullOrBlank()) {

                    _errorServidor.value =
                        "Debes iniciar sesión."

                    return@launch
                }

                val respuesta =
                    medicionRepository.registrarMedicion(
                        token,
                        medicionDto
                    )

                if (respuesta.isSuccessful) {

                    guardadoRemoto = true

                    val registrada = requireNotNull(respuesta.body())
                    val idRemoto = Math.toIntExact(requireNotNull(registrada.id))
                    repository.insertarMedicion(nuevaMedicion.copy(
                        id = idRemoto,
                        fechaHora = formatearFecha(registrada.fechaHora)
                    ))

                    cargarMediciones()

                    _formState.value = MedicionFormState()
                    _evidenciaUri.value = null
                    _mostrarMensaje.value = true

                    if (tempVal >= 32.0) {

                        hapticHelper.vibrarAlerta()

                        notificacionHelper.mostrarNotificacion(
                            "¡ALERTA CRÍTICA!",
                            "El Galpón '${currentState.nombreGalpon}' registró $tempVal °C"
                        )
                    }

                } else {

                    _errorServidor.value = when (respuesta.code()) {

                        400 ->
                            "Los datos ingresados no son válidos."

                        401 ->
                            "Tu sesión ha expirado. Inicia sesión nuevamente."

                        403 ->
                            "No tienes permisos para registrar mediciones."

                        else ->
                            "Error del servidor: ${respuesta.code()}"
                    }
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                if (guardadoRemoto) {

                    _formState.value = MedicionFormState()
                    _evidenciaUri.value = null

                    _errorServidor.value =
                        "La medición se guardó en el servidor, pero ocurrió un error local."

                    cargarMediciones()

                } else {

                    _errorServidor.value =
                        "No se pudo confirmar el registro en el servidor."
                }

            } finally {

                _cargando.value = false
            }
        }

        return true
    }

    // UPDATE: ACTUALIZAR MEDICIÓN

    fun actualizarMedicion(): Boolean {

        if (_cargando.value) return false

        val medicionOriginal = _medicionEnEdicion.value

        if (medicionOriginal == null) {

            _errorServidor.value =
                "No se seleccionó una medición."

            return false
        }

        val currentState = _formState.value
        val valResult = validator(currentState)

        if (!valResult.isValid) {

            _formState.value = currentState.copy(
                errorGalponId = valResult.errorGalponId,
                errorNombreGalpon = valResult.errorNombreGalpon,
                errorTemperatura = valResult.errorTemperatura,
                errorHumedad = valResult.errorHumedad
            )

            return false
        }

        val tempVal =
            currentState.temperatura.toDoubleOrNull() ?: return false

        val humVal =
            currentState.humedad.toDoubleOrNull() ?: return false

        val galponIdVal =
            currentState.galponId.toIntOrNull() ?: return false

        val estadoCalc = calcularEstado(tempVal)

        _cargando.value = true
        _errorServidor.value = null
        _mostrarMensaje.value = false

        viewModelScope.launch {

            try {

                val token = sesionDataStore.tokenFlow.first()

                if (token.isNullOrBlank()) {

                    _errorServidor.value =
                        "Debes iniciar sesión."

                    return@launch
                }

                val rol = sesionDataStore.rolFlow.first()

                if (rol != "ADMINISTRADOR" && rol != "SUPERVISOR") {

                    _errorServidor.value =
                        "No tienes permisos para editar mediciones."

                    return@launch
                }

                // CONSULTAR REGISTRO ORIGINAL PARA CONSERVAR SU FECHA

                val respuestaOriginal =
                    medicionRepository.obtenerMedicion(
                        token,
                        medicionOriginal.id.toLong()
                    )

                val original = respuestaOriginal.body()

                if (!respuestaOriginal.isSuccessful || original == null) {

                    _errorServidor.value =
                        when (respuestaOriginal.code()) {

                            401 ->
                                "Tu sesión ha expirado."

                            403 ->
                                "No tienes permisos."

                            404 ->
                                "La medición ya no existe."

                            else ->
                                "No se pudo consultar la medición original."
                        }

                    return@launch
                }

                val medicionActualizada = MedicionDto(
                    id = medicionOriginal.id.toLong(),
                    galponId = galponIdVal,
                    nombreGalpon = currentState.nombreGalpon,
                    temperatura = tempVal,
                    humedad = humVal,
                    estado = estadoCalc,
                    fechaHora = original.fechaHora
                )

                // PETICIÓN PUT AL MICROSERVICIO

                val respuesta =
                    medicionRepository.actualizarMedicion(
                        token,
                        medicionOriginal.id.toLong(),
                        medicionActualizada
                    )

                if (respuesta.isSuccessful) {

                    if (medicionOriginal.imagenUri != null) {
                        repository.insertarMedicion(medicionOriginal.copy(
                            galponId = galponIdVal,
                            nombreGalpon = currentState.nombreGalpon,
                            temperatura = tempVal,
                            humedad = humVal,
                            estado = estadoCalc
                        ))
                    }

                    _modoEdicion.value = false
                    _medicionEnEdicion.value = null
                    _formState.value = MedicionFormState()
                    _evidenciaUri.value = null
                    _mostrarMensaje.value = true

                    cargarMediciones()

                } else {

                    _errorServidor.value = when (respuesta.code()) {

                        400 ->
                            "Los datos ingresados no son válidos."

                        401 ->
                            "Tu sesión ha expirado. Inicia sesión nuevamente."

                        403 ->
                            "No tienes permisos para editar mediciones."

                        404 ->
                            "La medición no existe."

                        else ->
                            "Error del servidor: ${respuesta.code()}"
                    }
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _errorServidor.value =
                    "No se pudo confirmar la actualización en el servidor."

            } finally {

                _cargando.value = false
            }
        }

        return true
    }

    // READ: CONSULTAR MEDICIONES

    fun cargarMediciones() {

        if (_cargandoMediciones.value) return

        _cargandoMediciones.value = true
        _errorMediciones.value = null

        viewModelScope.launch {

            try {

                val token = sesionDataStore.tokenFlow.first()

                if (token.isNullOrBlank()) {

                    _todasLasMediciones.value = emptyList()

                    _errorMediciones.value =
                        "Debes iniciar sesión."

                    return@launch
                }

                val respuesta =
                    medicionRepository.obtenerMediciones(token)

                if (sesionDataStore.tokenFlow.first() != token) {

                    _todasLasMediciones.value = emptyList()

                    return@launch
                }

                if (respuesta.isSuccessful) {

                    val mediciones = respuesta.body().orEmpty()
                    val locales = repository.todasLasMediciones.first()

                    _todasLasMediciones.value = mediciones.map { medicion ->

                        MedicionEntity(
                            id = Math.toIntExact(
                                requireNotNull(medicion.id)
                            ),
                            galponId = medicion.galponId,
                            nombreGalpon = medicion.nombreGalpon,
                            temperatura = medicion.temperatura,
                            humedad = medicion.humedad,
                            estado = medicion.estado,
                            fechaHora = formatearFecha(medicion.fechaHora),
                            imagenUri = locales.firstOrNull { local ->
                                local.id.toLong() == medicion.id &&
                                        local.fechaHora == formatearFecha(medicion.fechaHora) &&
                                        local.galponId == medicion.galponId &&
                                        local.nombreGalpon == medicion.nombreGalpon &&
                                        local.temperatura == medicion.temperatura &&
                                        local.humedad == medicion.humedad
                            }?.imagenUri
                        )

                    }.sortedByDescending { it.id }

                } else {

                    _todasLasMediciones.value = emptyList()

                    _errorMediciones.value = when (respuesta.code()) {

                        401 ->
                            "Tu sesión ha expirado. Inicia sesión nuevamente."

                        403 ->
                            "No tienes permisos para consultar mediciones."

                        else ->
                            "Error al consultar mediciones: ${respuesta.code()}"
                    }
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _todasLasMediciones.value = emptyList()

                _errorMediciones.value =
                    "No se pudo consultar el servidor."

            } finally {

                _cargandoMediciones.value = false
            }
        }
    }

    // CALCULAR ESTADO DE LA MEDICIÓN

    private fun calcularEstado(temperatura: Double): String {

        return when {

            temperatura >= 32.0 -> "CRÍTICO"

            temperatura >= 28.0 -> "ADVERTENCIA"

            else -> "NORMAL"
        }
    }

    // FORMATEAR FECHA

    private fun formatearFecha(fecha: String): String {

        return try {

            val formatoBackend = SimpleDateFormat(
                "yyyy-MM-dd'T'HH:mm:ss",
                Locale.getDefault()
            )

            val formatoLocal = SimpleDateFormat(
                "dd/MM/yyyy HH:mm",
                Locale.getDefault()
            )

            val fechaConvertida = formatoBackend.parse(fecha)

            if (fechaConvertida != null) {

                formatoLocal.format(fechaConvertida)

            } else {

                fecha
            }

        } catch (e: Exception) {

            fecha
        }
    }

    // LIMPIAR DATOS AL CERRAR SESIÓN

    fun limpiarMediciones() {

        _todasLasMediciones.value = emptyList()
        _errorMediciones.value = null

        cancelarEdicion()
    }

    // DELETE: ELIMINAR MEDICIÓN DEL SERVIDOR

    fun eliminarMedicion(medicion: MedicionEntity) {

        if (_cargando.value || _cargandoMediciones.value) return

        _cargando.value = true
        _errorMediciones.value = null

        viewModelScope.launch {

            try {

                val token = sesionDataStore.tokenFlow.first()

                if (token.isNullOrBlank()) {
                    _errorMediciones.value = "Debes iniciar sesión."
                    return@launch
                }

                val rol = sesionDataStore.rolFlow.first()

                if (rol != "ADMINISTRADOR") {
                    _errorMediciones.value =
                        "No tienes permisos para eliminar mediciones."
                    return@launch
                }

                val respuesta = medicionRepository.eliminarMedicion(
                    token,
                    medicion.id.toLong()
                )

                if (sesionDataStore.tokenFlow.first() != token) return@launch

                if (respuesta.isSuccessful) {

                    if (medicion.imagenUri != null) {
                        repository.eliminarMedicion(medicion)
                    }

                    _todasLasMediciones.value =
                        _todasLasMediciones.value.filter { it.id != medicion.id }

                    cargarMediciones()

                } else {

                    _errorMediciones.value = when (respuesta.code()) {
                        401 -> "Tu sesión ha expirado. Inicia sesión nuevamente."
                        403 -> "No tienes permisos para eliminar mediciones."
                        404 -> "La medición ya no existe. Actualiza el historial."
                        else -> "Error al eliminar medición: ${respuesta.code()}"
                    }
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _errorMediciones.value =
                    "No se pudo confirmar la eliminación. Actualiza el historial."

            } finally {
                _cargando.value = false
            }
        }
    }

    fun resetMensaje() {

        _mostrarMensaje.value = false
    }

    fun limpiarError() {

        _errorServidor.value = null
    }
}
