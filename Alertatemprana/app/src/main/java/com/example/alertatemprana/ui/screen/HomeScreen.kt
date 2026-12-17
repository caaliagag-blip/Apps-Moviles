package com.example.alertatemprana.ui.screen

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.alertatemprana.data.local.MedicionEntity
import com.example.alertatemprana.ui.components.ClimaExternoCard
import com.example.alertatemprana.viewmodel.ClimaViewModel
import com.example.alertatemprana.viewmodel.GalponViewModel
import com.example.alertatemprana.viewmodel.UsuarioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: GalponViewModel,
    onNavigateToForm: () -> Unit,
    onNavigateToEvidencia: () -> Unit,
    usuarioViewModel: UsuarioViewModel = viewModel(),
    onNavigateToPerfil: () -> Unit = {},
    climaViewModel: ClimaViewModel = viewModel()
) {
    val climaState by climaViewModel.climaState.collectAsState()

    // ESTADOS DEL HISTORIAL REMOTO
    val mediciones by viewModel.todasLasMediciones.collectAsState()
    val cargandoMediciones by
    viewModel.cargandoMediciones.collectAsState()
    val errorMediciones by
    viewModel.errorMediciones.collectAsState()
    val cargando by viewModel.cargando.collectAsState()
    // INFORMACIÓN DEL USUARIO
    val rolUsuario by usuarioViewModel.rolUsuario.collectAsState(
        initial = ""
    )
    val nombreUsuario by usuarioViewModel.nombreUsuario.collectAsState(
        initial = ""
    )
    // CONSULTAR BACKEND AL ENTRAR A HOME
    LaunchedEffect(Unit) {
        viewModel.cargarMediciones()
        climaViewModel.cargarClimaExterno()
    }
    val ultimaMedicion = mediciones.firstOrNull()
    // PERMISOS SEGÚN EL ROL
    val esAdministrador = rolUsuario == "ADMINISTRADOR"
    val esSupervisor = rolUsuario == "SUPERVISOR"
    val puedeCrear = rolUsuario == "OPERARIO" ||
            esSupervisor || esAdministrador
    val puedeFiltrar = esSupervisor || esAdministrador
    val puedeEditar = esAdministrador || esSupervisor
    // ELIMINACIÓN SOLO PARA ADMINISTRADOR
    val puedeEliminar = esAdministrador
    // FILTROS DE AUDITORÍA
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
                    // ACCESO AL PERFIL
                    IconButton(onClick = onNavigateToPerfil, enabled = !cargando) {
                        Icon(Icons.Default.Person, contentDescription = "Mi perfil")
                    }
                    // ACTUALIZAR HISTORIAL
                    IconButton(
                        onClick = {
                            viewModel.cargarMediciones()
                        },
                        enabled = !cargandoMediciones && !cargando
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Actualizar mediciones"
                        )
                    }
                    // CERRAR SESIÓN
                    IconButton(
                        onClick = {
                            viewModel.limpiarMediciones()
                            usuarioViewModel.cerrarSesion()
                        },
                        enabled = !cargando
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
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {
                    // ACCESO A CÁMARA
                    SmallFloatingActionButton(
                        onClick = {
                            if (!cargando) {
                                viewModel.prepararNuevaMedicion()
                                onNavigateToEvidencia()
                            }
                        },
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
                    // REGISTRAR NUEVA MEDICIÓN
                    ExtendedFloatingActionButton(
                        onClick = {
                            if (!cargando) {
                                viewModel.prepararNuevaMedicion()
                                onNavigateToForm()
                            }
                        },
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
            // INDICADOR DE CARGA
            if (cargandoMediciones) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            // TARJETA DE ÚLTIMA MEDICIÓN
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
                                text = when {
                                    cargandoMediciones &&
                                            ultimaMedicion == null ->
                                        "Consultando..."
                                    errorMediciones != null &&
                                            ultimaMedicion == null ->
                                        "Sin conexión o acceso"
                                    else ->
                                        ultimaMedicion?.estado
                                            ?: "Sin Registro"
                                },
                                fontWeight = FontWeight.Bold
                            )
                        },
                        leadingIcon = {
                            if (ultimaMedicion != null) {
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
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            ClimaExternoCard(
                estado = climaState,
                onRecargar = { climaViewModel.cargarClimaExterno() }
            )
            Spacer(modifier = Modifier.height(12.dp))

            // FILTROS SEGÚN EL ROL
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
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
            // TÍTULO DEL HISTORIAL
            Text(
                text = "Historial Reciente (${medicionesFiltradas.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            // ESTADOS DEL HISTORIAL
            when {
                // CARGANDO MEDICIONES
                cargandoMediciones && mediciones.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment =
                                Alignment.CenterHorizontally,
                            verticalArrangement =
                                Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator()
                            Text(
                                text = "Consultando mediciones...",
                                style =
                                    MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
                // ERROR DEL SERVIDOR
                errorMediciones != null -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor =
                                MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement =
                                Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "Error",
                                    tint = MaterialTheme.colorScheme
                                        .onErrorContainer
                                )
                                Spacer(
                                    modifier = Modifier.width(8.dp)
                                )
                                Text(
                                    text = errorMediciones.orEmpty(),
                                    color = MaterialTheme.colorScheme
                                        .onErrorContainer,
                                    style = MaterialTheme
                                        .typography.bodyMedium
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    viewModel.cargarMediciones()
                                },
                                enabled = !cargandoMediciones && !cargando
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null
                                )
                                Spacer(
                                    modifier = Modifier.width(8.dp)
                                )
                                Text("Reintentar")
                            }
                        }
                    }
                }
                // HISTORIAL VACÍO
                medicionesFiltradas.isEmpty() -> {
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
                }
                // HISTORIAL RECIBIDO DESDE MARIADB
                else -> {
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
                                esModoJefe = puedeEliminar,
                                onDelete = {
                                    viewModel.eliminarMedicion(medicion)
                                },
                                puedeEditar = puedeEditar,
                                accionesHabilitadas =
                                    !cargando && !cargandoMediciones,
                                onEdit = {
                                    viewModel.prepararEdicion(medicion)
                                    onNavigateToForm()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

// TARJETA INDIVIDUAL DE MEDICIÓN
@Composable
fun ItemMedicionCard(
    medicion: MedicionEntity,
    esModoJefe: Boolean,
    onDelete: () -> Unit,
    puedeEditar: Boolean = false,
    accionesHabilitadas: Boolean = true,
    onEdit: () -> Unit = {}
) {
    var confirmarEliminar by remember {
        mutableStateOf(false)
    }
    // CONFIRMACIÓN DE ELIMINACIÓN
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
                    },
                    enabled = accionesHabilitadas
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
    // DISEÑO DE LA TARJETA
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
                // ESTADO DE LA MEDICIÓN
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
                // BOTÓN EDITAR
                // SOLO ADMINISTRADOR Y SUPERVISOR
                AnimatedVisibility(
                    visible = puedeEditar
                ) {
                    IconButton(
                        onClick = onEdit,
                        enabled = accionesHabilitadas,
                        colors = IconButtonDefaults.iconButtonColors(
                            contentColor =
                                MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Editar medición"
                        )
                    }
                }
                // BOTÓN ELIMINAR
                // SOLO ADMINISTRADOR
                AnimatedVisibility(
                    visible = esModoJefe
                ) {
                    IconButton(
                        onClick = {
                            confirmarEliminar = true
                        },
                        enabled = accionesHabilitadas,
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
