
package com.example.alertatemprana.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.alertatemprana.viewmodel.UsuarioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(
    usuarioViewModel: UsuarioViewModel,
    onNavigateBack: () -> Unit
) {
    val estado by usuarioViewModel.perfilState.collectAsState()
    val correo by usuarioViewModel.emailUsuario.collectAsState(initial = "")
    val rol by usuarioViewModel.rolUsuario.collectAsState(initial = "")

    LaunchedEffect(Unit) {
        usuarioViewModel.cargarPerfil()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi perfil") },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        enabled = !estado.cargando
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Información de la cuenta
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp)
                    )
                    Text("Información de la cuenta",
                        style = MaterialTheme.typography.titleMedium)
                    Text("Correo: $correo")
                    Text("Rol: $rol")
                }
            }

            // Actualizar nombre
            Text(
                "Editar perfil",
                style = MaterialTheme.typography.titleLarge
            )

            OutlinedTextField(
                value = estado.nombre,
                onValueChange = usuarioViewModel::actualizarNombrePerfil,
                label = { Text("Nombre completo") },
                leadingIcon = { Icon(Icons.Default.Person, null) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !estado.cargando,
                singleLine = true
            )

            OutlinedTextField(
                value = estado.clavePerfil,
                onValueChange = usuarioViewModel::actualizarClavePerfil,
                label = { Text("Contraseña actual") },
                leadingIcon = { Icon(Icons.Default.Lock, null) },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                enabled = !estado.cargando,
                singleLine = true
            )

            Button(
                onClick = usuarioViewModel::guardarPerfil,
                enabled = !estado.cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar cambios")
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            // Cambio de contraseña
            Text(
                "Cambiar contraseña",
                style = MaterialTheme.typography.titleLarge
            )

            OutlinedTextField(
                value = estado.claveActual,
                onValueChange = usuarioViewModel::actualizarClaveActual,
                label = { Text("Contraseña actual") },
                leadingIcon = { Icon(Icons.Default.Lock, null) },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                enabled = !estado.cargando,
                singleLine = true
            )

            OutlinedTextField(
                value = estado.nuevaClave,
                onValueChange = usuarioViewModel::actualizarNuevaClave,
                label = { Text("Nueva contraseña") },
                leadingIcon = { Icon(Icons.Default.Lock, null) },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                enabled = !estado.cargando,
                singleLine = true
            )

            OutlinedTextField(
                value = estado.confirmarNuevaClave,
                onValueChange = usuarioViewModel::actualizarConfirmarNuevaClave,
                label = { Text("Confirmar nueva contraseña") },
                leadingIcon = { Icon(Icons.Default.Lock, null) },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                enabled = !estado.cargando,
                singleLine = true
            )

            Button(
                onClick = usuarioViewModel::cambiarPassword,
                enabled = !estado.cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cambiar contraseña")
            }

            // Indicador de carga
            if (estado.cargando) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Mensaje de error
            estado.error?.let { mensaje ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = mensaje,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            // Mensaje de éxito
            estado.mensajeExito?.let { mensaje ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Text(
                        text = mensaje,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
