
package com.example.alertatemprana.ui.screen

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.alertatemprana.navigation.Screen
import com.example.alertatemprana.ui.components.ImagenInteligente
import com.example.alertatemprana.viewmodel.GalponViewModel
import com.example.alertatemprana.viewmodel.MainViewModel
import java.io.File

// Guarda una copia permanente de la evidencia
private fun guardarImagenLocal(
    context: Context,
    uri: Uri
): Uri? {

    var archivo: File? = null

    return try {

        val carpeta = File(
            context.filesDir,
            "evidencias"
        )

        if (!carpeta.exists()) {
            carpeta.mkdirs()
        }

        val destino = File.createTempFile(
            "evidencia_",
            ".jpg",
            carpeta
        )

        archivo = destino

        val entrada = context.contentResolver
            .openInputStream(uri)
            ?: throw IllegalStateException(
                "No se pudo abrir la imagen"
            )

        entrada.use { input ->
            destino.outputStream().use { output ->
                input.copyTo(output)
            }
        }

        if (destino.length() == 0L) {
            throw IllegalStateException(
                "La imagen está vacía"
            )
        }

        Uri.fromFile(destino)

    } catch (e: Exception) {

        archivo?.delete()

        Toast.makeText(
            context,
            "No se pudo guardar la fotografía",
            Toast.LENGTH_SHORT
        ).show()

        null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EvidenciaScreen(
    mainViewModel: MainViewModel,
    galponViewModel: GalponViewModel
) {

    val context = LocalContext.current

    val evidenciaUri by galponViewModel
        .evidenciaUri.collectAsState()

    var tempPhotoUri by remember {
        mutableStateOf<Uri?>(null)
    }

    // Seleccionar imagen desde galería
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->

        uri?.let {

            val imagenGuardada = guardarImagenLocal(
                context,
                it
            )

            imagenGuardada?.let { imagen ->
                galponViewModel.setEvidenciaUri(imagen)
            }
        }
    }

    // Capturar imagen con la cámara
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->

        if (success && tempPhotoUri != null) {

            tempPhotoUri?.let {

                val imagenGuardada = guardarImagenLocal(
                    context,
                    it
                )

                imagenGuardada?.let { imagen ->
                    galponViewModel.setEvidenciaUri(imagen)
                }
            }
        }
    }

    // Crear archivo temporal para la cámara
    fun crearUriTemporal(): Uri {

        val file = File.createTempFile(
            "evidencia_",
            ".jpg",
            context.cacheDir
        )

        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    // Solicitar permiso de cámara
    val cameraPermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { isGranted: Boolean ->

            if (isGranted) {

                val uri = crearUriTemporal()

                tempPhotoUri = uri

                cameraLauncher.launch(uri)

            } else {

                Toast.makeText(
                    context,
                    "Se requiere permiso de cámara para tomar fotos",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Captura de Evidencia Nativa")
                }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),

            horizontalAlignment = Alignment.CenterHorizontally,

            verticalArrangement = Arrangement.Center

        ) {

            ImagenInteligente(
                imageUri = evidenciaUri
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            // Confirmación de evidencia seleccionada
            if (evidenciaUri != null) {

                Text(
                    text = "Evidencia adjunta correctamente",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium
                )

            } else {

                Text(
                    text = "Selecciona o captura una fotografía",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            // Seleccionar imagen desde galería
            Button(
                onClick = {
                    galleryLauncher.launch("image/*")
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Seleccionar desde Galería")
            }

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            // Capturar fotografía
            OutlinedButton(
                onClick = {

                    val hasCameraPermission =
                        ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED

                    if (hasCameraPermission) {

                        val uri = crearUriTemporal()

                        tempPhotoUri = uri

                        cameraLauncher.launch(uri)

                    } else {

                        cameraPermissionLauncher.launch(
                            Manifest.permission.CAMERA
                        )
                    }
                },

                modifier = Modifier.fillMaxWidth()

            ) {
                Text("Tomar Foto con Cámara")
            }

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            // Continuar al formulario con la evidencia
            Button(
                onClick = {
                    mainViewModel.navigateTo(Screen.Formulario)
                },

                enabled = evidenciaUri != null,

                modifier = Modifier.fillMaxWidth()

            ) {
                Text("Continuar")
            }

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            // Regresar a la pantalla principal
            Button(
                onClick = {
                    mainViewModel.navigateTo(Screen.Home)
                },

                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                ),

                modifier = Modifier.fillMaxWidth()

            ) {
                Text("Volver al Inicio")
            }
        }
    }
}
