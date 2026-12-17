package com.example.alertatemprana

import android.app.Application
import android.util.Patterns
import com.example.alertatemprana.data.local.SesionDataStore
import com.example.alertatemprana.data.repository.UsuarioRepository
import com.example.alertatemprana.model.*
import com.example.alertatemprana.viewmodel.UsuarioViewModel
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.Response
import java.util.regex.Pattern

@OptIn(ExperimentalCoroutinesApi::class)
class UsuarioViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    private lateinit var application: Application
    private lateinit var repository: UsuarioRepository
    private lateinit var sesionDataStore: SesionDataStore
    private lateinit var viewModel: UsuarioViewModel

    private val usuario = UsuarioDto(
        id = 1L,
        nombre = "Usuario Prueba",
        email = "usuario@prueba.cl",
        rol = "OPERARIO"
    )

    private val loginResponse = LoginResponse(
        id = 1L,
        nombre = "Usuario Prueba",
        email = "usuario@prueba.cl",
        rol = "OPERARIO",
        token = "token-prueba"
    )

    @Before
    fun preparar() {
        Dispatchers.setMain(dispatcher)

        application = mockk(relaxed = true)
        repository = mockk()
        sesionDataStore = mockk(relaxed = true)

        every {
            sesionDataStore.sesionActivaFlow
        } returns flowOf(false)

        every {
            sesionDataStore.nombreFlow
        } returns flowOf("Usuario Prueba")

        every {
            sesionDataStore.emailFlow
        } returns flowOf("usuario@prueba.cl")

        every {
            sesionDataStore.rolFlow
        } returns flowOf("OPERARIO")

        every {
            sesionDataStore.tokenFlow
        } returns flowOf("token-prueba")

        viewModel = UsuarioViewModel(
            application,
            repository,
            sesionDataStore
        )
    }

    @After
    fun finalizar() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    // ==========================================
    // INICIO DE SESIÓN
    // ==========================================

    @Test
    fun estadoInicialLogin() {
        assertEquals("", viewModel.loginState.value.correo)
        assertEquals("", viewModel.loginState.value.clave)
        assertFalse(viewModel.loginState.value.cargando)
        assertNull(viewModel.loginState.value.errorGeneral)
    }

    @Test
    fun actualizarCorreoLogin() {
        viewModel.actualizarCorreoLogin("usuario@prueba.cl")

        assertEquals(
            "usuario@prueba.cl",
            viewModel.loginState.value.correo
        )
    }

    @Test
    fun actualizarClaveLogin() {
        viewModel.actualizarClaveLogin("Prueba123")

        assertEquals(
            "Prueba123",
            viewModel.loginState.value.clave
        )
    }

    // ==========================================
    // REGISTRO
    // ==========================================

    @Test
    fun estadoInicialRegistro() {
        val estado = viewModel.registroState.value

        assertEquals("", estado.nombre)
        assertEquals("", estado.correo)
        assertEquals("", estado.clave)
        assertFalse(estado.aceptaTerminos)
        assertFalse(estado.cargando)
    }

    @Test
    fun actualizarNombreRegistro() {
        viewModel.actualizarNombreRegistro("Tomas")

        assertEquals(
            "Tomas",
            viewModel.registroState.value.nombre
        )
    }

    @Test
    fun actualizarCorreoRegistro() {
        viewModel.actualizarCorreoRegistro("usuario@prueba.cl")

        assertEquals(
            "usuario@prueba.cl",
            viewModel.registroState.value.correo
        )
    }

    @Test
    fun actualizarClaveRegistro() {
        viewModel.actualizarClaveRegistro("Prueba123")

        assertEquals(
            "Prueba123",
            viewModel.registroState.value.clave
        )
    }

    @Test
    fun actualizarConfirmacionRegistro() {
        viewModel.actualizarConfirmarClave("Prueba123")

        assertEquals(
            "Prueba123",
            viewModel.registroState.value.confirmarClave
        )
    }

    @Test
    fun aceptarTerminos() {
        viewModel.actualizarTerminos(true)

        assertTrue(
            viewModel.registroState.value.aceptaTerminos
        )
    }

    @Test
    fun rechazarTerminos() {
        viewModel.actualizarTerminos(true)
        viewModel.actualizarTerminos(false)

        assertFalse(
            viewModel.registroState.value.aceptaTerminos
        )
    }

    // ==========================================
    // PERFIL
    // ==========================================

    @Test
    fun cargarPerfilCorrectamente() = runTest {
        viewModel.cargarPerfil()

        advanceUntilIdle()

        assertEquals(
            "Usuario Prueba",
            viewModel.perfilState.value.nombre
        )
    }

    @Test
    fun actualizarNombrePerfil() {
        viewModel.actualizarNombrePerfil("Nuevo Nombre")

        assertEquals(
            "Nuevo Nombre",
            viewModel.perfilState.value.nombre
        )
    }

    @Test
    fun actualizarClavePerfil() {
        viewModel.actualizarClavePerfil("Prueba123")

        assertEquals(
            "Prueba123",
            viewModel.perfilState.value.clavePerfil
        )
    }

    @Test
    fun perfilConNombreVacio() {
        viewModel.actualizarClavePerfil("Prueba123")
        viewModel.guardarPerfil()

        assertEquals(
            "Ingresa tu nombre",
            viewModel.perfilState.value.error
        )
    }

    @Test
    fun perfilSinContrasena() {
        viewModel.actualizarNombrePerfil("Nuevo Nombre")
        viewModel.guardarPerfil()

        assertEquals(
            "Ingresa tu contraseña actual",
            viewModel.perfilState.value.error
        )
    }

    @Test
    fun actualizarPerfilCorrectamente() = runTest {
        coEvery {
            repository.actualizarPerfil(
                "token-prueba",
                "Nuevo Nombre",
                "Prueba123"
            )
        } returns Response.success(
            usuario.copy(nombre = "Nuevo Nombre")
        )

        viewModel.actualizarNombrePerfil("Nuevo Nombre")
        viewModel.actualizarClavePerfil("Prueba123")
        viewModel.guardarPerfil()

        advanceUntilIdle()

        assertEquals(
            "Perfil actualizado correctamente",
            viewModel.perfilState.value.mensajeExito
        )

        assertEquals(
            "",
            viewModel.perfilState.value.clavePerfil
        )

        assertFalse(viewModel.perfilState.value.cargando)

        coVerify(exactly = 1) {
            sesionDataStore.actualizarNombre("Nuevo Nombre")
        }
    }

    @Test
    fun perfilSinToken() = runTest {
        every {
            sesionDataStore.tokenFlow
        } returns flowOf(null)

        viewModel.actualizarNombrePerfil("Nuevo Nombre")
        viewModel.actualizarClavePerfil("Prueba123")
        viewModel.guardarPerfil()

        advanceUntilIdle()

        assertEquals(
            "Inicia sesión nuevamente",
            viewModel.perfilState.value.error
        )

        assertFalse(viewModel.perfilState.value.cargando)
    }

    @Test
    fun perfilConContrasenaIncorrecta() = runTest {
        coEvery {
            repository.actualizarPerfil(any(), any(), any())
        } returns Response.error(
            401,
            "".toResponseBody()
        )

        viewModel.actualizarNombrePerfil("Nuevo Nombre")
        viewModel.actualizarClavePerfil("Incorrecta")
        viewModel.guardarPerfil()

        advanceUntilIdle()

        assertEquals(
            "Contraseña incorrecta o sesión expirada",
            viewModel.perfilState.value.error
        )
    }

    @Test
    fun perfilSinConexion() = runTest {
        coEvery {
            repository.actualizarPerfil(any(), any(), any())
        } throws RuntimeException("Sin conexión")

        viewModel.actualizarNombrePerfil("Nuevo Nombre")
        viewModel.actualizarClavePerfil("Prueba123")
        viewModel.guardarPerfil()

        advanceUntilIdle()

        assertEquals(
            "No se pudo confirmar la actualización del perfil",
            viewModel.perfilState.value.error
        )

        assertFalse(viewModel.perfilState.value.cargando)
    }

    // ==========================================
    // CAMBIO DE CONTRASEÑA
    // ==========================================

    @Test
    fun actualizarClaveActual() {
        viewModel.actualizarClaveActual("Prueba123")

        assertEquals(
            "Prueba123",
            viewModel.perfilState.value.claveActual
        )
    }

    @Test
    fun actualizarNuevaClave() {
        viewModel.actualizarNuevaClave("Nueva1234")

        assertEquals(
            "Nueva1234",
            viewModel.perfilState.value.nuevaClave
        )
    }

    @Test
    fun actualizarConfirmarNuevaClave() {
        viewModel.actualizarConfirmarNuevaClave("Nueva1234")

        assertEquals(
            "Nueva1234",
            viewModel.perfilState.value.confirmarNuevaClave
        )
    }

    @Test
    fun cambioSinClaveActual() {
        viewModel.cambiarPassword()

        assertEquals(
            "Ingresa tu contraseña actual",
            viewModel.perfilState.value.error
        )
    }

    @Test
    fun cambioSinNuevaClave() {
        viewModel.actualizarClaveActual("Prueba123")
        viewModel.cambiarPassword()

        assertEquals(
            "Ingresa una nueva contraseña",
            viewModel.perfilState.value.error
        )
    }

    @Test
    fun nuevaClaveDemasiadoCorta() {
        viewModel.actualizarClaveActual("Prueba123")
        viewModel.actualizarNuevaClave("123")
        viewModel.cambiarPassword()

        assertEquals(
            "La contraseña debe tener al menos 8 caracteres",
            viewModel.perfilState.value.error
        )
    }

    @Test
    fun nuevaClaveIgualALaActual() {
        viewModel.actualizarClaveActual("Prueba123")
        viewModel.actualizarNuevaClave("Prueba123")
        viewModel.actualizarConfirmarNuevaClave("Prueba123")
        viewModel.cambiarPassword()

        assertEquals(
            "La nueva contraseña debe ser diferente",
            viewModel.perfilState.value.error
        )
    }

    @Test
    fun nuevasClavesNoCoinciden() {
        viewModel.actualizarClaveActual("Prueba123")
        viewModel.actualizarNuevaClave("Nueva1234")
        viewModel.actualizarConfirmarNuevaClave("Distinta123")
        viewModel.cambiarPassword()

        assertEquals(
            "Las contraseñas deben coincidir",
            viewModel.perfilState.value.error
        )
    }

    @Test
    fun cambioDeClaveCorrecto() = runTest {
        coEvery {
            repository.cambiarPassword(
                "token-prueba",
                "Prueba123",
                "Nueva1234"
            )
        } returns Response.success(
            MensajeResponse("Contraseña actualizada")
        )

        viewModel.actualizarClaveActual("Prueba123")
        viewModel.actualizarNuevaClave("Nueva1234")
        viewModel.actualizarConfirmarNuevaClave("Nueva1234")
        viewModel.cambiarPassword()

        advanceUntilIdle()

        val estado = viewModel.perfilState.value

        assertEquals(
            "Contraseña actualizada correctamente",
            estado.mensajeExito
        )

        assertEquals("", estado.claveActual)
        assertEquals("", estado.nuevaClave)
        assertEquals("", estado.confirmarNuevaClave)
        assertFalse(estado.cargando)
    }

    @Test
    fun cambioDeClaveSinToken() = runTest {
        every {
            sesionDataStore.tokenFlow
        } returns flowOf(null)

        viewModel.actualizarClaveActual("Prueba123")
        viewModel.actualizarNuevaClave("Nueva1234")
        viewModel.actualizarConfirmarNuevaClave("Nueva1234")
        viewModel.cambiarPassword()

        advanceUntilIdle()

        assertEquals(
            "Inicia sesión nuevamente",
            viewModel.perfilState.value.error
        )
    }

    @Test
    fun cambioDeClaveRechazado() = runTest {
        coEvery {
            repository.cambiarPassword(any(), any(), any())
        } returns Response.error(
            401,
            "".toResponseBody()
        )

        viewModel.actualizarClaveActual("Incorrecta123")
        viewModel.actualizarNuevaClave("Nueva1234")
        viewModel.actualizarConfirmarNuevaClave("Nueva1234")
        viewModel.cambiarPassword()

        advanceUntilIdle()

        assertEquals(
            "Contraseña incorrecta o sesión expirada",
            viewModel.perfilState.value.error
        )
    }

    @Test
    fun cambioDeClaveSinConexion() = runTest {
        coEvery {
            repository.cambiarPassword(any(), any(), any())
        } throws RuntimeException("Sin conexión")

        viewModel.actualizarClaveActual("Prueba123")
        viewModel.actualizarNuevaClave("Nueva1234")
        viewModel.actualizarConfirmarNuevaClave("Nueva1234")
        viewModel.cambiarPassword()

        advanceUntilIdle()

        assertEquals(
            "No se pudo confirmar el cambio de contraseña",
            viewModel.perfilState.value.error
        )
    }

    // ==========================================
    // LIMPIEZA Y CIERRE DE SESIÓN
    // ==========================================

    @Test
    fun limpiarMensajesPerfil() {
        viewModel.guardarPerfil()

        assertNotNull(viewModel.perfilState.value.error)

        viewModel.limpiarMensajesPerfil()

        assertNull(viewModel.perfilState.value.error)
        assertNull(viewModel.perfilState.value.mensajeExito)
    }

    @Test
    fun cerrarSesionCorrectamente() = runTest {
        viewModel.actualizarCorreoLogin("usuario@prueba.cl")
        viewModel.actualizarClaveLogin("Prueba123")
        viewModel.actualizarNombreRegistro("Usuario")
        viewModel.actualizarNombrePerfil("Usuario")

        viewModel.cerrarSesion()

        advanceUntilIdle()

        coVerify(exactly = 1) {
            sesionDataStore.cerrarSesion()
        }

        assertEquals("", viewModel.loginState.value.correo)
        assertEquals("", viewModel.loginState.value.clave)
        assertEquals("", viewModel.registroState.value.nombre)
        assertEquals("", viewModel.perfilState.value.nombre)
    }
}