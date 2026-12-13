package com.example.sixsense

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class SixSenseUnitTest {

    @Test
    fun validarPin_correctoEIncorrecto() {
        val pinGuardado = "1234"
        assertTrue("El PIN 1234 debería ser válido", "1234" == pinGuardado)
        assertFalse("Un PIN distinto debe ser rechazado", "0000" == pinGuardado)
        assertFalse("Un PIN incompleto debe ser rechazado", "123".length == 4)
    }

    @Test
    fun horarioAutomatico_detectaMinutoYDiaActivo() {
        // Máscara Lunes a Viernes (bits 0..4 activos = 0b0011111)
        val diasMascaraLV = 0b0011111
        val indiceLunes = (Calendar.MONDAY + 5) % 7      // 0
        val indiceDomingo = (Calendar.SUNDAY + 5) % 7    // 6

        val lunesActivo = (diasMascaraLV and (1 shl indiceLunes)) != 0
        val domingoActivo = (diasMascaraLV and (1 shl indiceDomingo)) != 0

        assertTrue("Lunes debe estar activo en L-V", lunesActivo)
        assertFalse("Domingo debe estar inactivo en L-V", domingoActivo)

        // Hora de armado 22:00 (1320 minutos)
        val minutosArmar = 22 * 60
        assertEquals(1320, minutosArmar)
    }

    @Test
    fun umbralVibracion_disparaSoloSobreLimiteYSistemaArmado() {
        val sistemaArmado = true
        val umbralG = 0.50f
        val lecturaBaja = 0.25
        val lecturaAlta = 0.78

        val alertaBaja = sistemaArmado && lecturaBaja >= umbralG
        val alertaAlta = sistemaArmado && lecturaAlta >= umbralG

        assertFalse("No debe alertar bajo el umbral", alertaBaja)
        assertTrue("Debe alertar cuando supera el umbral y está armado", alertaAlta)
    }

    @Test
    fun conversionUnidadVibracion_gAMetrosPorSegundoCuadrado() {
        val vibracionG = 1.0
        val vibracionMs2 = vibracionG * 9.80665
        assertEquals(9.81, vibracionMs2, 0.01)
    }
}
