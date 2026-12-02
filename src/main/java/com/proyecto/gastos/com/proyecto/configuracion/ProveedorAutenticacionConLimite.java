package com.proyecto.gastos.com.proyecto.configuracion;

import com.proyecto.gastos.com.proyecto.servicio.IntentosInicioSesionService;
import java.util.Objects;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.WebAuthenticationDetails;

final class ProveedorAutenticacionConLimite implements AuthenticationProvider {

    private final AuthenticationProvider proveedor;
    private final IntentosInicioSesionService intentosService;

    ProveedorAutenticacionConLimite(AuthenticationProvider proveedor,
            IntentosInicioSesionService intentosService) {
        this.proveedor = Objects.requireNonNull(proveedor);
        this.intentosService = Objects.requireNonNull(intentosService);
    }

    @Override
    public Authentication authenticate(Authentication autenticacion)
            throws AuthenticationException {
        String nombreUsuario = autenticacion.getName();
        String direccionIp = obtenerDireccionIp(autenticacion);
        if (intentosService.estaBloqueado(nombreUsuario, direccionIp)) {
            throw new LockedException("Demasiados intentos fallidos");
        }

        try {
            Authentication resultado = proveedor.authenticate(autenticacion);
            if (resultado != null) {
                intentosService.limpiar(nombreUsuario, direccionIp);
            }
            return resultado;
        } catch (BadCredentialsException e) {
            intentosService.registrarFallo(nombreUsuario, direccionIp);
            throw e;
        }
    }

    @Override
    public boolean supports(Class<?> tipoAutenticacion) {
        return proveedor.supports(tipoAutenticacion);
    }

    private String obtenerDireccionIp(Authentication autenticacion) {
        if (autenticacion.getDetails() instanceof WebAuthenticationDetails detalles) {
            return detalles.getRemoteAddress();
        }
        throw new IllegalStateException(
                "La solicitud de inicio de sesión no contiene la dirección IP del cliente");
    }
}
