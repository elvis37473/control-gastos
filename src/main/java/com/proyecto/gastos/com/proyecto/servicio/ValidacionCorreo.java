package com.proyecto.gastos.com.proyecto.servicio;

import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import java.util.Locale;

public final class ValidacionCorreo {

    private ValidacionCorreo() {
    }

    public static String normalizar(String correo) {
        if (correo == null || correo.isBlank()) {
            return null;
        }
        String normalizado = correo.strip();
        if (normalizado.length() > 254) {
            throw new IllegalArgumentException("El correo no puede superar 254 caracteres");
        }
        try {
            InternetAddress direccion = new InternetAddress(normalizado, true);
            direccion.validate();
            if (!normalizado.equals(direccion.getAddress())) {
                throw new IllegalArgumentException("Escribe una dirección de correo válida");
            }
        } catch (AddressException e) {
            throw new IllegalArgumentException("Escribe una dirección de correo válida", e);
        }
        return normalizado.toLowerCase(Locale.ROOT);
    }
}
