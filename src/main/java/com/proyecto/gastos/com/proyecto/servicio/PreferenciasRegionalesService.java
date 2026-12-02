package com.proyecto.gastos.com.proyecto.servicio;

import com.proyecto.gastos.com.proyecto.modelo.Usuario;
import com.proyecto.gastos.com.proyecto.repositorio.UsuarioRepository;
import com.vaadin.flow.component.UI;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PreferenciasRegionalesService {

    private static final Set<String> IDIOMAS_ADMITIDOS = Set.of("es", "en");

    private final UsuarioRepository usuarioRepository;
    private final UsuarioActualService usuarioActualService;

    public PreferenciasRegionalesService(UsuarioRepository usuarioRepository,
            UsuarioActualService usuarioActualService) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioActualService = usuarioActualService;
    }

    public String idiomaSugerido(Locale locale) {
        return locale != null && "en".equals(locale.getLanguage()) ? "en" : "es";
    }

    public String paisSugerido(Locale locale) {
        if (locale != null && Set.of(Locale.getISOCountries()).contains(locale.getCountry())
                && paisTieneMoneda(locale.getCountry())) {
            return locale.getCountry();
        }
        return "CO";
    }

    public Locale crearLocale(String idioma, String pais) {
        String idiomaValidado = validarIdioma(idioma);
        String paisValidado = validarPais(pais);
        return Locale.of(idiomaValidado, paisValidado);
    }

    public List<RegionOption> obtenerPaises(String idioma) {
        String language = validarIdioma(idioma);
        Locale localeNombre = Locale.forLanguageTag(language);
        List<RegionOption> regiones = new ArrayList<>();
        for (String countryCode : Locale.getISOCountries()) {
            Locale region = Locale.of("", countryCode);
            try {
                Currency currency = Currency.getInstance(region);
                if (currency == null || "XXX".equals(currency.getCurrencyCode())) {
                    continue;
                }
                regiones.add(new RegionOption(
                        countryCode, region.getDisplayCountry(localeNombre),
                        currency.getCurrencyCode()));
            } catch (IllegalArgumentException ignored) {
                // Countries without an assigned currency cannot provide a useful currency format.
            }
        }
        regiones.sort((left, right) -> left.displayName().compareToIgnoreCase(right.displayName()));
        return List.copyOf(regiones);
    }

    public RegionOption obtenerPais(String countryCode, String idioma) {
        String paisValidado = validarPais(countryCode);
        return obtenerPaises(idioma).stream()
                .filter(region -> region.countryCode().equals(paisValidado))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "El país no tiene una moneda regional disponible"));
    }

    public void aplicar(Locale locale) {
        UI ui = UI.getCurrent();
        if (ui == null) {
            throw new IllegalStateException("No hay una interfaz activa para aplicar el idioma");
        }
        ui.setLocale(locale);
    }

    public void aplicarPreferencias(Usuario usuario) {
        aplicar(crearLocale(usuario.getLanguageCode(), usuario.getCountryCode()));
    }

    @Transactional
    public void guardar(String idioma, String pais) {
        String idiomaValidado = validarIdioma(idioma);
        String paisValidado = validarPais(pais);
        Usuario usuario = usuarioActualService.obtener();
        usuario.setLanguageCode(idiomaValidado);
        usuario.setCountryCode(paisValidado);
        usuarioRepository.save(usuario);
    }

    private String validarIdioma(String idioma) {
        if (idioma == null || !IDIOMAS_ADMITIDOS.contains(idioma.toLowerCase(Locale.ROOT))) {
            throw new IllegalArgumentException("El idioma seleccionado no está disponible");
        }
        return idioma.toLowerCase(Locale.ROOT);
    }

    private String validarPais(String pais) {
        if (pais == null) {
            throw new IllegalArgumentException("Selecciona un país");
        }
        String code = pais.strip().toUpperCase(Locale.ROOT);
        if (!Set.of(Locale.getISOCountries()).contains(code) || !paisTieneMoneda(code)) {
            throw new IllegalArgumentException("El país seleccionado no es válido");
        }
        return code;
    }

    private boolean paisTieneMoneda(String countryCode) {
        try {
            Currency currency = Currency.getInstance(Locale.of("", countryCode));
            return currency != null && !"XXX".equals(currency.getCurrencyCode());
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public record RegionOption(String countryCode, String displayName, String currencyCode) {
        @Override
        public String toString() {
            return displayName + " (" + currencyCode + ")";
        }
    }
}
