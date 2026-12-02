package com.proyecto.gastos.com.proyecto.servicio;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Objects;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class IntentosInicioSesionService {

    private static final int MAX_INTENTOS = 5;
    private static final int MINUTOS_VENTANA = 15;
    private static final int MINUTOS_BLOQUEO = 15;
    private final JdbcTemplate jdbcTemplate;

    public IntentosInicioSesionService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean estaBloqueado(String nombreUsuario, String direccionIp) {
        Boolean bloqueado = jdbcTemplate.queryForObject("""
                select exists (
                    select 1
                    from intentos_inicio_sesion
                    where usuario_hash = ?
                      and direccion_ip = ?
                      and bloqueado_hasta > current_timestamp
                )
                """, Boolean.class, hashUsuario(nombreUsuario), validarIp(direccionIp));
        if (bloqueado == null) {
            throw new IllegalStateException("No se pudo comprobar el límite de inicio de sesión");
        }
        return bloqueado;
    }

    public void registrarFallo(String nombreUsuario, String direccionIp) {
        jdbcTemplate.update("""
                insert into intentos_inicio_sesion (
                    usuario_hash, direccion_ip, intentos, inicio_ventana, bloqueado_hasta
                ) values (?, ?, 1, current_timestamp, null)
                on conflict (usuario_hash, direccion_ip) do update set
                    intentos = case
                        when intentos_inicio_sesion.inicio_ventana
                                <= current_timestamp - (? * interval '1 minute')
                            then 1
                        else intentos_inicio_sesion.intentos + 1
                    end,
                    inicio_ventana = case
                        when intentos_inicio_sesion.inicio_ventana
                                <= current_timestamp - (? * interval '1 minute')
                            then current_timestamp
                        else intentos_inicio_sesion.inicio_ventana
                    end,
                    bloqueado_hasta = case
                        when intentos_inicio_sesion.inicio_ventana
                                <= current_timestamp - (? * interval '1 minute')
                            then null
                        when intentos_inicio_sesion.intentos + 1 >= ?
                            then current_timestamp + (? * interval '1 minute')
                        else intentos_inicio_sesion.bloqueado_hasta
                    end
                """, hashUsuario(nombreUsuario), validarIp(direccionIp),
                MINUTOS_VENTANA, MINUTOS_VENTANA, MINUTOS_VENTANA,
                MAX_INTENTOS, MINUTOS_BLOQUEO);
    }

    public void limpiar(String nombreUsuario, String direccionIp) {
        jdbcTemplate.update("""
                delete from intentos_inicio_sesion
                where usuario_hash = ? and direccion_ip = ?
                """, hashUsuario(nombreUsuario), validarIp(direccionIp));
    }

    @Scheduled(cron = "0 0 3 * * *")
    public void eliminarIntentosAntiguos() {
        jdbcTemplate.update("""
                delete from intentos_inicio_sesion
                where inicio_ventana < current_timestamp - interval '1 day'
                  and (bloqueado_hasta is null or bloqueado_hasta < current_timestamp)
                """);
    }

    private String hashUsuario(String nombreUsuario) {
        Objects.requireNonNull(nombreUsuario, "El nombre de usuario es obligatorio");
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(
                    nombreUsuario.strip().toLowerCase(Locale.ROOT)
                            .getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no está disponible", e);
        }
    }

    private String validarIp(String direccionIp) {
        if (direccionIp == null || direccionIp.isBlank() || direccionIp.length() > 45) {
            throw new IllegalArgumentException("La dirección IP no es válida");
        }
        return direccionIp;
    }
}
