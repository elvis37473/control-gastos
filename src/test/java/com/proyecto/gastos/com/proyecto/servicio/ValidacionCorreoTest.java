package com.proyecto.gastos.com.proyecto.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ValidacionCorreoTest {

    @Test
    void normalizaCorreoYPermiteDejarloVacio() {
        assertEquals("persona@example.com",
                ValidacionCorreo.normalizar("  Persona@Example.com "));
        assertNull(ValidacionCorreo.normalizar(" "));
        assertThrows(IllegalArgumentException.class,
                () -> ValidacionCorreo.normalizar("no-es-un-correo"));
    }
}
