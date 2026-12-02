package com.proyecto.gastos.com.proyecto.vistas;

import com.proyecto.gastos.com.proyecto.modelo.Movimiento;
import com.proyecto.gastos.com.proyecto.modelo.Presupuesto;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.shared.Tooltip;
import com.vaadin.flow.dom.Element;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.time.format.TextStyle;
import java.util.Currency;
import java.util.Locale;

public final class Utilidades {

    private static final String ESTILOS_INTERACTIVOS = """
            vaadin-button,
            vaadin-menu-bar-button {
                transition: transform 160ms ease, box-shadow 160ms ease;
            }
            vaadin-button:hover:not([disabled]),
            vaadin-menu-bar-button:hover:not([disabled]) {
                transform: translateY(-1px);
            }
            vaadin-button:active:not([disabled]),
            vaadin-menu-bar-button:active:not([disabled]) {
                transform: scale(0.98);
            }
            vaadin-button:focus-visible,
            vaadin-menu-bar-button:focus-visible {
                outline: 2px solid var(--color-acento, #2563eb);
                outline-offset: 2px;
            }
            vaadin-text-field::part(input-field),
            vaadin-password-field::part(input-field),
            vaadin-number-field::part(input-field),
            vaadin-date-picker::part(input-field),
            vaadin-combo-box::part(input-field),
            vaadin-select::part(input-field) {
                transition: box-shadow 160ms ease, background-color 160ms ease;
            }
            vaadin-text-field:focus-within::part(input-field),
            vaadin-password-field:focus-within::part(input-field),
            vaadin-number-field:focus-within::part(input-field),
            vaadin-date-picker:focus-within::part(input-field),
            vaadin-combo-box:focus-within::part(input-field),
            vaadin-select:focus-within::part(input-field) {
                box-shadow: 0 0 0 3px color-mix(in srgb, var(--color-acento, #2563eb) 20%, transparent);
            }
            .tarjeta-estadistica,
            .panel-autenticacion {
                transition: transform 180ms ease, box-shadow 180ms ease;
            }
            .tarjeta-estadistica:hover,
            .panel-autenticacion:hover {
                transform: translateY(-2px);
                box-shadow: 0 10px 24px rgba(15, 23, 42, 0.1);
            }
            .panel-autenticacion {
                animation: aparecer 220ms ease-out both;
            }
            .registro-layout {
                min-height: 100dvh;
                height: auto;
                overflow-y: auto;
            }
            .registro-layout .panel-autenticacion {
                max-width: min(460px, calc(100vw - 32px));
                margin: 0 auto;
                overflow: visible;
            }
            .registro-layout vaadin-form-layout,
            .registro-layout vaadin-form-item,
            .registro-layout vaadin-text-field,
            .registro-layout vaadin-password-field,
            .registro-layout vaadin-email-field,
            .registro-layout vaadin-button,
            .registro-layout a {
                box-sizing: border-box;
            }
            .registro-layout .registro-titulo {
                width: 100%;
                max-width: 360px;
                margin: 0;
                text-align: center;
            }
            .registro-layout .registro-descripcion,
            .registro-layout .registro-formulario {
                width: 100%;
                max-width: 360px;
                margin: 0;
                text-align: left;
            }
            .registro-layout .registro-formulario {
                width: 360px !important;
                max-width: 360px !important;
                margin: 0 auto !important;
                padding: 0 !important;
                align-self: center;
            }
            .registro-layout .registro-formulario > vaadin-form-item {
                width: 360px !important;
                max-width: 360px !important;
                margin: 0 !important;
                padding: 0 !important;
                box-sizing: border-box;
            }
            .registro-layout .registro-formulario vaadin-text-field,
            .registro-layout .registro-formulario vaadin-password-field,
            .registro-layout .registro-formulario vaadin-email-field,
            .registro-layout .registro-formulario vaadin-form-item > vaadin-text-field,
            .registro-layout .registro-formulario vaadin-form-item > vaadin-password-field,
            .registro-layout .registro-formulario vaadin-form-item > vaadin-email-field {
                width: 360px !important;
                max-width: 360px !important;
                margin: 0 !important;
                box-sizing: border-box;
            }
            .registro-layout .registro-bloque-superior,
            .registro-layout .registro-bloque-superior > vaadin-form-layout,
            .registro-layout .registro-bloque-superior vaadin-vertical-layout {
                width: 100%;
                max-width: 360px;
                box-sizing: border-box;
            }
            .registro-layout .registro-bloque-superior {
                width: 100%;
                max-width: 360px;
                margin: 0 auto;
                align-self: center;
            }
            .registro-layout .registro-bloque-superior vaadin-form-layout,
            .registro-layout .registro-bloque-superior vaadin-select,
            .registro-layout .registro-bloque-superior vaadin-combo-box {
                width: 100%;
                max-width: 360px;
                margin-left: 0;
                margin-right: 0;
                box-sizing: border-box;
            }
            .registro-layout .registro-formulario vaadin-form-item,
            .registro-layout .registro-formulario vaadin-form-item::part(label),
            .registro-layout .registro-formulario vaadin-text-field,
            .registro-layout .registro-formulario vaadin-password-field,
            .registro-layout .registro-formulario vaadin-email-field {
                width: 100%;
                text-align: left;
            }
            .registro-layout .registro-formulario vaadin-form-item::part(helper),
            .registro-layout .registro-formulario vaadin-text-field::part(helper),
            .registro-layout .registro-formulario vaadin-password-field::part(helper),
            .registro-layout .registro-formulario vaadin-email-field::part(helper) {
                text-align: left;
            }
            .registro-layout vaadin-button {
                height: 44px;
                min-height: 44px;
            }
            .registro-layout .enlace-autenticacion {
                display: block;
                width: auto;
                min-height: 24px;
                line-height: 24px;
                margin: 0 auto;
                padding: 0;
                text-align: center;
                align-self: center;
                justify-self: center;
            }
            .registro-layout .enlace-iniciar-sesion {
                display: flex;
                width: 100%;
                max-width: 360px;
                justify-content: center;
                align-items: center;
                margin: 6px 0 0;
                padding: 0;
                transform: none;
                position: static;
            }
            @media (max-width: 520px) {
                .registro-layout {
                    justify-content: flex-start;
                    padding: 12px 12px 20px;
                }
                .registro-layout .panel-autenticacion {
                    width: 100%;
                    max-width: none;
                    border-radius: 16px;
                    padding: 20px 16px;
                    gap: 12px;
                }
            }
            .enlace-autenticacion {
                border-radius: 4px;
                transition: color 160ms ease;
            }
            .enlace-autenticacion:hover {
                color: var(--color-acento, #2563eb);
            }
            .enlace-autenticacion:focus-visible {
                outline: 2px solid var(--color-acento, #2563eb);
                outline-offset: 3px;
            }
            .logo-autenticacion {
                display: flex;
                align-items: center;
                justify-content: center;
                width: 48px;
                height: 48px;
                flex: 0 0 48px;
                border-radius: 15px;
                color: #ffffff;
                background: linear-gradient(135deg, #2563eb, #7c3aed);
                box-shadow: 0 8px 18px rgba(37, 99, 235, 0.24);
            }
            .marca-autenticacion-nombre {
                color: #0f172a;
                font-size: 1.08rem;
                font-weight: 750;
                letter-spacing: -0.02em;
            }
            .marca-autenticacion-lema {
                color: #64748b;
                font-size: 0.85rem;
            }
            @keyframes aparecer {
                from { opacity: 0; transform: translateY(8px); }
                to { opacity: 1; transform: translateY(0); }
            }
            @media (prefers-reduced-motion: reduce) {
                *,
                *::before,
                *::after {
                    animation-duration: 0.01ms !important;
                    animation-iteration-count: 1 !important;
                    scroll-behavior: auto !important;
                    transition-duration: 0.01ms !important;
                }
            }
            """;

