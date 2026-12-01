package com.example.alertatemprana.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.alertatemprana.network.MedicionDto
import com.example.alertatemprana.viewmodel.GalponViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackendMedicionesScreen(viewModel: GalponViewModel) {
    val backendState by viewModel.backendState.collectAsState()
    var medicionAEditar by remember { mutableStateOf<MedicionDto?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Servidor Spring Boot (8081)") },
                actions = {
                    IconButton(onClick = { viewModel.cargarMedicionesBackend() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Recargar mediciones"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            when {
                backendState.cargando -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                backendState.error != null -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = backendState.error ?: "Error de conexión",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = { viewModel.cargarMedicionesBackend() }) {
                            Text("Reintentar conexión")
                        }
                    }
                }

                backendState.mediciones.isEmpty() -> {
                    Text(
                        text = "No hay registros en el servidor H2.",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(backendState.mediciones) { item ->
                            MedicionBackendCard(
                                medicion = item,
                                onEditar = { medicionAEditar = item },
                                onEliminar = {
                                    item.id?.let { id ->
                                        viewModel.eliminarMedicionBackend(id)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        medicionAEditar?.let { medicion ->
            EditarMedicionDialog(
                medicion = medicion,
                onDismiss = { medicionAEditar = null },
                onConfirm = { nuevaTemp, nuevaHum ->
                    medicion.id?.let { id ->
                        val nuevoEstado = when {
                            nuevaTemp >= 32.0 -> "CRÍTICO"
                            nuevaTemp >= 28.0 -> "ADVERTENCIA"
                            else -> "NORMAL"
                        }
                        val actualizada = medicion.copy(
                            temperatura = nuevaTemp,
                            humedad = nuevaHum,
                            estado = nuevoEstado
                        )
                        viewModel.actualizarMedicionBackend(id, actualizada)
                    }
                    medicionAEditar = null
                }
            )
        }
    }
}

@Composable
fun MedicionBackendCard(
    medicion: MedicionDto,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    val colorEstado = when (medicion.estado.uppercase()) {
        "CRÍTICO" -> Color(0xFFD32F2F)
        "ADVERTENCIA" -> Color(0xFFF57C00)
        else -> Color(0xFF388E3C)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${medicion.nombreGalpon} (ID #${medicion.galponId})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Temp: ${medicion.temperatura} °C  |  Hum: ${medicion.humedad} %",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Estado: ${medicion.estado} • ${medicion.fechaHora}",
                    color = colorEstado,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row {
                IconButton(onClick = onEditar) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar medición",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onEliminar) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Eliminar medición",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun EditarMedicionDialog(
    medicion: MedicionDto,
    onDismiss: () -> Unit,
    onConfirm: (Double, Double) -> Unit
) {
    var tempText by remember { mutableStateOf(medicion.temperatura.toString()) }
    var humText by remember { mutableStateOf(medicion.humedad.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Actualizar ${medicion.nombreGalpon}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = tempText,
                    onValueChange = { tempText = it },
                    label = { Text("Temperatura (°C)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = humText,
                    onValueChange = { humText = it },
                    label = { Text("Humedad (%)") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val temp = tempText.toDoubleOrNull() ?: medicion.temperatura
                    val hum = humText.toDoubleOrNull() ?: medicion.humedad
                    onConfirm(temp, hum)
                }
            ) {
                Text("Guardar cambios")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}