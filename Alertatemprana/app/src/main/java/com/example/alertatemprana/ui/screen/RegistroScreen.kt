package com.example.alertatemprana.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.alertatemprana.viewmodel.UsuarioViewModel

@Composable
fun RegistroScreen(
    usuarioViewModel: UsuarioViewModel,
    onNavigateToLogin: () -> Unit
) {

    val estado by usuarioViewModel.registroState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Crear cuenta",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Alerta Temprana"
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = estado.nombre,
            onValueChange = {
                usuarioViewModel.actualizarNombreRegistro(it)
            },
            label = { Text("Nombre completo") },
            singleLine = true,
            enabled = !estado.cargando,
            isError = estado.errores.nombre != null,
            modifier = Modifier.fillMaxWidth()
        )

        estado.errores.nombre?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = estado.correo,
            onValueChange = {
                usuarioViewModel.actualizarCorreoRegistro(it)
            },
            label = { Text("Correo electrónico") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            ),
            singleLine = true,
            enabled = !estado.cargando,
            isError = estado.errores.correo != null,
            modifier = Modifier.fillMaxWidth()
        )

        estado.errores.correo?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = estado.clave,
            onValueChange = {
                usuarioViewModel.actualizarClaveRegistro(it)
            },
            label = { Text("Contraseña") },
            visualTransformation =
                PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),
            singleLine = true,
            enabled = !estado.cargando,
            isError = estado.errores.clave != null,
            modifier = Modifier.fillMaxWidth()
        )

        estado.errores.clave?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = estado.confirmarClave,
            onValueChange = {
                usuarioViewModel.actualizarConfirmarClave(it)
            },
            label = { Text("Confirmar contraseña") },
            visualTransformation =
                PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),
            singleLine = true,
            enabled = !estado.cargando,
            isError = estado.errores.confirmarClave != null,
            modifier = Modifier.fillMaxWidth()
        )

        estado.errores.confirmarClave?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            Checkbox(
                checked = estado.aceptaTerminos,
                onCheckedChange = {
                    usuarioViewModel.actualizarTerminos(it)
                },
                enabled = !estado.cargando
            )

            Text("Acepto los términos y condiciones")
        }

        estado.errores.terminos?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        estado.mensajeServidor?.let {

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                usuarioViewModel.registrarUsuario(
                    onRegistroExitoso = onNavigateToLogin
                )
            },
            enabled = !estado.cargando,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {

            if (estado.cargando) {

                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp
                )

            } else {

                Text("Registrarse")
            }
        }

        TextButton(
            onClick = onNavigateToLogin,
            enabled = !estado.cargando
        ) {
            Text("Ya tengo una cuenta")
        }
    }
}