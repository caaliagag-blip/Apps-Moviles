package com.example.alertatemprana.ui.screen

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.alertatemprana.data.local.MedicionEntity
import com.example.alertatemprana.viewmodel.GalponViewModel
import com.example.alertatemprana.viewmodel.UsuarioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: GalponViewModel,
    onNavigateToForm: () -> Unit,
    onNavigateToEvidencia: () -> Unit,
    usuarioViewModel: UsuarioViewModel
) {

    val mediciones by viewModel.todasLasMediciones.collectAsState()

    val rolUsuario by usuarioViewModel.rolUsuario.collectAsState(
        initial = ""
    )

    val nombreUsuario by usuarioViewModel.nombreUsuario.collectAsState(
        initial = ""
    )

    val ultimaMedicion = mediciones.firstOrNull()

    val esAdministrador = rolUsuario == "ADMINISTRADOR"

    val esSupervisor = rolUsuario == "SUPERVISOR"

    val puedeCrear = rolUsuario == "OPERARIO" ||
            esSupervisor || esAdministrador

    val puedeFiltrar = esSupervisor || esAdministrador

    var filtroEstado by remember {
        mutableStateOf("TODOS")
    }

    val medicionesFiltradas = remember(
        mediciones,
        filtroEstado,
        puedeFiltrar
    ) {
        if (filtroEstado == "TODOS" || !puedeFiltrar) {
            mediciones
        } else {
            mediciones.filter {
                it.estado.equals(
                    filtroEstado,
                    ignoreCase = true
                )
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Alerta Temprana",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Usuario: $nombreUsuario",
                            style = MaterialTheme.typography.bodySmall
                        )

                        Text(
                            text = "Rol: $rolUsuario",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = when (rolUsuario) {
                                "ADMINISTRADOR" ->
                                    MaterialTheme.colorScheme.error

                                "SUPERVISOR" ->
                                    MaterialTheme.colorScheme.tertiary

                                else ->
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                },

                actions = {
                    IconButton(
                        onClick = {
                            usuarioViewModel.cerrarSesion()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = "Cerrar sesión"
                        )
                    }
                }
            )
        },

        floatingActionButton = {

            if (puedeCrear) {

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    SmallFloatingActionButton(
                        onClick = onNavigateToEvidencia,
                        containerColor =
                            MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor =
                            MaterialTheme.colorScheme.onTertiaryContainer
                    ) {
                        Icon(
                            Icons.Default.CameraAlt,
                            contentDescription = "Abrir cámara"
                        )
                    }

                    ExtendedFloatingActionButton(
                        onClick = onNavigateToForm,
                        icon = {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = "Nueva medición"
                            )
                        },
                        text = {
                            Text("Nueva Medición")
                        },
                        containerColor =
                            MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {

            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.primaryContainer
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 2.dp
                )
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Text(
                        text = ultimaMedicion?.let {
                            "${it.nombreGalpon.uppercase()} (ID: #${it.galponId})"
                        } ?: "ÚLTIMA MEDICIÓN",

                        style = MaterialTheme.typography.labelMedium,

                        color = MaterialTheme.colorScheme
                            .onPrimaryContainer.copy(alpha = 0.7f),

                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement =
                            Arrangement.spacedBy(16.dp)
                    ) {

                        AnimatedContent(
                            targetState = ultimaMedicion?.temperatura,
                            label = "temp_anim"
                        ) { temperatura ->

                            Text(
                                text = if (temperatura != null) {
                                    "$temperatura °C"
                                } else {
                                    "-- °C"
                                },

                                style =
                                    MaterialTheme.typography.displayMedium,

                                fontWeight = FontWeight.ExtraBold,

                                color = MaterialTheme.colorScheme
                                    .onPrimaryContainer
                            )
                        }

                        Text(
                            text = ultimaMedicion?.let {
                                "Humedad: ${it.humedad}%"
                            } ?: "",

                            style =
                                MaterialTheme.typography.titleMedium,

                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val esAlerta =
                        ultimaMedicion?.estado == "CRÍTICO" ||
                                ultimaMedicion?.estado == "ADVERTENCIA"

                    AssistChip(
                        onClick = { },

                        label = {
                            Text(
                                text = ultimaMedicion?.estado
                                    ?: "Sin Registro",

                                fontWeight = FontWeight.Bold
                            )
                        },

                        leadingIcon = {
                            Icon(
                                imageVector = if (esAlerta) {
                                    Icons.Default.Warning
                                } else {
                                    Icons.Default.CheckCircle
                                },

                                contentDescription = null,

                                tint = if (esAlerta) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    Color(0xFF2E7D32)
                                }
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (puedeFiltrar) {

                Text(
                    text = "Filtro de Auditoría",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    horizontalArrangement =
                        Arrangement.spacedBy(4.dp),

                    modifier = Modifier.fillMaxWidth()
                ) {

                    listOf(
                        "TODOS",
                        "NORMAL",
                        "ADVERTENCIA",
                        "CRÍTICO"
                    ).forEach { estado ->

                        FilterChip(
                            selected = filtroEstado == estado,

                            onClick = {
                                filtroEstado = estado
                            },

                            label = {
                                Text(
                                    text = estado,
                                    style = MaterialTheme
                                        .typography.labelSmall
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            Text(
                text = "Historial Reciente (${medicionesFiltradas.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (medicionesFiltradas.isEmpty()) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),

                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = "No hay registros coincidentes.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.outline
                    )
                }

            } else {

                LazyColumn(
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp),

                    modifier = Modifier.weight(1f),

                    contentPadding = PaddingValues(bottom = 120.dp)
                ) {

                    items(
                        items = medicionesFiltradas,
                        key = { it.id }
                    ) { medicion ->

                        ItemMedicionCard(
                            medicion = medicion,
                            esModoJefe = esAdministrador,
                            onDelete = {
                                viewModel.eliminarMedicion(medicion)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ItemMedicionCard(
    medicion: MedicionEntity,
    esModoJefe: Boolean,
    onDelete: () -> Unit
) {

    var confirmarEliminar by remember {
        mutableStateOf(false)
    }

    if (confirmarEliminar) {

        AlertDialog(
            onDismissRequest = {
                confirmarEliminar = false
            },

            title = {
                Text("Eliminar medición")
            },

            text = {
                Text(
                    "¿Estás seguro de eliminar esta medición?"
                )
            },

            confirmButton = {
                Button(
                    onClick = {
                        confirmarEliminar = false
                        onDelete()
                    }
                ) {
                    Text("Eliminar")
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        confirmarEliminar = false
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(14.dp),

        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme
                .surfaceVariant.copy(alpha = 0.5f)
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),

            horizontalArrangement = Arrangement.SpaceBetween,

            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = "${medicion.nombreGalpon} (ID: #${medicion.galponId}) • ${medicion.fechaHora}",

                    style = MaterialTheme.typography.labelSmall,

                    color = MaterialTheme.colorScheme.outline
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "${medicion.temperatura} °C | ${medicion.humedad}% HR",

                    style = MaterialTheme.typography.titleMedium,

                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(8.dp)
                ) {

                    Text(
                        text = medicion.estado,

                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 6.dp
                        ),

                        style = MaterialTheme.typography.labelMedium,

                        fontWeight = FontWeight.Bold
                    )
                }

                AnimatedVisibility(
                    visible = esModoJefe
                ) {

                    IconButton(
                        onClick = {
                            confirmarEliminar = true
                        },

                        colors = IconButtonDefaults.iconButtonColors(
                            contentColor =
                                MaterialTheme.colorScheme.error
                        )
                    ) {

                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Eliminar registro"
                        )
                    }
                }
            }
        }
    }
}
