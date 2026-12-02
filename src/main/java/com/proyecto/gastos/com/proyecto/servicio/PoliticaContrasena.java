package com.proyecto.gastos.com.proyecto.servicio;

import java.nio.charset.StandardCharsets;

public final class PoliticaContrasena {

    private PoliticaContrasena() {
    }

    public static void validar(String contrasena) {
        if (contrasena == null
                || contrasena.codePointCount(0, contrasena.length()) < 8) {
            throw new IllegalArgumentException(
                    "La contraseña debe tener al menos 8 caracteres");
        }
        if (contrasena.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                    "La contraseña no puede superar 72 bytes");
        }
    }
}
