package com.proyecto.gastos.com.proyecto.servicio;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Locale;
import org.junit.jupiter.api.Test;

class PreferenciasRegionalesServiceTest {

    private final PreferenciasRegionalesService servicio =
            new PreferenciasRegionalesService(null, null);

    @Test
    void omitePaisesSinMonedaYUsaUnPaisPredeterminadoValido() {
        assertDoesNotThrow(() -> servicio.obtenerPaises("en"));
        assertEquals("CO", servicio.paisSugerido(Locale.forLanguageTag("en-AQ")));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.crearLocale("en", "AQ"));
    }
}
