
package com.example.alertatemprana

import com.example.alertatemprana.domain.usecases.ValidateFormUseCase
import com.example.alertatemprana.model.MedicionFormState
import org.junit.Assert.*
import org.junit.Test

class ValidateFormUseCaseTest {

    private val validator = ValidateFormUseCase()

    private val formularioValido = MedicionFormState(
        galponId = "1",
        nombreGalpon = "Galpon de prueba",
        temperatura = "25",
        humedad = "65"
    )

    @Test
    fun formularioCorrecto() {
        val resultado = validator(formularioValido)

        assertTrue(resultado.isValid)
        assertNull(resultado.errorGalponId)
        assertNull(resultado.errorNombreGalpon)
        assertNull(resultado.errorTemperatura)
        assertNull(resultado.errorHumedad)
    }

    @Test
    fun formularioVacio() {
        val resultado = validator(MedicionFormState())

        assertFalse(resultado.isValid)
        assertNotNull(resultado.errorGalponId)
        assertNotNull(resultado.errorNombreGalpon)
        assertNotNull(resultado.errorTemperatura)
        assertNotNull(resultado.errorHumedad)
    }

    @Test
    fun idGalponVacio() {
        val resultado = validator(
            formularioValido.copy(galponId = "")
        )

        assertFalse(resultado.isValid)
        assertEquals("Campo obligatorio", resultado.errorGalponId)
    }

    @Test
    fun nombreGalponVacio() {
        val resultado = validator(
            formularioValido.copy(nombreGalpon = "")
        )

        assertFalse(resultado.isValid)
        assertEquals("Campo obligatorio", resultado.errorNombreGalpon)
    }

    @Test
    fun temperaturaVacia() {
        val resultado = validator(
            formularioValido.copy(temperatura = "")
        )

        assertFalse(resultado.isValid)
        assertEquals("Campo obligatorio", resultado.errorTemperatura)
    }

    @Test
    fun temperaturaSuperiorAlLimite() {
        val resultado = validator(
            formularioValido.copy(temperatura = "150")
        )

        assertFalse(resultado.isValid)
        assertNotNull(resultado.errorTemperatura)
    }

    @Test
    fun temperaturaInferiorAlLimite() {
        val resultado = validator(
            formularioValido.copy(temperatura = "-11")
        )

        assertFalse(resultado.isValid)
        assertNotNull(resultado.errorTemperatura)
    }

    @Test
    fun temperaturaConLetras() {
        val resultado = validator(
            formularioValido.copy(temperatura = "abc")
        )

        assertFalse(resultado.isValid)
        assertNotNull(resultado.errorTemperatura)
    }

    @Test
    fun temperaturaMinimaValida() {
        val resultado = validator(
            formularioValido.copy(temperatura = "-10")
        )

        assertTrue(resultado.isValid)
        assertNull(resultado.errorTemperatura)
    }

    @Test
    fun temperaturaMaximaValida() {
        val resultado = validator(
            formularioValido.copy(temperatura = "60")
        )

        assertTrue(resultado.isValid)
        assertNull(resultado.errorTemperatura)
    }

    @Test
    fun humedadVacia() {
        val resultado = validator(
            formularioValido.copy(humedad = "")
        )

        assertFalse(resultado.isValid)
        assertEquals("Campo obligatorio", resultado.errorHumedad)
    }

    @Test
    fun humedadSuperiorAlLimite() {
        val resultado = validator(
            formularioValido.copy(humedad = "120")
        )

        assertFalse(resultado.isValid)
        assertNotNull(resultado.errorHumedad)
    }

    @Test
    fun humedadNegativa() {
        val resultado = validator(
            formularioValido.copy(humedad = "-1")
        )

        assertFalse(resultado.isValid)
        assertNotNull(resultado.errorHumedad)
    }

    @Test
    fun humedadConLetras() {
        val resultado = validator(
            formularioValido.copy(humedad = "abc")
        )

        assertFalse(resultado.isValid)
        assertNotNull(resultado.errorHumedad)
    }

    @Test
    fun humedadMinimaValida() {
        val resultado = validator(
            formularioValido.copy(humedad = "0")
        )

        assertTrue(resultado.isValid)
        assertNull(resultado.errorHumedad)
    }

    @Test
    fun humedadMaximaValida() {
        val resultado = validator(
            formularioValido.copy(humedad = "100")
        )

        assertTrue(resultado.isValid)
        assertNull(resultado.errorHumedad)
    }
}
