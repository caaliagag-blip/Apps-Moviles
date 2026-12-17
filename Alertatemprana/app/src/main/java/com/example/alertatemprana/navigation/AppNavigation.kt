
package com.example.alertatemprana.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.alertatemprana.ui.screen.EvidenciaScreen
import com.example.alertatemprana.ui.screen.FormularioScreen
import com.example.alertatemprana.ui.screen.HomeScreen
import com.example.alertatemprana.ui.screen.LoginScreen
import com.example.alertatemprana.ui.screen.RegistroScreen
import com.example.alertatemprana.ui.screen.PerfilScreen
import com.example.alertatemprana.viewmodel.GalponViewModel
import com.example.alertatemprana.viewmodel.MainViewModel
import com.example.alertatemprana.viewmodel.UsuarioViewModel
import kotlinx.coroutines.flow.collectLatest

@Composable
fun AppNavigation(
    mainViewModel: MainViewModel = viewModel(),
    galponViewModel: GalponViewModel = viewModel(),
    usuarioViewModel: UsuarioViewModel = viewModel()
) {
    val sesionActiva by usuarioViewModel.sesionActiva.collectAsState(initial = null)

    if (sesionActiva == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else if (sesionActiva == true) {
        NavegacionPrincipal(
            mainViewModel = mainViewModel,
            galponViewModel = galponViewModel,
            usuarioViewModel = usuarioViewModel
        )
    } else {
        NavegacionAutenticacion(usuarioViewModel = usuarioViewModel)
    }
}

@Composable
fun NavegacionAutenticacion(usuarioViewModel: UsuarioViewModel) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                usuarioViewModel = usuarioViewModel,
                onNavigateToRegistro = {
                    navController.navigate(Screen.Registro.route)
                }
            )
        }

        composable(Screen.Registro.route) {
            RegistroScreen(
                usuarioViewModel = usuarioViewModel,
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }
    }
}

@Composable
fun NavegacionPrincipal(
    mainViewModel: MainViewModel,
    galponViewModel: GalponViewModel,
    usuarioViewModel: UsuarioViewModel
) {
    val navController = rememberNavController()

    LaunchedEffect(Unit) {
        mainViewModel.navigationEvents.collectLatest { event ->
            when (event) {
                is NavigationEvent.NavigateTo -> {
                    navController.navigate(event.route.route) {
                        launchSingleTop = true
                        if (event.route.route == Screen.Home.route) {
                            popUpTo(Screen.Home.route) {
                                inclusive = false
                            }
                        }
                    }
                }

                is NavigationEvent.PopBackStack -> {
                    navController.popBackStack()
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = galponViewModel,
                usuarioViewModel = usuarioViewModel,
                onNavigateToForm = {
                    navController.navigate(Screen.Formulario.route)
                },
                onNavigateToEvidencia = {
                    navController.navigate(Screen.Evidencia.route)
                },
                onNavigateToPerfil = {
                    navController.navigate(Screen.Perfil.route)
                }
            )
        }

        composable(Screen.Formulario.route) {
            FormularioScreen(
                mainViewModel = mainViewModel,
                galponViewModel = galponViewModel
            )
        }

        composable(Screen.Evidencia.route) {
            EvidenciaScreen(
                mainViewModel = mainViewModel,
                galponViewModel = galponViewModel
            )
        }

        composable(Screen.Perfil.route) {
            PerfilScreen(
                usuarioViewModel = usuarioViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