    public static final String FONDO = "var(--fondo, #f8fafc)";
    public static final String SUPERFICIE = "var(--superficie, #ffffff)";
    public static final String TEXTO = "var(--texto, #0f172a)";
    public static final String TEXTO_SUAVE = "var(--texto-suave, #64748b)";
    public static final String BORDE = "var(--borde, #e2e8f0)";

    private Utilidades() {
    }

    public static void mostrarExito(String mensaje) {
        Notification notificacion =
                Notification.show(mensaje, 3000, Notification.Position.TOP_CENTER);
        notificacion.addThemeName("success");
    }

    public static void mostrarAdvertencia(String mensaje) {
        Notification notificacion =
                Notification.show(mensaje, 6000, Notification.Position.TOP_CENTER);
        notificacion.addThemeName("warning");
    }

    public static void mostrarError(String mensaje) {
        Notification notificacion =
                Notification.show(mensaje, 5000, Notification.Position.TOP_CENTER);
        notificacion.addThemeName("error");
    }

    public static String formatoDinero(double valor) {
        Locale locale = localeActual();
        Currency moneda = monedaActual(locale);
        NumberFormat formato = NumberFormat.getNumberInstance(locale);
        formato.setMaximumFractionDigits(Math.max(0, moneda.getDefaultFractionDigits()));
        formato.setMinimumFractionDigits(0);
        return moneda.getSymbol(locale) + " " + formato.format(valor);
    }

