package com.proyecto.gastos.com.proyecto;

import com.proyecto.gastos.com.proyecto.servicio.PreferenciasRegionalesService;
import com.proyecto.gastos.com.proyecto.vistas.SelectorRegional;
import com.proyecto.gastos.com.proyecto.vistas.Utilidades;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.login.LoginForm;
import com.vaadin.flow.component.login.LoginI18n;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import java.util.Locale;

@Route("login")
@PageTitle("Iniciar sesión | Control de Gastos")
@AnonymousAllowed
public class LoginView extends VerticalLayout implements BeforeEnterObserver {

    private final PreferenciasRegionalesService preferenciasRegionalesService;
    private final LoginForm formulario = new LoginForm();
    private final Anchor crearCuenta = new Anchor("registro");
    private final Span textoRegistro = new Span();
    private final SelectorRegional selectorRegional;
    private final VerticalLayout tarjeta;
    private HorizontalLayout marcaAutenticacion;

    public LoginView(PreferenciasRegionalesService preferenciasRegionalesService) {
        this.preferenciasRegionalesService = preferenciasRegionalesService;
        Locale localeNavegador = UI.getCurrent() == null ? null : UI.getCurrent().getLocale();
        selectorRegional = new SelectorRegional(
                preferenciasRegionalesService,
                preferenciasRegionalesService.idiomaSugerido(localeNavegador),
                preferenciasRegionalesService.paisSugerido(localeNavegador),
                this::cambiarIdioma);
        setSizeFull();
        setPadding(true);
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        getStyle().set("background",
                "radial-gradient(circle at 12% 18%, rgba(37, 99, 235, 0.10), transparent 28%), "
                        + "radial-gradient(circle at 88% 82%, rgba(124, 58, 237, 0.08), transparent 30%), "
                        + "linear-gradient(135deg, #f8fafc, #eef4ff)");

        formulario.setAction("login");
        formulario.setForgotPasswordButtonVisible(true);
        formulario.addForgotPasswordListener(evento ->
                UI.getCurrent().navigate("recuperar-contrasena"));
        formulario.getStyle().set("width", "100%").set("max-width", "360px");

        crearCuenta.setText("Crear una cuenta");
        crearCuenta.addClassName("enlace-autenticacion");
        HorizontalLayout enlaceRegistro = new HorizontalLayout(textoRegistro, crearCuenta);
        enlaceRegistro.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        enlaceRegistro.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        enlaceRegistro.getStyle().set("flex-wrap", "wrap").set("gap", "6px");
        Anchor privacidad = new Anchor("privacidad",
                preferenciasRegionalesService.crearLocale(
                        selectorRegional.getLanguageCode(),
                        selectorRegional.getCountryCode()).getLanguage().equals("en")
                        ? "Privacy"
                        : "Privacidad");
        privacidad.addClassName("enlace-autenticacion");
        HorizontalLayout pie = new HorizontalLayout(privacidad);
        pie.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        marcaAutenticacion = Utilidades.crearMarcaAutenticacion(
                selectorRegional.getLanguageCode());
        tarjeta = new VerticalLayout(
                marcaAutenticacion, selectorRegional, formulario, enlaceRegistro, pie);
        tarjeta.addClassName("panel-autenticacion");
        tarjeta.setWidthFull();
        tarjeta.setMaxWidth("460px");
        tarjeta.setAlignItems(FlexComponent.Alignment.CENTER);
        tarjeta.setPadding(true);
        tarjeta.setSpacing(true);
        tarjeta.getStyle()
                .set("box-sizing", "border-box")
                .set("background-color", Utilidades.SUPERFICIE)
                .set("border", "1px solid " + Utilidades.BORDE)
                .set("border-radius", "20px")
                .set("padding", "32px")
                .set("box-shadow", "0 20px 55px rgba(15, 23, 42, 0.12)");
        add(tarjeta);
        Utilidades.aplicarEstilosInteractivos(this);
        cambiarIdioma(preferenciasRegionalesService.crearLocale(
                selectorRegional.getLanguageCode(), selectorRegional.getCountryCode()));
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        formulario.setError(event.getLocation().getQueryParameters()
                .getParameters().containsKey("error"));
        if (event.getLocation().getQueryParameters()
                .getParameters().containsKey("cuentaEliminada")) {
            Notification.show("en".equals(selectorRegional.getLanguageCode())
                    ? "Your account and its data were deleted."
                    : "Tu cuenta y sus datos fueron eliminados.");
        }
        if (event.getLocation().getQueryParameters()
                .getParameters().containsKey("registrado")) {
            formulario.setError(false);
            boolean ingles = "en".equals(selectorRegional.getLanguageCode());
            if (event.getLocation().getQueryParameters()
                    .getParameters().containsKey("verificacion")) {
                Notification.show(ingles
                        ? "Account created. Check your email to verify it."
                        : "Cuenta creada. Revisa tu correo para verificarlo.");
            } else if (event.getLocation().getQueryParameters()
                    .getParameters().containsKey("correoPendiente")) {
                Notification.show(ingles
                        ? "Account created, but the verification email could not be sent. Sign in and retry from account settings."
                        : "Cuenta creada, pero no se pudo enviar el correo. Inicia sesión y vuelve a intentarlo en tu cuenta.");
            } else {
                Notification.show(ingles
                        ? "Account created. Sign in." : "Cuenta creada. Inicia sesión.");
            }
        }
    }

    private void cambiarIdioma(Locale locale) {
        preferenciasRegionalesService.aplicar(locale);
        boolean ingles = "en".equals(locale.getLanguage());
        LoginI18n i18n = new LoginI18n();
        LoginI18n.Header encabezado = new LoginI18n.Header();
        encabezado.setTitle(ingles ? "Welcome back" : "Qué bueno verte de nuevo");
        encabezado.setDescription(ingles
                ? "Access your personal finances." : "Accede a tus finanzas personales.");
        i18n.setHeader(encabezado);

        LoginI18n.Form campos = new LoginI18n.Form();
        campos.setTitle(ingles ? "Sign in" : "Iniciar sesión");
        campos.setUsername(ingles ? "Username" : "Usuario");
        campos.setPassword(ingles ? "Password" : "Contraseña");
        campos.setSubmit(ingles ? "Sign in" : "Entrar");
        campos.setForgotPassword(ingles ? "Recover password" : "Recuperar contraseña");
        i18n.setForm(campos);

        LoginI18n.ErrorMessage error = new LoginI18n.ErrorMessage();
        error.setTitle(ingles ? "Sign in failed" : "No se pudo iniciar sesión");
        error.setMessage(ingles
                ? "Check your username and password. If there were too many attempts, wait 15 minutes."
                : "Comprueba tu usuario y contraseña. Si hubo demasiados intentos, espera 15 minutos.");
        error.setUsername(ingles ? "Enter your username." : "Escribe tu usuario.");
        error.setPassword(ingles ? "Enter your password." : "Escribe tu contraseña.");
        i18n.setErrorMessage(error);
        i18n.setAdditionalInformation("");
        formulario.setI18n(i18n);

        textoRegistro.setText(ingles ? "New here?" : "¿Aún no tienes cuenta?");
        crearCuenta.setText(ingles ? "Create an account" : "Crear una cuenta");
        HorizontalLayout nuevaMarca = Utilidades.crearMarcaAutenticacion(
                selectorRegional.getLanguageCode());
        tarjeta.replace(marcaAutenticacion, nuevaMarca);
        marcaAutenticacion = nuevaMarca;
    }
}
