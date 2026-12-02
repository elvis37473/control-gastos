package com.proyecto.gastos.com.proyecto.inicializacion;

import com.proyecto.gastos.com.proyecto.modelo.Movimiento;
import com.proyecto.gastos.com.proyecto.modelo.Presupuesto;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public final class DatosDeEjemplo {

    private DatosDeEjemplo() {
    }

    public static List<Movimiento> generarMovimientos(Clock reloj) {
        List<Movimiento> lista = new ArrayList<>();
        LocalDate hoy = LocalDate.now(reloj);
        YearMonth mesActual = YearMonth.from(hoy);
        List<String> categorias = Movimiento.CATEGORIAS_GASTO;
        double[] gastosMesCompleto = {735000, 170000, 810000, 150000, 100000, 30000, 120000};
        String[][] descripciones = {
                {"Mercado del mes", "Domicilios y restaurantes"},
                {"Tarjeta de transporte", "Taxi"},
                {"Arriendo", "Administración"},
                {"Energía y agua", "Internet y celular"},
                {"Cine con amigos", "Suscripción de streaming"},
                {"Consulta médica", "Medicamentos"},
                {"Libros y copias", "Curso en línea"}
        };
        double[] factorPorMes = {0.80, 0.90, 0.70, 1.00, 0.85, 1.00};

        for (int i = 0; i < 6; i++) {
            YearMonth mes = mesActual.minusMonths(5 - i);
            boolean esMesActual = mes.equals(mesActual);
            int ultimoDia = mes.lengthOfMonth();
            double avance = 1.0;
            if (esMesActual) {
                ultimoDia = hoy.getDayOfMonth();
                avance = (double) ultimoDia / mes.lengthOfMonth();
            }
            double factor = factorPorMes[i] * avance;

            lista.add(new Movimiento(Movimiento.INGRESO, 3000000,
                    mes.atDay(1), "Salario", "Pago mensual"));

            if (i % 2 == 0) {
                lista.add(new Movimiento(Movimiento.INGRESO, 350000,
                        mes.atDay(Math.min(15, ultimoDia)), "Ingreso extra", "Trabajo freelance"));
            }

            for (int c = 0; c < categorias.size(); c++) {
                double total = Math.round(gastosMesCompleto[c] * factor / 1000) * 1000;
                if (total > 0) {
                    double primero = Math.round(total * 0.6 / 1000) * 1000;
                    double segundo = total - primero;
                    int dia1;
                    int dia2;
                    if (esMesActual) {
                        int cantidadMovimientos = categorias.size() * 2;
                        dia1 = 1 + (int) Math.round((double) (c * 2) * (ultimoDia - 1)
                                / (cantidadMovimientos - 1));
                        dia2 = 1 + (int) Math.round((double) (c * 2 + 1) * (ultimoDia - 1)
                                / (cantidadMovimientos - 1));
                    } else {
                        dia1 = Math.min(3 + c * 2, ultimoDia);
                        dia2 = Math.min(16 + c * 2, ultimoDia);
                    }

                    if (primero > 0) {
                        lista.add(new Movimiento(Movimiento.GASTO, primero,
                                mes.atDay(dia1), categorias.get(c), descripciones[c][0]));
                    }
                    if (segundo > 0) {
                        lista.add(new Movimiento(Movimiento.GASTO, segundo,
                                mes.atDay(dia2), categorias.get(c), descripciones[c][1]));
                    }
                }
            }
        }
        return lista;
    }

    public static List<Presupuesto> generarPresupuestos(Clock reloj) {
        List<Presupuesto> lista = new ArrayList<>();
        YearMonth mesActual = YearMonth.now(reloj);
        List<String> categorias = Movimiento.CATEGORIAS_GASTO;
        double[] valores = {700000, 200000, 900000, 300000, 250000, 150000, 200000};

        for (int i = 0; i < 6; i++) {
            YearMonth mes = mesActual.minusMonths(5 - i);
            for (int c = 0; c < categorias.size(); c++) {
                lista.add(new Presupuesto(mes, categorias.get(c), valores[c]));
            }
        }
        return lista;
    }
}
