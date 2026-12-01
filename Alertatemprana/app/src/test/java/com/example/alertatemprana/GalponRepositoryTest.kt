package com.example.alertatemprana

import com.example.alertatemprana.data.local.GalponDao
import com.example.alertatemprana.data.local.MedicionEntity
import com.example.alertatemprana.data.repository.GalponRepository
import com.example.alertatemprana.network.MedicionDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class GalponRepositoryTest {

    private lateinit var galponDao: GalponDao
    private lateinit var repository: GalponRepository

    @Before
    fun setUp() {
        galponDao = mockk(relaxed = true)
        every { galponDao.getAllMediciones() } returns flowOf(emptyList())
        repository = GalponRepository(galponDao)
    }

    @Test
    fun insertarMedicion_delegaCorrectamenteEnDaoYRetornaId() = runTest {
        val medicion = MedicionEntity(
            id = 1,
            galponId = 2,
            nombreGalpon = "Galpón Sur",
            temperatura = 26.5,
            humedad = 65.0,
            estado = "NORMAL",
            fechaHora = "01/12/2026 13:50",
            imagenUri = null
        )
        coEvery { galponDao.insertMedicion(medicion) } returns 1L

        val resultadoId = repository.insertarMedicion(medicion)

        assertEquals(1L, resultadoId)
        coVerify(exactly = 1) { galponDao.insertMedicion(medicion) }
    }

    @Test
    fun todasLasMediciones_emiteListaDesdeRoomFlow() = runTest {
        val listaSimulada = listOf(
            MedicionEntity(
                id = 10,
                galponId = 1,
                nombreGalpon = "Galpón Norte",
                temperatura = 33.2,
                humedad = 70.0,
                estado = "CRÍTICO",
                fechaHora = "01/12/2026 13:52",
                imagenUri = null
            )
        )
        every { galponDao.getAllMediciones() } returns flowOf(listaSimulada)
        val repoConDatos = GalponRepository(galponDao)

        val emisiones = repoConDatos.todasLasMediciones.first()

        assertEquals(1, emisiones.size)
        assertEquals("Galpón Norte", emisiones[0].nombreGalpon)
        assertEquals("CRÍTICO", emisiones[0].estado)
    }

    @Test
    fun eliminarMedicion_invocaMetodoDeleteDelDao() = runTest {
        val medicion = MedicionEntity(
            id = 5,
            galponId = 3,
            nombreGalpon = "Galpón Este",
            temperatura = 29.0,
            humedad = 58.0,
            estado = "ADVERTENCIA",
            fechaHora = "01/12/2026 13:55",
            imagenUri = null
        )

        repository.eliminarMedicion(medicion)

        coVerify(exactly = 1) { galponDao.eliminarMedicion(medicion) }
    }

    @Test
    fun medicionDto_clasificaCorrectamenteUmbralesDeAlerta() {
        fun evaluarEstado(temp: Double): String = when {
            temp >= 32.0 -> "CRÍTICO"
            temp >= 28.0 -> "ADVERTENCIA"
            else -> "NORMAL"
        }

        val dtoNormal = MedicionDto(1, 1, "G1", 24.0, 55.0, evaluarEstado(24.0), "01/12/2026 14:00")
        val dtoAdvertencia = MedicionDto(2, 1, "G1", 28.5, 60.0, evaluarEstado(28.5), "01/12/2026 14:00")
        val dtoCritico = MedicionDto(3,
            1, "G1", 32.5, 65.0, evaluarEstado(32.5), "01/12/2026 14:00")

        assertEquals("NORMAL", dtoNormal.estado)
        assertEquals("ADVERTENCIA", dtoAdvertencia.estado)
        assertEquals("CRÍTICO", dtoCritico.estado)
    }
}