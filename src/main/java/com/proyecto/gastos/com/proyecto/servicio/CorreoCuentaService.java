package com.proyecto.gastos.com.proyecto.servicio;

import com.proyecto.gastos.com.proyecto.modelo.Usuario;
import com.proyecto.gastos.com.proyecto.repositorio.UsuarioRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CorreoCuentaService {

    private static final Logger LOGGER = Logger.getLogger(CorreoCuentaService.class.getName());
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String VERIFICACION = "VERIFICACION";
    private static final String RECUPERACION = "RECUPERACION";
    private static final int MINUTOS_RECUPERACION = 30;
    private static final int HORAS_VERIFICACION = 24;
    private static final int MINUTOS_ENTRE_SOLICITUDES = 15;

    private final UsuarioRepository usuarioRepository;
    private final JdbcTemplate jdbcTemplate;
    private final JavaMailSender mailSender;
    private final PasswordEncoder passwordEncoder;
    private final String baseUrl;
    private final String remitente;

    public CorreoCuentaService(UsuarioRepository usuarioRepository,
            JdbcTemplate jdbcTemplate, JavaMailSender mailSender,
            PasswordEncoder passwordEncoder,
            @Value("${app.base-url:http://localhost:8080}") String baseUrl,
            @Value("${app.mail.from:no-reply@control-gastos.local}") String remitente) {
        this.usuarioRepository = usuarioRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.mailSender = mailSender;
        this.passwordEncoder = passwordEncoder;
        this.baseUrl = baseUrl.replaceAll("/+$", "");
        this.remitente = remitente;
    }

    public void actualizarCorreo(int usuarioId, String correo) {
        String normalizado = ValidacionCorreo.normalizar(correo);
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("La cuenta ya no está disponible"));
        if (normalizado != null
                && usuarioRepository.existsByEmailIgnoreCaseAndIdNot(normalizado, usuarioId)) {
            throw new IllegalArgumentException("Ese correo ya está asociado a una cuenta");
        }

        usuario.setEmail(normalizado);
        usuario.setEmailVerificado(false);
        usuarioRepository.save(usuario);
        jdbcTemplate.update(
                "delete from tokens_cuenta where usuario_id = ? and proposito = ?",
                usuarioId, VERIFICACION);
        if (normalizado != null) {
            enviarVerificacionPendiente(usuario);
        } else {
            jdbcTemplate.update("delete from tokens_cuenta where usuario_id = ?",
                    usuarioId);
        }
    }

    @Transactional
    public void enviarVerificacionPendiente(int usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("La cuenta ya no está disponible"));
        enviarVerificacionPendiente(usuario);
    }

    public void solicitarRecuperacion(String correo) {
        String normalizado = ValidacionCorreo.normalizar(correo);
        if (normalizado == null) {
            return;
        }
        usuarioRepository.findByEmailIgnoreCaseAndEmailVerificadoTrue(normalizado)
                .ifPresent(usuario -> {
                    if (!haySolicitudReciente(usuario.getId(), RECUPERACION)) {
                        String token = crearToken(usuario, RECUPERACION,
                                Duration.ofMinutes(MINUTOS_RECUPERACION));
                        try {
                            enviarMensaje(usuario.getEmail(),
                                    asunto(usuario, "Restablece tu contraseña",
                                            "Reset your password"),
                                    mensajeRecuperacion(usuario, token));
                        } catch (MailException e) {
                            jdbcTemplate.update("delete from tokens_cuenta where token_hash = ?",
                                    hashToken(token));
                            LOGGER.log(Level.SEVERE,
                                    "Falló un correo de recuperación ({0})",
                                    e.getClass().getSimpleName());
                        }
                    }
                });
    }

    @Transactional
    public boolean verificarCorreo(String token) {
        TokenCuenta tokenValido = consumirToken(token, VERIFICACION);
        if (tokenValido == null) {
            return false;
        }
        int actualizados = jdbcTemplate.update("""
                update usuarios
                set email_verificado = true
                where id = ? and lower(email) = lower(?) and email_verificado = false
                """, tokenValido.usuarioId(), tokenValido.email());
        return actualizados == 1;
    }

    @Transactional
    public void restablecerContrasena(String token, String nuevaContrasena) {
        PoliticaContrasena.validar(nuevaContrasena);
        TokenCuenta tokenValido = consumirToken(token, RECUPERACION);
        if (tokenValido == null) {
            throw new IllegalArgumentException(
                    "El enlace no es válido o venció. Solicita uno nuevo.");
        }
        int actualizados = jdbcTemplate.update("""
                update usuarios
                set password_hash = ?
                where id = ? and lower(email) = lower(?) and email_verificado = true
                """, passwordEncoder.encode(nuevaContrasena),
                tokenValido.usuarioId(), tokenValido.email());
        if (actualizados != 1) {
            throw new IllegalArgumentException(
                    "El enlace no es válido o venció. Solicita uno nuevo.");
        }
        jdbcTemplate.update(
                "delete from tokens_cuenta where usuario_id = ? and proposito = ?",
                tokenValido.usuarioId(), RECUPERACION);
    }

    private void enviarVerificacionPendiente(Usuario usuario) {
        if (usuario.getEmail() == null || usuario.getEmail().isBlank()) {
            throw new IllegalArgumentException("Añade un correo antes de verificarlo");
        }
        String token = crearToken(usuario, VERIFICACION,
                Duration.ofHours(HORAS_VERIFICACION));
        enviarMensaje(usuario.getEmail(),
                asunto(usuario, "Verifica tu correo", "Verify your email"),
                mensajeVerificacion(usuario, token));
    }

    private String crearToken(Usuario usuario, String proposito, Duration duracion) {
        String token = generarToken();
        jdbcTemplate.update(
                "delete from tokens_cuenta where usuario_id = ? and proposito = ?",
                usuario.getId(), proposito);
        jdbcTemplate.update("""
                insert into tokens_cuenta (
                    token_hash, usuario_id, email_destino, proposito, expira_en
                ) values (?, ?, ?, ?, current_timestamp + (? * interval '1 second'))
                """, hashToken(token), usuario.getId(), usuario.getEmail(),
                proposito, duracion.toSeconds());
        return token;
    }

    private boolean haySolicitudReciente(int usuarioId, String proposito) {
        Boolean reciente = jdbcTemplate.queryForObject("""
                select exists (
                    select 1
                    from tokens_cuenta
                    where usuario_id = ?
                      and proposito = ?
                      and creado_en > current_timestamp - (? * interval '1 minute')
                )
                """, Boolean.class, usuarioId, proposito, MINUTOS_ENTRE_SOLICITUDES);
        if (reciente == null) {
            throw new IllegalStateException("No se pudo comprobar el tiempo de espera del correo");
        }
        return reciente;
    }

    @Scheduled(cron = "0 15 3 * * *")
    public void eliminarTokensExpirados() {
        jdbcTemplate.update("delete from tokens_cuenta where expira_en <= current_timestamp");
    }

    private TokenCuenta consumirToken(String token, String proposito) {
        if (token == null || token.isBlank()) {
            return null;
        }
        List<TokenCuenta> encontrados = jdbcTemplate.query("""
                delete from tokens_cuenta
                where token_hash = ?
                  and proposito = ?
                  and expira_en > current_timestamp
                returning usuario_id, email_destino
                """, (rs, rowNum) -> new TokenCuenta(
                        rs.getInt("usuario_id"), rs.getString("email_destino")),
                hashToken(token), proposito);
        return encontrados.isEmpty() ? null : encontrados.get(0);
    }

    private String generarToken() {
        byte[] datos = new byte[32];
        RANDOM.nextBytes(datos);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(datos);
    }

    private String hashToken(String token) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no está disponible", e);
        }
    }

    private String asunto(Usuario usuario, String espanol, String ingles) {
        return "en".equals(usuario.getLanguageCode()) ? ingles : espanol;
    }

    private String mensajeVerificacion(Usuario usuario, String token) {
        String enlace = baseUrl + "/verificar-correo?token=" + token;
        return "en".equals(usuario.getLanguageCode())
                ? "Verify your recovery email by opening this link:\n" + enlace
                        + "\nThe link expires in 24 hours."
                : "Verifica tu correo de recuperación abriendo este enlace:\n" + enlace
                        + "\nEl enlace vence en 24 horas.";
    }

    private String mensajeRecuperacion(Usuario usuario, String token) {
        String enlace = baseUrl + "/restablecer-contrasena?token=" + token;
        return "en".equals(usuario.getLanguageCode())
                ? "To reset your password, open this link:\n" + enlace
                        + "\nThe link expires in 30 minutes. If you did not request this, ignore this email."
                : "Para cambiar tu contraseña, abre este enlace:\n" + enlace
                        + "\nEl enlace vence en 30 minutos. Si no lo solicitaste, ignora este correo.";
    }

    private void enviarMensaje(String destino, String asunto, String texto) {
        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setFrom(remitente);
        mensaje.setTo(destino);
        mensaje.setSubject(asunto);
        mensaje.setText(texto);
        mailSender.send(mensaje);
    }

    private record TokenCuenta(int usuarioId, String email) {
    }
}
