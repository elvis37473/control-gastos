package com.proyecto.gastos.com.proyecto.servicio;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.proyecto.gastos.com.proyecto.modelo.Usuario;
import com.proyecto.gastos.com.proyecto.repositorio.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;

class CorreoCuentaServiceTest {

    private final UsuarioRepository usuarios = mock(UsuarioRepository.class);
    private final JdbcTemplate jdbc = mock(JdbcTemplate.class);
    private final JavaMailSender correo = mock(JavaMailSender.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    private final CorreoCuentaService servicio = new CorreoCuentaService(
            usuarios, jdbc, correo, passwordEncoder,
            "http://localhost:8080", "no-reply@example.com");

    @Test
    void noRevelaSiElCorreoNoPerteneceAUnaCuentaVerificada() {
        when(usuarios.findByEmailIgnoreCaseAndEmailVerificadoTrue("desconocido@example.com"))
                .thenReturn(java.util.Optional.empty());

        servicio.solicitarRecuperacion("desconocido@example.com");

        verify(correo, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void limitaLasSolicitudesRepetidasDeRecuperacion() {
        Usuario usuario = mock(Usuario.class);
        when(usuario.getId()).thenReturn(9);
        when(usuario.getEmail()).thenReturn("persona@example.com");
        when(usuario.getLanguageCode()).thenReturn("es");
        when(usuarios.findByEmailIgnoreCaseAndEmailVerificadoTrue("persona@example.com"))
                .thenReturn(java.util.Optional.of(usuario));
        when(jdbc.queryForObject(anyString(), eq(Boolean.class),
                eq(9), eq("RECUPERACION"), eq(15))).thenReturn(true);

        servicio.solicitarRecuperacion("persona@example.com");

        verify(correo, never()).send(any(SimpleMailMessage.class));
    }
}
