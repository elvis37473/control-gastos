package com.proyecto.gastos.com.proyecto.inicializacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.proyecto.gastos.com.proyecto.modelo.Movimiento;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class DatosDeEjemploTest {

    @Test
    void generaDatosParaSeisMesesHastaLaFechaActual() {
        Clock reloj = Clock.fixed(
                Instant.parse("2026-11-05T12:00:00Z"), ZoneOffset.UTC);

        var movimientos = DatosDeEjemplo.generarMovimientos(reloj);
        var presupuestos = DatosDeEjemplo.generarPresupuestos(reloj);

        assertEquals(93, movimientos.size());
        assertEquals(42, presupuestos.size());
        assertEquals(YearMonth.of(2026, 6), YearMonth.from(
                movimientos.stream().map(Movimiento::getFecha).min(LocalDate::compareTo).orElseThrow()));
        assertFalse(movimientos.stream()
                .anyMatch(movimiento -> movimiento.getFecha().isAfter(LocalDate.of(2026, 11, 5))));
        assertEquals(353000, movimientos.stream()
                .filter(movimiento -> Movimiento.GASTO.equals(movimiento.getTipo()))
                .filter(movimiento -> YearMonth.from(movimiento.getFecha())
                        .equals(YearMonth.of(2026, 11)))
                .mapToDouble(Movimiento::getValor)
                .sum());
        movimientos.forEach(Movimiento::validar);
        presupuestos.forEach(presupuesto -> presupuesto.validar());
    }

    @Test
    void generaImportesPositivosAlInicioDelMes() {
        Clock reloj = Clock.fixed(
                Instant.parse("2026-11-01T12:00:00Z"), ZoneOffset.UTC);

        var movimientos = DatosDeEjemplo.generarMovimientos(reloj).stream()
                .filter(movimiento -> YearMonth.from(movimiento.getFecha())
                        .equals(YearMonth.of(2026, 11)))
                .toList();

        assertTrue(movimientos.stream().allMatch(movimiento -> movimiento.getValor() > 0));
        assertFalse(movimientos.stream()
                .anyMatch(movimiento -> movimiento.getFecha().isAfter(LocalDate.of(2026, 11, 1))));
    }

    @Test
    void distribuyeGastosDelMesActualHastaLaFechaDeGeneracion() {
        Clock reloj = Clock.fixed(
                Instant.parse("2026-11-08T12:00:00Z"), ZoneOffset.UTC);

        var gastosDelMes = DatosDeEjemplo.generarMovimientos(reloj).stream()
                .filter(movimiento -> Movimiento.GASTO.equals(movimiento.getTipo()))
                .filter(movimiento -> YearMonth.from(movimiento.getFecha())
                        .equals(YearMonth.of(2026, 11)))
                .toList();

        assertEquals(564000, gastosDelMes.stream()
                .mapToDouble(Movimiento::getValor)
                .sum());
        assertEquals(8, gastosDelMes.stream()
                .map(Movimiento::getFecha)
                .distinct()
                .count());
        assertFalse(gastosDelMes.stream()
                .anyMatch(movimiento -> movimiento.getFecha().isAfter(LocalDate.of(2026, 11, 8))));
    }
}
