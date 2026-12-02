package com.proyecto.gastos.com.proyecto.configuracion;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.proyecto.gastos.com.proyecto.servicio.IntentosInicioSesionService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.web.authentication.WebAuthenticationDetails;

class ProveedorAutenticacionConLimiteTest {

    @Test
    void registraLosIntentosFallidosParaUsuarioEIp() {
        AuthenticationProvider delegado = mock(AuthenticationProvider.class);
        IntentosInicioSesionService intentos = mock(IntentosInicioSesionService.class);
        ProveedorAutenticacionConLimite proveedor =
                new ProveedorAutenticacionConLimite(delegado, intentos);
        UsernamePasswordAuthenticationToken autenticacion = crearAutenticacion();
        when(intentos.estaBloqueado("persona", "203.0.113.7")).thenReturn(false);
        when(delegado.authenticate(autenticacion))
                .thenThrow(new BadCredentialsException("Credenciales inválidas"));

        assertThrows(BadCredentialsException.class, () -> proveedor.authenticate(autenticacion));

        verify(intentos).registrarFallo("persona", "203.0.113.7");
    }

    @Test
    void rechazaUnIntentoDuranteElBloqueoSinConsultarCredenciales() {
        AuthenticationProvider delegado = mock(AuthenticationProvider.class);
        IntentosInicioSesionService intentos = mock(IntentosInicioSesionService.class);
        ProveedorAutenticacionConLimite proveedor =
                new ProveedorAutenticacionConLimite(delegado, intentos);
        UsernamePasswordAuthenticationToken autenticacion = crearAutenticacion();
        when(intentos.estaBloqueado("persona", "203.0.113.7")).thenReturn(true);

        assertThrows(LockedException.class, () -> proveedor.authenticate(autenticacion));

        verify(delegado, never()).authenticate(autenticacion);
        verify(intentos, never()).registrarFallo("persona", "203.0.113.7");
    }

    @Test
    void limpiaLosIntentosDespuesDeUnInicioDeSesionCorrecto() {
        AuthenticationProvider delegado = mock(AuthenticationProvider.class);
        IntentosInicioSesionService intentos = mock(IntentosInicioSesionService.class);
        ProveedorAutenticacionConLimite proveedor =
                new ProveedorAutenticacionConLimite(delegado, intentos);
        UsernamePasswordAuthenticationToken autenticacion = crearAutenticacion();
        UsernamePasswordAuthenticationToken resultado =
                UsernamePasswordAuthenticationToken.authenticated("persona", null, java.util.List.of());
        when(intentos.estaBloqueado("persona", "203.0.113.7")).thenReturn(false);
        when(delegado.authenticate(autenticacion)).thenReturn(resultado);

        assertSame(resultado, proveedor.authenticate(autenticacion));

        verify(intentos).limpiar("persona", "203.0.113.7");
    }

    private UsernamePasswordAuthenticationToken crearAutenticacion() {
        MockHttpServletRequest solicitud = new MockHttpServletRequest();
        solicitud.setRemoteAddr("203.0.113.7");
        UsernamePasswordAuthenticationToken autenticacion =
                UsernamePasswordAuthenticationToken.unauthenticated("persona", "incorrecta");
        autenticacion.setDetails(new WebAuthenticationDetails(solicitud));
        return autenticacion;
    }
}
