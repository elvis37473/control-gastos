package com.proyecto.gastos.com.proyecto.servicio;

import com.proyecto.gastos.com.proyecto.inicializacion.InicializadorDatos;
import com.proyecto.gastos.com.proyecto.modelo.Usuario;
import com.proyecto.gastos.com.proyecto.repositorio.MovimientoRepository;
import com.proyecto.gastos.com.proyecto.repositorio.PresupuestoRepository;
import com.proyecto.gastos.com.proyecto.repositorio.UsuarioRepository;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistroService {

    private static final Pattern NOMBRE_VALIDO = Pattern.compile("[a-z0-9._-]{3,30}");
    private static final Set<String> IDIOMAS_ADMITIDOS = Set.of("es", "en");
    private static final Set<String> PAISES_ADMITIDOS = Set.of(Locale.getISOCountries());

    private final UsuarioRepository usuarioRepository;
    private final MovimientoRepository movimientoRepository;
    private final PresupuestoRepository presupuestoRepository;
    private final InicializadorDatos inicializadorDatos;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;
    private final String codigoInvitacion;

    public RegistroService(UsuarioRepository usuarioRepository,
            MovimientoRepository movimientoRepository,
            PresupuestoRepository presupuestoRepository,
            InicializadorDatos inicializadorDatos,
            PasswordEncoder passwordEncoder,
            JdbcTemplate jdbcTemplate,
            @Value("${app.registration-code:}") String codigoInvitacion) {
        this.usuarioRepository = usuarioRepository;
        this.movimientoRepository = movimientoRepository;
        this.presupuestoRepository = presupuestoRepository;
        this.inicializadorDatos = inicializadorDatos;
        this.passwordEncoder = passwordEncoder;
        this.jdbcTemplate = jdbcTemplate;
        this.codigoInvitacion = codigoInvitacion;
    }

    @Transactional
    public Usuario registrar(String nombreUsuario, String contrasena) {
        return registrar(nombreUsuario, contrasena, "es", "CO");
    }

    @Transactional
    public Usuario registrar(String nombreUsuario, String contrasena,
            String idioma, String pais) {
        return registrar(nombreUsuario, contrasena, idioma, pais, null);
    }

    @Transactional
    public Usuario registrar(String nombreUsuario, String contrasena,
            String idioma, String pais, String correo) {
        return registrar(nombreUsuario, contrasena, idioma, pais, correo, null);
    }

    @Transactional
    public Usuario registrar(String nombreUsuario, String contrasena,
            String idioma, String pais, String correo, String codigoIntroducido) {
        if (!codigoInvitacion.isBlank()
                && (codigoIntroducido == null
                        || !codigoInvitacion.equals(codigoIntroducido.strip()))) {
            throw new IllegalArgumentException(
                    "Necesitas un código de invitación válido");
        }
        String nombreNormalizado = normalizarNombre(nombreUsuario);
        PoliticaContrasena.validar(contrasena);
        String idiomaValidado = validarIdioma(idioma);
        String paisValidado = validarPais(pais);
        String correoValidado = ValidacionCorreo.normalizar(correo);
        if (usuarioRepository.existsByNombreUsuarioIgnoreCase(nombreNormalizado)) {
            throw new IllegalArgumentException("Ese nombre de usuario ya está registrado");
        }
        if (correoValidado != null && usuarioRepository.existsByEmailIgnoreCase(correoValidado)) {
            throw new IllegalArgumentException("Ese correo ya está asociado a una cuenta");
        }

        boolean esPrimerUsuario = usuarioRepository.count() == 0;
        Usuario nuevoUsuario = new Usuario(
                nombreNormalizado, passwordEncoder.encode(contrasena),
                idiomaValidado, paisValidado);
        nuevoUsuario.setEmail(correoValidado);
        Usuario usuario = usuarioRepository.save(nuevoUsuario);

        if (esPrimerUsuario) {
            movimientoRepository.asignarSinUsuario(usuario);
            presupuestoRepository.asignarSinUsuario(usuario);
        }

        inicializadorDatos.inicializarParaUsuario(usuario);

        if (esPrimerUsuario) {
            jdbcTemplate.execute("ALTER TABLE movimientos ALTER COLUMN usuario_id SET NOT NULL");
            jdbcTemplate.execute("ALTER TABLE presupuestos ALTER COLUMN usuario_id SET NOT NULL");
        }

        return usuario;
    }

    private String validarIdioma(String idioma) {
        if (idioma == null || !IDIOMAS_ADMITIDOS.contains(idioma.toLowerCase(Locale.ROOT))) {
            throw new IllegalArgumentException("Selecciona español o inglés");
        }
        return idioma.toLowerCase(Locale.ROOT);
    }

    private String validarPais(String pais) {
        if (pais == null) {
            throw new IllegalArgumentException("Selecciona un país");
        }
        String codigo = pais.strip().toUpperCase(Locale.ROOT);
        if (!PAISES_ADMITIDOS.contains(codigo)) {
            throw new IllegalArgumentException("El país seleccionado no es válido");
        }
        return codigo;
    }

    private String normalizarNombre(String nombreUsuario) {
        if (nombreUsuario == null) {
            throw new IllegalArgumentException("Escribe un nombre de usuario");
        }
        String normalizado = nombreUsuario.strip().toLowerCase(Locale.ROOT);
        if (!NOMBRE_VALIDO.matcher(normalizado).matches()) {
            throw new IllegalArgumentException(
                    "El usuario debe tener de 3 a 30 caracteres: letras, números, punto, guion o guion bajo");
        }
        return normalizado;
    }

}
