package com.proyecto.gastos.com.proyecto;

import com.proyecto.gastos.com.proyecto.servicio.RegistroService;
import com.proyecto.gastos.com.proyecto.servicio.CorreoCuentaService;
import com.proyecto.gastos.com.proyecto.servicio.PreferenciasRegionalesService;
import com.proyecto.gastos.com.proyecto.vistas.Utilidades;
import com.proyecto.gastos.com.proyecto.vistas.SelectorRegional;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import java.util.Locale;
import org.springframework.dao.DataAccessException;
import org.springframework.mail.MailException;

@Route("registro")
@PageTitle("Crear cuenta | Control de Gastos")
@AnonymousAllowed
public class RegistroView extends VerticalLayout {

    private final RegistroService registroService;
    private final CorreoCuentaService correoCuentaService;
    private final PreferenciasRegionalesService preferenciasRegionalesService;
    private final TextField nombreUsuario = new TextField("Nombre de usuario");
    private final PasswordField contrasena = new PasswordField("Contraseña");
    private final PasswordField confirmarContrasena = new PasswordField("Confirmar contraseña");
    private final EmailField correo = new EmailField();
    private final TextField codigoInvitacion = new TextField();
    private final H2 titulo = new H2();
    private final Paragraph avisoDatos = new Paragraph();
    private final Button botonRegistrar = new Button();
    private final Anchor iniciarSesion = new Anchor();
    private final SelectorRegional selectorRegional;
    private final VerticalLayout tarjeta;
    private HorizontalLayout marcaAutenticacion;

