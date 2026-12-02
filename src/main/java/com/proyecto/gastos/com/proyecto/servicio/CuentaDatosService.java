package com.proyecto.gastos.com.proyecto.servicio;

import com.proyecto.gastos.com.proyecto.modelo.Movimiento;
import com.proyecto.gastos.com.proyecto.modelo.Presupuesto;
import com.proyecto.gastos.com.proyecto.modelo.Usuario;
import com.proyecto.gastos.com.proyecto.repositorio.MovimientoRepository;
import com.proyecto.gastos.com.proyecto.repositorio.PresupuestoRepository;
import com.proyecto.gastos.com.proyecto.repositorio.UsuarioRepository;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CuentaDatosService {

    private final UsuarioRepository usuarioRepository;
    private final MovimientoRepository movimientoRepository;
    private final PresupuestoRepository presupuestoRepository;
    private final PasswordEncoder passwordEncoder;

    public CuentaDatosService(UsuarioRepository usuarioRepository,
            MovimientoRepository movimientoRepository,
            PresupuestoRepository presupuestoRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.movimientoRepository = movimientoRepository;
        this.presupuestoRepository = presupuestoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public byte[] exportarDatos(Integer usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró la cuenta"));
        List<Movimiento> movimientos = movimientoRepository.findAllByUsuario_Id(usuarioId);
        List<Presupuesto> presupuestos = presupuestoRepository.findAllByUsuario_Id(usuarioId);

        StringBuilder contenido = new StringBuilder();
        contenido.append("CONTROL DE GASTOS - EXPORTACION DE DATOS\r\n");
        contenido.append("Usuario,").append(csv(usuario.getNombreUsuario())).append("\r\n");
        contenido.append("Idioma,").append(csv(usuario.getLanguageCode())).append("\r\n");
        contenido.append("Pais,").append(csv(usuario.getCountryCode())).append("\r\n");
        contenido.append("Correo,").append(csv(usuario.getEmail())).append("\r\n");
        contenido.append("\r\nMOVIMIENTOS\r\n");
        contenido.append("ID,Tipo,Valor,Fecha,Categoria,Descripcion\r\n");
        movimientos.stream()
                .sorted(java.util.Comparator.comparing(Movimiento::getFecha)
                        .thenComparing(Movimiento::getId))
                .forEach(movimiento -> contenido.append(String.join(",",
                        csv(String.valueOf(movimiento.getId())),
                        csv(movimiento.getTipo()),
                        csv(String.format(java.util.Locale.US, "%.2f", movimiento.getValor())),
                        csv(movimiento.getFecha().toString()),
                        csv(movimiento.getCategoria()),
                        csv(movimiento.getDescripcion()))).append("\r\n"));

        contenido.append("\r\nPRESUPUESTOS\r\n");
        contenido.append("ID,Mes,Categoria,Valor asignado\r\n");
        presupuestos.stream()
                .sorted(java.util.Comparator.comparing(Presupuesto::getMes)
                        .thenComparing(Presupuesto::getCategoria))
                .forEach(presupuesto -> contenido.append(String.join(",",
                        csv(String.valueOf(presupuesto.getId())),
                        csv(presupuesto.getMes().toString()),
                        csv(presupuesto.getCategoria()),
                        csv(String.format(java.util.Locale.US, "%.2f",
                                presupuesto.getValorAsignado())))).append("\r\n"));

        return contenido.toString().getBytes(StandardCharsets.UTF_8);
    }

    @Transactional
    public void eliminarCuenta(Integer usuarioId, String contrasena) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró la cuenta"));
        if (!passwordEncoder.matches(contrasena, usuario.getPasswordHash())) {
            throw new IllegalArgumentException("La contraseña no es correcta");
        }
        usuarioRepository.delete(usuario);
        usuarioRepository.flush();
    }

    private static String csv(String valor) {
        if (valor == null) {
            return "\"\"";
        }
        String limpio = valor.strip().replace("\"", "\"\"");
        if (!limpio.isEmpty() && (limpio.charAt(0) == '='
                || limpio.charAt(0) == '+' || limpio.charAt(0) == '-'
                || limpio.charAt(0) == '@')) {
            limpio = "'" + limpio;
        }
        return "\"" + limpio.replace("\r", " ").replace("\n", " ") + "\"";
    }
}
