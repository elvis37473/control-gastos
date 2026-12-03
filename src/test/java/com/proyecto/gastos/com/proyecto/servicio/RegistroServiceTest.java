package com.proyecto.gastos.com.proyecto.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.proyecto.gastos.com.proyecto.modelo.Usuario;
import com.proyecto.gastos.com.proyecto.repositorio.MovimientoRepository;
import com.proyecto.gastos.com.proyecto.repositorio.PresupuestoRepository;
import com.proyecto.gastos.com.proyecto.repositorio.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class RegistroServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private MovimientoRepository movimientoRepository;

    @Mock
    private PresupuestoRepository presupuestoRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JdbcTemplate jdbcTemplate;

    @InjectMocks
    private RegistroService registroService;

    @Test
    void registraUsuarioSinCrearMovimientosNiPresupuestosDeEjemplo() {
        when(usuarioRepository.count()).thenReturn(1L);
        when(passwordEncoder.encode("Clave-segura-123")).thenReturn("hash");
        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Usuario usuario = registroService.registrar(
                "usuario1", "Clave-segura-123", "es", "CO");

        assertEquals("usuario1", usuario.getNombreUsuario());
        verifyNoInteractions(movimientoRepository, presupuestoRepository, jdbcTemplate);
    }
}