    public RegistroView(RegistroService registroService,
            CorreoCuentaService correoCuentaService,
            PreferenciasRegionalesService preferenciasRegionalesService) {
        this.registroService = registroService;
        this.correoCuentaService = correoCuentaService;
        this.preferenciasRegionalesService = preferenciasRegionalesService;
        Locale localeNavegador = UI.getCurrent() == null ? null : UI.getCurrent().getLocale();
        selectorRegional = new SelectorRegional(
                preferenciasRegionalesService,
                preferenciasRegionalesService.idiomaSugerido(localeNavegador),
                preferenciasRegionalesService.paisSugerido(localeNavegador),
                this::cambiarIdioma);
        selectorRegional.setWidthFull();
        selectorRegional.setMaxWidth("360px");
        selectorRegional.getStyle().set("box-sizing", "border-box");
        addClassName("registro-layout");
        setSizeFull();
        setPadding(false);
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        getStyle()
                .set("min-height", "100dvh")
                .set("height", "auto")
                .set("box-sizing", "border-box")
                .set("overflow-y", "auto")
                .set("padding", "24px");
        getStyle().set("background",
                "radial-gradient(circle at 12% 18%, rgba(37, 99, 235, 0.10), transparent 28%), "
                        + "radial-gradient(circle at 88% 82%, rgba(124, 58, 237, 0.08), transparent 30%), "
                        + "linear-gradient(135deg, #f8fafc, #eef4ff)");

        nombreUsuario.setMinLength(3);
        nombreUsuario.setMaxLength(30);
        nombreUsuario.setWidthFull();
        contrasena.setMinLength(8);
        contrasena.setMaxLength(72);
        contrasena.setWidthFull();
        confirmarContrasena.setMaxLength(72);
        confirmarContrasena.setWidthFull();
        correo.setMaxLength(254);
        correo.setWidthFull();
        codigoInvitacion.setMaxLength(100);
        codigoInvitacion.setWidthFull();
        contrasena.addValueChangeListener(evento -> validarConfirmacionEnTiempoReal());
        confirmarContrasena.addValueChangeListener(evento -> validarConfirmacionEnTiempoReal());

        botonRegistrar.setText("Crear cuenta");
        botonRegistrar.addClickListener(evento -> registrar());
        botonRegistrar.setWidthFull();
        FormLayout formulario = new FormLayout(
                nombreUsuario, correo, codigoInvitacion,
                contrasena, confirmarContrasena);
        formulario.addClassName("registro-formulario");
        formulario.setWidthFull();
        formulario.setMaxWidth("360px");
        formulario.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));
        formulario.getStyle()
                .set("width", "360px")
                .set("max-width", "360px")
                .set("gap", "14px")
                .set("margin", "0")
                .set("padding", "0")
                .set("align-self", "center")
                .set("box-sizing", "border-box");

        botonRegistrar.getStyle()
                .set("margin", "0")
                .set("width", "100%")
                .set("height", "44px")
                .set("min-height", "44px")
                .set("box-sizing", "border-box");
        iniciarSesion.setHref("login");
        iniciarSesion.setText("Volver a iniciar sesión");
        iniciarSesion.addClassName("enlace-autenticacion");
        iniciarSesion.getStyle()
                .set("display", "block")
                .set("width", "auto")
                .set("min-height", "24px")
                .set("line-height", "24px")
                .set("padding", "0")
                .set("margin", "0")
                .set("text-align", "center")
                .set("align-self", "center")
                .set("box-sizing", "border-box");
        VerticalLayout acciones = new VerticalLayout(botonRegistrar);
        acciones.setWidthFull();
        acciones.setMaxWidth("360px");
        acciones.setPadding(false);
        acciones.setSpacing(false);
        acciones.getStyle().set("margin-top", "2px");
        HorizontalLayout enlacePrincipal = new HorizontalLayout(iniciarSesion);
        enlacePrincipal.setWidthFull();
        enlacePrincipal.setMaxWidth("360px");
        enlacePrincipal.setPadding(false);
        enlacePrincipal.setSpacing(false);
        enlacePrincipal.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        enlacePrincipal.setAlignItems(FlexComponent.Alignment.CENTER);
        enlacePrincipal.addClassName("enlace-iniciar-sesion");
        enlacePrincipal.getStyle()
                .set("margin-top", "6px")
                .set("box-sizing", "border-box");

        avisoDatos.setWidthFull();
        avisoDatos.addClassName("registro-descripcion");
        avisoDatos.getStyle()
                .set("max-width", "360px")
                .set("margin", "0")
                .set("text-align", "left");
        titulo.addClassName("registro-titulo");
        titulo.getStyle()
                .set("width", "100%")
                .set("max-width", "360px")
                .set("margin", "0")
                .set("text-align", "center");
        titulo.getStyle().set("align-self", "center");
        VerticalLayout bloqueSuperior = new VerticalLayout(
                selectorRegional, titulo, avisoDatos, formulario);
        bloqueSuperior.addClassName("registro-bloque-superior");
        bloqueSuperior.setWidthFull();
        bloqueSuperior.setMaxWidth("360px");
        bloqueSuperior.setPadding(false);
        bloqueSuperior.setSpacing(false);
        bloqueSuperior.setAlignItems(FlexComponent.Alignment.CENTER);
        bloqueSuperior.getStyle()
                .set("gap", "14px")
                .set("box-sizing", "border-box");
        marcaAutenticacion = Utilidades.crearMarcaAutenticacion(
                selectorRegional.getLanguageCode());
        tarjeta = new VerticalLayout(
                marcaAutenticacion, bloqueSuperior, acciones, enlacePrincipal);
        tarjeta.addClassName("panel-autenticacion");
        tarjeta.setWidthFull();
        tarjeta.setMaxWidth("460px");
        tarjeta.setAlignItems(FlexComponent.Alignment.CENTER);
        tarjeta.setPadding(false);
        tarjeta.setSpacing(false);
        tarjeta.getStyle()
                .set("box-sizing", "border-box")
                .set("background-color", Utilidades.SUPERFICIE)
                .set("border", "1px solid " + Utilidades.BORDE)
                .set("border-radius", "20px")
                .set("padding", "28px")
                .set("gap", "14px")
                .set("margin", "0")
                .set("overflow", "visible")
                .set("box-shadow", "0 20px 55px rgba(15, 23, 42, 0.12)");
        add(tarjeta);
        Utilidades.aplicarEstilosInteractivos(this);
        cambiarIdioma(preferenciasRegionalesService.crearLocale(
                selectorRegional.getLanguageCode(), selectorRegional.getCountryCode()));
    }

    private void registrar() {
        String nombre = nombreUsuario.getValue();
        String clave = contrasena.getValue();
        if (clave == null || !clave.equals(confirmarContrasena.getValue())) {
            validarConfirmacionEnTiempoReal();
            confirmarContrasena.setInvalid(true);
            confirmarContrasena.setErrorMessage("en".equals(selectorRegional.getLanguageCode())
                    ? "Passwords do not match" : "Las contraseñas no coinciden");
            return;
        }
        if (correo.isInvalid()) {
            correo.setErrorMessage(ingles()
                    ? "Enter a valid email address." : "Escribe un correo válido.");
            correo.setInvalid(true);
            return;
        }

        try {
            var usuario = registroService.registrar(nombre, clave,
                    selectorRegional.getLanguageCode(), selectorRegional.getCountryCode(),
                    correo.getValue(), codigoInvitacion.getValue());
            if (usuario.getEmail() == null) {
                UI.getCurrent().getPage().setLocation("/login?registrado");
                return;
            }
            try {
                correoCuentaService.enviarVerificacionPendiente(usuario.getId());
                UI.getCurrent().getPage().setLocation("/login?registrado&verificacion");
            } catch (MailException e) {
                UI.getCurrent().getPage().setLocation("/login?registrado&correoPendiente");
            }
        } catch (IllegalArgumentException e) {
            Utilidades.mostrarError(e.getMessage());
        } catch (DataAccessException e) {
            Utilidades.mostrarError("No se pudo guardar la cuenta por un problema con la base "
                    + "de datos. Inténtalo de nuevo más tarde.");
        }
    }

    private void validarConfirmacionEnTiempoReal() {
        String confirmacion = confirmarContrasena.getValue();
        if (confirmacion == null || confirmacion.isEmpty()) {
            confirmarContrasena.setInvalid(false);
            return;
        }
        boolean coincide = confirmacion.equals(contrasena.getValue());
        confirmarContrasena.setInvalid(!coincide);
        if (!coincide) {
            confirmarContrasena.setErrorMessage("en".equals(selectorRegional.getLanguageCode())
                    ? "Passwords do not match" : "Las contraseñas no coinciden");
        }
    }

    private void cambiarIdioma(Locale locale) {
        preferenciasRegionalesService.aplicar(locale);
        boolean ingles = "en".equals(locale.getLanguage());
        HorizontalLayout nuevaMarca = Utilidades.crearMarcaAutenticacion(
                selectorRegional.getLanguageCode());
        if (marcaAutenticacion != null && tarjeta != null) {
            tarjeta.replace(marcaAutenticacion, nuevaMarca);
            marcaAutenticacion = nuevaMarca;
        }
        nombreUsuario.setLabel(ingles ? "Username" : "Nombre de usuario");
        nombreUsuario.setHelperText(ingles
                ? "3–30 characters: letters, numbers, period, hyphen or underscore."
                : "3–30 caracteres: letras, números, punto, guion o guion bajo.");
        correo.setLabel(ingles ? "Recovery email (optional)" : "Correo de recuperación (opcional)");
        correo.setHelperText(ingles
                ? "Verify it to use password recovery."
                : "Verifícalo para poder recuperar tu contraseña.");
        codigoInvitacion.setLabel(ingles
                ? "Invitation code"
                : "Código de invitación");
        codigoInvitacion.setHelperText(ingles
                ? "Required when public registration is invitation-only."
                : "Obligatorio cuando el registro público es solo por invitación.");
        contrasena.setLabel(ingles ? "Password" : "Contraseña");
        contrasena.setHelperText(ingles
                ? "Use at least 8 characters." : "Usa al menos 8 caracteres.");
        confirmarContrasena.setLabel(ingles ? "Confirm password" : "Confirmar contraseña");
        titulo.setText(ingles ? "Create your account" : "Crear cuenta");
        avisoDatos.setText(ingles
                ? "The first account keeps existing transactions and budgets. "
                        + "New accounts receive their own sample data."
                : "La primera cuenta conservará los movimientos y presupuestos existentes. "
                        + "Las cuentas nuevas tendrán sus propios datos de ejemplo.");
        botonRegistrar.setText(ingles ? "Create account" : "Crear cuenta");
        iniciarSesion.setText(ingles ? "Back to sign in" : "Volver a iniciar sesión");
        validarConfirmacionEnTiempoReal();
    }

    private boolean ingles() {
        return "en".equals(selectorRegional.getLanguageCode());
    }
}
