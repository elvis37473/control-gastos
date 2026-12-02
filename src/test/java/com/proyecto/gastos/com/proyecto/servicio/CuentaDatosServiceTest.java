package com.proyecto.gastos.com.proyecto.servicio;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.proyecto.gastos.com.proyecto.modelo.Movimiento;
import com.proyecto.gastos.com.proyecto.modelo.Presupuesto;
import com.proyecto.gastos.com.proyecto.modelo.Usuario;
import com.proyecto.gastos.com.proyecto.repositorio.MovimientoRepository;
import com.proyecto.gastos.com.proyecto.repositorio.PresupuestoRepository;
import com.proyecto.gastos.com.proyecto.repositorio.UsuarioRepository;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

class CuentaDatosServiceTest {

    private final UsuarioRepository usuarios = mock(UsuarioRepository.class);
    private final MovimientoRepository movimientos = mock(MovimientoRepository.class);
    private final PresupuestoRepository presupuestos = mock(PresupuestoRepository.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);
    private final CuentaDatosService servicio = new CuentaDatosService(
            usuarios, movimientos, presupuestos, encoder);

    @Test
    void exportaSoloLosDatosDevueltosParaLaCuentaSolicitada() {
        Usuario usuario = new Usuario("ana", "hash");
        usuario.setEmail("ana@example.com");
        Movimiento movimiento = new Movimiento(
                "GASTO", 45000, LocalDate.of(2026, 11, 20),
                "Alimentación", "Mercado");
        movimiento.setId(7);
        Presupuesto presupuesto = new Presupuesto(
                YearMonth.of(2026, 11), "Alimentación", 300000);
        presupuesto.setId(4);

        when(usuarios.findById(12)).thenReturn(Optional.of(usuario));
        when(movimientos.findAllByUsuario_Id(12)).thenReturn(List.of(movimiento));
        when(presupuestos.findAllByUsuario_Id(12)).thenReturn(List.of(presupuesto));

        String csv = new String(servicio.exportarDatos(12), java.nio.charset.StandardCharsets.UTF_8);

        assertTrue(csv.contains("ana"));
        assertTrue(csv.contains("Mercado"));
        assertTrue(csv.contains("2026-11"));
        assertFalse(csv.contains("otro_usuario"));
    }

    @Test
    void requiereLaContrasenaCorrectaParaEliminar() {
        Usuario usuario = new Usuario("ana", "hash");
        java.lang.reflect.Field idField;
        try {
            idField = Usuario.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(usuario, 12);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
        when(usuarios.findById(12)).thenReturn(Optional.of(usuario));
        when(encoder.matches("incorrecta", "hash")).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> servicio.eliminarCuenta(12, "incorrecta"));
        verify(usuarios, org.mockito.Mockito.never()).delete(usuario);
    }

    @Test
    void eliminaLaCuentaCuandoLaContrasenaCoincide() {
        Usuario usuario = new Usuario("ana", "hash");
        java.lang.reflect.Field idField;
        try {
            idField = Usuario.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(usuario, 12);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
        when(usuarios.findById(12)).thenReturn(Optional.of(usuario));
        when(encoder.matches("correcta", "hash")).thenReturn(true);

        servicio.eliminarCuenta(12, "correcta");

        verify(usuarios).delete(usuario);
        verify(usuarios).flush();
    }
}
