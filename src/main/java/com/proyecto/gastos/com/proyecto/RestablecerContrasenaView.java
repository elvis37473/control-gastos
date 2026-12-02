package com.proyecto.gastos.com.proyecto;

import com.proyecto.gastos.com.proyecto.servicio.CorreoCuentaService;
import com.proyecto.gastos.com.proyecto.vistas.Utilidades;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import java.util.List;
import java.util.Objects;

@Route("restablecer-contrasena")
@PageTitle("Cambiar contraseña | Control de Gastos")
@AnonymousAllowed
public class RestablecerContrasenaView extends VerticalLayout implements BeforeEnterObserver {

    private final CorreoCuentaService correoCuentaService;
    private final PasswordField contrasena = new PasswordField();
    private final PasswordField confirmar = new PasswordField();
    private final Paragraph resultado = new Paragraph();
    private String token;
    private final boolean ingles = Utilidades.estaEnIngles();

    public RestablecerContrasenaView(CorreoCuentaService correoCuentaService) {
        this.correoCuentaService = correoCuentaService;
        setSizeFull();
        setPadding(true);
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        H2 titulo = new H2(ingles ? "Choose a new password" : "Elige una contraseña nueva");
        contrasena.setLabel(ingles ? "New password" : "Nueva contraseña");
        contrasena.setMinLength(8);
        contrasena.setMaxLength(72);
        contrasena.setHelperText(ingles
                ? "At least 8 characters; no more than 72 UTF-8 bytes."
                : "Mínimo 8 caracteres; máximo 72 bytes UTF-8.");
        confirmar.setLabel(ingles ? "Confirm password" : "Confirmar contraseña");
        confirmar.setMaxLength(72);
        Button guardar = new Button(ingles ? "Save password" : "Guardar contraseña",
                evento -> restablecer());
        Utilidades.estiloPrincipal(guardar);
        Button volver = new Button(ingles ? "Back to sign in" : "Volver al inicio de sesión",
                evento -> UI.getCurrent().navigate("login"));
        VerticalLayout tarjeta = new VerticalLayout(
                titulo, contrasena, confirmar, guardar, resultado, volver);
        tarjeta.setWidthFull();
        tarjeta.setMaxWidth("440px");
        tarjeta.setAlignItems(Alignment.STRETCH);
        tarjeta.getStyle().set("padding", "28px")
                .set("box-sizing", "border-box")
                .set("background-color", Utilidades.SUPERFICIE)
                .set("border", "1px solid " + Utilidades.BORDE)
                .set("border-radius", "16px");
        add(tarjeta);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        token = event.getLocation().getQueryParameters().getParameters()
                .getOrDefault("token", List.of()).stream().findFirst().orElse(null);
        if (token == null || token.isBlank()) {
            resultado.setText(ingles
                    ? "This link is invalid or expired. Request a new one."
                    : "Este enlace no es válido o venció. Solicita uno nuevo.");
        }
    }

    private void restablecer() {
        if (token == null || token.isBlank()) {
            return;
        }
        if (!Objects.equals(contrasena.getValue(), confirmar.getValue())) {
            confirmar.setInvalid(true);
            confirmar.setErrorMessage(ingles
                    ? "Passwords do not match." : "Las contraseñas no coinciden.");
            return;
        }
        try {
            correoCuentaService.restablecerContrasena(token, contrasena.getValue());
            resultado.setText(ingles
                    ? "Password changed. You can now sign in."
                    : "Contraseña cambiada. Ya puedes iniciar sesión.");
            contrasena.setEnabled(false);
            confirmar.setEnabled(false);
        } catch (IllegalArgumentException e) {
            resultado.setText(ingles
                    ? "The link is invalid or expired, or the password does not meet the requirements."
                    : e.getMessage());
        }
    }
}
