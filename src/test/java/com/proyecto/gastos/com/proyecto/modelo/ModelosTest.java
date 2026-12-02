package com.proyecto.gastos.com.proyecto.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.Test;

class ModelosTest {

    @Test
    void serializaMovimientoConSeparadorEnDescripcionSinRomperElFormato() {
        Movimiento original = new Movimiento(1, Movimiento.GASTO, 1234.5,
                LocalDate.of(2026, 11, 5), "Alimentación", "Compra | mercado");

        Movimiento restaurado = Movimiento.desdeLinea(original.aLinea());

        assertEquals("Compra / mercado", restaurado.getDescripcion());
        assertEquals(1234.5, restaurado.getValor());
        assertEquals(original.getFecha(), restaurado.getFecha());
    }

    @Test
    void rechazaImportesNoFinitosYDescripcionesMultilinea() {
        Movimiento importeNoFinito = new Movimiento(1, Movimiento.GASTO, Double.NaN,
                LocalDate.of(2026, 11, 5), "Alimentación", "Compra");
        Movimiento descripcionMultilinea = new Movimiento(2, Movimiento.GASTO, 100,
                LocalDate.of(2026, 11, 5), "Alimentación", "Primera línea\nSegunda línea");

        assertThrows(IllegalArgumentException.class, importeNoFinito::validar);
        assertThrows(IllegalArgumentException.class, descripcionMultilinea::validar);
    }

    @Test
    void permiteValidarMovimientoNuevoSinIdDeBaseDeDatos() {
        Movimiento movimiento = new Movimiento(Movimiento.GASTO, 100,
                LocalDate.of(2026, 11, 5), "Alimentación", "Compra");

        assertDoesNotThrow(movimiento::validar);
    }

    @Test
    void presupuestoSeSerializaYValidaCategoria() {
        Presupuesto original = new Presupuesto(
                YearMonth.of(2026, 11), "Alimentación", 700000);

        Presupuesto restaurado = Presupuesto.desdeLinea(original.aLinea());

        assertEquals(original.getMes(), restaurado.getMes());
        assertEquals(original.getCategoria(), restaurado.getCategoria());
        assertEquals(original.getValorAsignado(), restaurado.getValorAsignado());
        assertThrows(IllegalArgumentException.class,
                () -> new Presupuesto(YearMonth.of(2026, 11), " ", 100).validar());
        assertDoesNotThrow(() ->
                new Presupuesto(YearMonth.of(2026, 11), "Mascotas", 100).validar());
    }

    @Test
    void calculaGastoDelMesYCategoriaYClasificaElPorcentaje() {
        Presupuesto presupuesto = new Presupuesto(
                YearMonth.of(2026, 11), "Alimentación", 100);
        List<Movimiento> movimientos = List.of(
                new Movimiento(1, Movimiento.GASTO, 60,
                        LocalDate.of(2026, 11, 5), "Alimentación", "Mercado"),
                new Movimiento(2, Movimiento.GASTO, 40,
                        LocalDate.of(2026, 12, 1), "Alimentación", "Mercado"),
                new Movimiento(3, Movimiento.GASTO, 30,
                        LocalDate.of(2026, 11, 5), "Transporte", "Bus"),
                new Movimiento(4, Movimiento.INGRESO, 500,
                        LocalDate.of(2026, 11, 5), "Salario", "Pago"));

        double gastado = presupuesto.calcularGastado(movimientos);

        assertEquals(60, gastado);
        assertEquals(60, presupuesto.calcularPorcentaje(gastado));
        assertEquals(Presupuesto.NORMAL, Presupuesto.obtenerEstado(80));
        assertEquals(Presupuesto.ALERTA, Presupuesto.obtenerEstado(80.01));
        assertEquals(Presupuesto.SUPERADO, Presupuesto.obtenerEstado(100.01));
    }

    @Test
    void convierteYearMonthAlFormatoDeLaBaseDeDatos() {
        YearMonthAttributeConverter converter = new YearMonthAttributeConverter();

        assertEquals("2026-11", converter.convertToDatabaseColumn(YearMonth.of(2026, 11)));
        assertEquals(YearMonth.of(2026, 11), converter.convertToEntityAttribute("2026-11"));
    }
}
