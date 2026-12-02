package com.proyecto.gastos.com.proyecto.archivos;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class GestorArchivos {

    private final Path carpetaExportaciones;

    public GestorArchivos(Path carpetaExportaciones) {
        this.carpetaExportaciones = carpetaExportaciones;
    }

    public boolean guardarReporte(String nombreArchivo, String contenido) {
        if (nombreArchivo == null || nombreArchivo.isBlank() || contenido == null) {
            throw new IllegalArgumentException("El nombre y el contenido del reporte son obligatorios");
        }
        Path nombre = Path.of(nombreArchivo);
        if (nombre.isAbsolute() || nombre.getNameCount() != 1
                || nombre.toString().equals(".") || nombre.toString().equals("..")) {
            throw new IllegalArgumentException("El nombre del reporte no es válido");
        }
        try {
            Files.createDirectories(carpetaExportaciones);
            Files.writeString(carpetaExportaciones.resolve(nombre), contenido,
                    StandardCharsets.UTF_8);
            return true;
        } catch (IOException e) {
            System.err.println("No se pudo guardar el reporte: " + e.getMessage());
            return false;
        }
    }
}
