package com.example.alertatemprana.viewmodel

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.alertatemprana.data.local.AppDatabase
import com.example.alertatemprana.data.local.EstadoDataStore
import com.example.alertatemprana.data.local.MedicionEntity
import com.example.alertatemprana.data.remote.RetrofitClimaClient
import com.example.alertatemprana.data.repository.GalponRepository
import com.example.alertatemprana.domain.usecases.ValidateFormUseCase
import com.example.alertatemprana.model.MedicionFormState
import com.example.alertatemprana.network.MedicionDto
import com.example.alertatemprana.util.HapticFeedbackHelper
import com.example.alertatemprana.util.NotificacionHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ClimaUiState(
    val cargando: Boolean = true,
    val temperatura: String = "--",
    val humedad: String = "--",
    val error: String? = null
)

data class BackendUiState(
    val cargando: Boolean = false,
    val mediciones: List<MedicionDto> = emptyList(),
    val error: String? = null
)

@Suppress("SpellCheckingInspection")
class GalponViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GalponRepository
    private val estadoDataStore = EstadoDataStore(application)
    private val validator = ValidateFormUseCase()
    private val hapticHelper = HapticFeedbackHelper(application)
    private val notificacionHelper = NotificacionHelper(application)

    private val _climaState = MutableStateFlow(ClimaUiState())
    val climaState: StateFlow<ClimaUiState> = _climaState.asStateFlow()

    private val _backendState = MutableStateFlow(BackendUiState())
    val backendState: StateFlow<BackendUiState> = _backendState.asStateFlow()

    init {
        val dao = AppDatabase.getDatabase(application).galponDao()
        repository = GalponRepository(dao)
        cargarClimaExterno()
        cargarMedicionesBackend()
    }

    fun cargarClimaExterno() {
        viewModelScope.launch {
            _climaState.value = _climaState.value.copy(cargando = true, error = null)
            try {
                val respuesta = RetrofitClimaClient.api.obtenerClimaActual()
                _climaState.value = ClimaUiState(
                    cargando = false,
                    temperatura = "${respuesta.current.temperatura} °C",
                    humedad = "${respuesta.current.humedad} %"
                )
            } catch (e: Exception) {
                _climaState.value = ClimaUiState(
                    cargando = false,
                    error = "Sin conexión a Open-Meteo"
                )
            }
        }
    }

    // --- Operaciones CRUD con Spring Boot (puerto 8081) ---
    fun cargarMedicionesBackend() {
        viewModelScope.launch {
            _backendState.value = _backendState.value.copy(cargando = true, error = null)
            try {
                val lista = repository.obtenerMedicionesRemotas()
                _backendState.value = BackendUiState(
                    cargando = false,
                    mediciones = lista
                )
            } catch (e: Exception) {
                Log.e("SpringBootAPI", "Error al obtener mediciones: ${e.message}", e)
                _backendState.value = _backendState.value.copy(
                    cargando = false,
                    error = "Sin conexión al servidor Spring Boot (8081)"
                )
            }
        }
    }

    fun actualizarMedicionBackend(id: Long, medicion: MedicionDto) {
        viewModelScope.launch {
            try {
                repository.actualizarMedicionRemota(id, medicion)
                cargarMedicionesBackend()
            } catch (e: Exception) {
                Log.e("SpringBootAPI", "Error al actualizar medición $id: ${e.message}", e)
            }
        }
    }

    fun eliminarMedicionBackend(id: Long) {
        viewModelScope.launch {
            try {
                repository.eliminarMedicionRemota(id)
                cargarMedicionesBackend()
            } catch (e: Exception) {
                Log.e("SpringBootAPI", "Error al eliminar medición $id: ${e.message}", e)
            }
        }
    }

    val todasLasMediciones: StateFlow<List<MedicionEntity>> = repository.todasLasMediciones
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val modoEmergencia: StateFlow<Boolean> = estadoDataStore.modoEmergenciaFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    private val _evidenciaUri = MutableStateFlow<Uri?>(null)
    val evidenciaUri: StateFlow<Uri?> = _evidenciaUri.asStateFlow()

    private val _formState = MutableStateFlow(MedicionFormState())
    val formState: StateFlow<MedicionFormState> = _formState.asStateFlow()

    private val _mostrarMensaje = MutableStateFlow(false)
    val mostrarMensaje: StateFlow<Boolean> = _mostrarMensaje.asStateFlow()

    fun setEvidenciaUri(uri: Uri?) {
        _evidenciaUri.value = uri
    }

    fun alternarModoEmergencia() {
        viewModelScope.launch {
            val actual = modoEmergencia.value
            estadoDataStore.guardarModoEmergencia(!actual)
        }
    }

    fun onGalponIdChange(value: String) {
        _formState.value = _formState.value.copy(galponId = value)
    }

    fun onNombreGalponChange(value: String) {
        _formState.value = _formState.value.copy(nombreGalpon = value)
    }

    fun onTemperaturaChange(value: String) {
        _formState.value = _formState.value.copy(temperatura = value)
    }

    fun onHumedadChange(value: String) {
        _formState.value = _formState.value.copy(humedad = value)
    }

    fun guardarMedicion(): Boolean {
        val currentState = _formState.value
        val valResult = validator(currentState)

        if (valResult.isValid) {
            val tempVal = currentState.temperatura.toDoubleOrNull() ?: 0.0
            val humVal = currentState.humedad.toDoubleOrNull() ?: 0.0
            val galponIdVal = currentState.galponId.toIntOrNull() ?: 1
            val fechaActual = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault()).format(java.util.Date())

            val estadoCalc = if (tempVal >= 32.0) "CRÍTICO" else if (tempVal >= 28.0) "ADVERTENCIA" else "NORMAL"

            val nuevaMedicion = MedicionEntity(
                galponId = galponIdVal,
                nombreGalpon = currentState.nombreGalpon,
                temperatura = tempVal,
                humedad = humVal,
                estado = estadoCalc,
                fechaHora = fechaActual,
                imagenUri = _evidenciaUri.value?.toString()
            )

            val medicionDto = MedicionDto(
                galponId = galponIdVal,
                nombreGalpon = currentState.nombreGalpon,
                temperatura = tempVal,
                humedad = humVal,
                estado = estadoCalc,
                fechaHora = fechaActual
            )

            if (tempVal >= 32.0) {
                hapticHelper.vibrarAlerta()
                notificacionHelper.mostrarNotificacion(
                    "¡ALERTA CRÍTICA!",
                    "El Galpón '${currentState.nombreGalpon}' registró $tempVal °C"
                )
            }

            viewModelScope.launch {
                // 1. Guarda localmente en Room
                repository.insertarMedicion(nuevaMedicion)

                // 2. Envía al microservicio Spring Boot (POST /api/mediciones)
                try {
                    repository.crearMedicionRemota(medicionDto)
                    cargarMedicionesBackend()
                } catch (e: Exception) {
                    Log.e("SpringBootAPI", "No se pudo sincronizar con backend: ${e.message}", e)
                }

                _formState.value = MedicionFormState()
                _evidenciaUri.value = null
                _mostrarMensaje.value = true
            }
            return true
        } else {
            _formState.value = currentState.copy(
                errorGalponId = valResult.errorGalponId,
                errorNombreGalpon = valResult.errorNombreGalpon,
                errorTemperatura = valResult.errorTemperatura,
                errorHumedad = valResult.errorHumedad
            )
            return false
        }
    }

    fun eliminarMedicion(medicion: MedicionEntity) {
        viewModelScope.launch {
            repository.eliminarMedicion(medicion)
        }
    }

    fun resetMensaje() {
        _mostrarMensaje.value = false
    }
}