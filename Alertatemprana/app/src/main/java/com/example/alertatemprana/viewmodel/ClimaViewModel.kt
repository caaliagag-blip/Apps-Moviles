
package com.example.alertatemprana.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alertatemprana.data.remote.RetrofitClimaClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ClimaUiState(
    val cargando: Boolean = true,
    val temperatura: String = "--",
    val humedad: String = "--",
    val error: String? = null
)

class ClimaViewModel : ViewModel() {

    private val _climaState = MutableStateFlow(ClimaUiState())

    val climaState: StateFlow<ClimaUiState> =
        _climaState.asStateFlow()

    init {
        cargarClimaExterno()
    }

    fun cargarClimaExterno() {
        viewModelScope.launch {

            _climaState.value = _climaState.value.copy(
                cargando = true,
                error = null
            )

            try {
                val respuesta =
                    RetrofitClimaClient.api.obtenerClimaActual()

                _climaState.value = ClimaUiState(
                    cargando = false,
                    temperatura = "${respuesta.current.temperatura} °C",
                    humedad = "${respuesta.current.humedad} %"
                )

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _climaState.value = ClimaUiState(
                    cargando = false,
                    error = "Sin conexión a Open-Meteo"
                )
            }
        }
    }
}