    public static String formatoPorcentaje(double porcentaje) {
        return String.format(localeActual(), "%.1f %%", porcentaje);
    }

    public static String formatoFecha(LocalDate fecha) {
        return fecha.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT)
                .withLocale(localeActual()));
    }

    public static Locale localeActual() {
        UI ui = UI.getCurrent();
        Locale locale = ui == null ? Locale.forLanguageTag("es-CO") : ui.getLocale();
        String language = "en".equals(locale.getLanguage()) ? "en" : "es";
        String country = locale.getCountry();
        if (country.isBlank()) {
            country = "CO";
        }
        Locale regional = Locale.of(language, country);
        try {
            monedaActual(regional);
            return regional;
        } catch (IllegalArgumentException e) {
            return Locale.of(language, "CO");
        }
    }

    public static String simboloMoneda() {
        Locale locale = localeActual();
        return monedaActual(locale).getSymbol(locale);
    }

    public static boolean estaEnIngles() {
        return "en".equals(localeActual().getLanguage());
    }

    public static String texto(String espanol, String ingles) {
        return estaEnIngles() ? ingles : espanol;
    }

    public static String nombreMes(YearMonth mes) {
        Locale locale = localeActual();
        String texto = mes.getMonth().getDisplayName(TextStyle.FULL, locale) + " " + mes.getYear();
        return texto.substring(0, 1).toUpperCase(locale) + texto.substring(1);
    }

    private static Currency monedaActual(Locale locale) {
        Currency moneda = Currency.getInstance(Locale.of("", locale.getCountry()));
        if (moneda == null) {
            throw new IllegalArgumentException(
                    "El país no tiene una moneda regional disponible");
        }
        return moneda;
    }

    public static String nombreTipo(String tipo) {
        if (tipo == null) {
            return texto("Todos", "All");
        }
        if (Movimiento.INGRESO.equals(tipo)) {
            return texto("Ingreso", "Income");
        }
        if (Movimiento.GASTO.equals(tipo)) {
            return texto("Gasto", "Expense");
        }
        throw new IllegalArgumentException("Tipo de movimiento desconocido: " + tipo);
    }

    public static String nombreCategoria(String categoria) {
        return switch (categoria) {
            case "Alimentación" -> texto("Alimentación", "Food");
            case "Transporte" -> texto("Transporte", "Transportation");
            case "Vivienda" -> texto("Vivienda", "Housing");
            case "Servicios" -> texto("Servicios", "Utilities");
            case "Entretenimiento" -> texto("Entretenimiento", "Entertainment");
            case "Salud" -> texto("Salud", "Health");
            case "Educación" -> texto("Educación", "Education");
            case "Salario" -> texto("Salario", "Salary");
            case "Ingreso extra" -> texto("Ingreso extra", "Extra income");
            default -> categoria;
        };
    }

    public static void estiloPrincipal(Button boton) {
        boton.getStyle()
                .set("background-color", "var(--color-acento, #2563eb)")
                .set("color", "#ffffff")
                .set("font-weight", "600")
                .set("border-radius", "8px")
                .set("box-shadow", "0 1px 2px rgba(15, 23, 42, 0.2)")
                .set("cursor", "pointer");
    }

    public static Button crearBotonIcono(Icon icono, String etiqueta) {
        Button boton = new Button(icono);
        boton.setAriaLabel(etiqueta);
        boton.getStyle()
                .set("background-color", "transparent")
                .set("border-radius", "8px");
        Tooltip.forComponent(boton).withText(etiqueta);
        return boton;
    }

    public static void aplicarTooltip(Component componente, String texto) {
        Tooltip.forComponent(componente).withText(texto);
    }

    public static void aplicarEstilosInteractivos(Component componente) {
        Element estilos = new Element("style");
        estilos.setText(ESTILOS_INTERACTIVOS);
        componente.getElement().appendChild(estilos);
    }

    public static HorizontalLayout crearMarcaAutenticacion(String idioma) {
        Div logo = new Div(VaadinIcon.WALLET.create());
        logo.addClassName("logo-autenticacion");
        logo.getElement().setAttribute("aria-hidden", "true");

        Span nombre = new Span("Control de Gastos");
        nombre.addClassName("marca-autenticacion-nombre");
        Span lema = new Span("en".equals(idioma)
                ? "Clearer view of your finances" : "Tus finanzas, más claras");
        lema.addClassName("marca-autenticacion-lema");
        VerticalLayout textos = new VerticalLayout(nombre, lema);
        textos.setPadding(false);
        textos.setSpacing(false);
        textos.setDefaultHorizontalComponentAlignment(FlexComponent.Alignment.START);

        HorizontalLayout marca = new HorizontalLayout(logo, textos);
        marca.setWidthFull();
        marca.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        marca.getStyle().set("gap", "14px");
        return marca;
    }

    public static VerticalLayout crearPagina(Component... contenido) {
        VerticalLayout pagina = new VerticalLayout(contenido);
        pagina.setWidthFull();
        pagina.setMaxWidth("1240px");
        pagina.setPadding(false);
        pagina.setSpacing(false);
        pagina.getStyle()
                .set("margin", "0 auto")
                .set("gap", "20px");
        return pagina;
    }

    public static Div crearTarjetaEstadistica(
            VaadinIcon tipoIcono, String titulo, Span valor, String color, String ayuda) {
        Icon icono = tipoIcono.create();
        icono.setSize("20px");
        icono.getStyle().set("color", color);

        Div insignia = new Div(icono);
        insignia.getStyle()
                .set("display", "flex")
                .set("align-items", "center")
                .set("justify-content", "center")
                .set("width", "44px")
                .set("height", "44px")
                .set("flex-shrink", "0")
                .set("border-radius", "12px")
                .set("background-color", "color-mix(in srgb, " + color + " 14%, transparent)");

        Span etiqueta = new Span(titulo);
        etiqueta.getStyle()
                .set("display", "block")
                .set("color", TEXTO_SUAVE)
                .set("font-size", "0.85rem")
                .set("font-weight", "500");
        valor.getStyle()
                .set("display", "block")
                .set("color", TEXTO)
                .set("font-size", "1.5rem")
                .set("font-weight", "700")
                .set("line-height", "1.2");

        Div tarjeta = new Div(insignia, new Div(etiqueta, valor));
        tarjeta.addClassName("tarjeta-estadistica");
        tarjeta.getStyle()
                .set("display", "flex")
                .set("align-items", "center")
                .set("gap", "14px")
                .set("padding", "18px")
                .set("min-width", "0")
                .set("background-color", SUPERFICIE)
                .set("border", "1px solid " + BORDE)
                .set("border-radius", "14px")
                .set("box-sizing", "border-box");
        Tooltip.forComponent(tarjeta).withText(ayuda);
        return tarjeta;
    }

    public static Span crearEtiquetaTipo(String tipo) {
        Span etiqueta = new Span(nombreTipo(tipo));
        etiqueta.getStyle()
                .set("padding", "2px 10px")
                .set("border-radius", "999px")
                .set("font-size", "0.8rem")
                .set("font-weight", "600");
        if (Movimiento.INGRESO.equals(tipo)) {
            etiqueta.getStyle()
                    .set("background-color", "#dcfce7")
                    .set("color", "#166534");
        } else {
            etiqueta.getStyle()
                    .set("background-color", "#fee2e2")
                    .set("color", "#991b1b");
        }
        return etiqueta;
    }

    public static Div crearIndicador(String titulo, Span valor, String color, String ayuda) {
        Span etiqueta = new Span(titulo);
        etiqueta.getStyle()
                .set("display", "block")
                .set("color", TEXTO_SUAVE)
                .set("font-size", "0.9rem");
        valor.getStyle()
                .set("display", "block")
                .set("font-size", "1.6rem")
                .set("font-weight", "700");

        Div tarjeta = new Div(etiqueta, valor);
        tarjeta.getStyle()
                .set("flex", "1 1 200px")
                .set("padding", "16px")
                .set("border", "1px solid " + BORDE)
                .set("border-left", "5px solid " + color)
                .set("border-radius", "10px")
                .set("box-sizing", "border-box");
        Tooltip.forComponent(tarjeta).withText(ayuda);
        return tarjeta;
    }

    public static Div crearAviso(
            VaadinIcon tipoIcono, String texto, String colorFondo, String colorTexto) {
        Div aviso = new Div(tipoIcono.create(), new Span(texto));
        aviso.getStyle()
                .set("display", "flex")
                .set("align-items", "center")
                .set("gap", "10px")
                .set("padding", "10px 16px")
                .set("border-radius", "8px")
                .set("background-color", colorFondo)
                .set("color", colorTexto)
                .set("font-weight", "600");
        return aviso;
    }

    public static String colorDelEstado(String estado) {
        if (Presupuesto.SUPERADO.equals(estado)) {
            return "#dc2626";
        }
        if (Presupuesto.ALERTA.equals(estado)) {
            return "#f59e0b";
        }
        return "#16a34a";
    }
}
