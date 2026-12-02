package com.proyecto.gastos.com.proyecto.servicio;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class PoliticaContrasenaTest {

    @Test
    void exigeOchoCaracteresYRespetaElLimiteDeSetentaYDosBytes() {
        assertThrows(IllegalArgumentException.class,
                () -> PoliticaContrasena.validar("1234567"));
        assertDoesNotThrow(() -> PoliticaContrasena.validar("12345678"));
        assertDoesNotThrow(() -> PoliticaContrasena.validar("é".repeat(36)));
        assertThrows(IllegalArgumentException.class,
                () -> PoliticaContrasena.validar("é".repeat(37)));
    }
}
