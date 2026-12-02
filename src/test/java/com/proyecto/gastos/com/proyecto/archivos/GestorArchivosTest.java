package com.proyecto.gastos.com.proyecto.archivos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GestorArchivosTest {

    @TempDir
    Path carpetaTemporal;

    @Test
    void guardaReportesComoUtf8EnLaCarpetaDeExportaciones() throws Exception {
        Path exportaciones = carpetaTemporal.resolve("exportaciones");
        GestorArchivos gestor = new GestorArchivos(exportaciones);
        String contenido = "Categoría: Alimentación\nDescripción: Café y pan";

        assertTrue(gestor.guardarReporte("reporte-2026-11.txt", contenido));
        assertEquals(contenido, Files.readString(
                exportaciones.resolve("reporte-2026-11.txt"), StandardCharsets.UTF_8));
    }

    @Test
    void rechazaRutasFueraDeLaCarpetaDeExportaciones() {
        GestorArchivos gestor = new GestorArchivos(carpetaTemporal.resolve("exportaciones"));

        assertThrows(IllegalArgumentException.class,
                () -> gestor.guardarReporte("..\\fuera.txt", "contenido"));
    }
}
