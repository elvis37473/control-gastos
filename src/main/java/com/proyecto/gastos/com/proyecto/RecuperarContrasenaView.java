package com.proyecto.gastos.com.proyecto;

import com.proyecto.gastos.com.proyecto.servicio.CorreoCuentaService;
import com.proyecto.gastos.com.proyecto.vistas.Utilidades;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route("recuperar-contrasena")
@PageTitle("Recuperar contraseña | Control de Gastos")
@AnonymousAllowed
public class RecuperarContrasenaView extends VerticalLayout {

    private final CorreoCuentaService correoCuentaService;
    private final EmailField correo = new EmailField();
    private final Paragraph resultado = new Paragraph();

    public RecuperarContrasenaView(CorreoCuentaService correoCuentaService) {
        this.correoCuentaService = correoCuentaService;
        boolean ingles = Utilidades.estaEnIngles();
        setSizeFull();
        setPadding(true);
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

        H2 titulo = new H2(ingles ? "Recover your password" : "Recupera tu contraseña");
        correo.setLabel(ingles ? "Verified email address" : "Correo verificado");
        correo.setWidthFull();
        correo.setMaxLength(254);
        Button solicitar = new Button(ingles ? "Send recovery link" : "Enviar enlace");
        Utilidades.estiloPrincipal(solicitar);
        solicitar.addClickListener(evento -> solicitarRecuperacion(ingles));
        Anchor volver = new Anchor("login",
                ingles ? "Back to sign in" : "Volver al inicio de sesión");

        VerticalLayout tarjeta = new VerticalLayout(titulo, correo, solicitar, resultado, volver);
        tarjeta.setWidthFull();
        tarjeta.setMaxWidth("440px");
        tarjeta.setAlignItems(Alignment.STRETCH);
        tarjeta.getStyle()
                .set("padding", "28px")
                .set("box-sizing", "border-box")
                .set("background-color", Utilidades.SUPERFICIE)
                .set("border", "1px solid " + Utilidades.BORDE)
                .set("border-radius", "16px");
        add(tarjeta);
        Utilidades.aplicarEstilosInteractivos(this);
    }

    private void solicitarRecuperacion(boolean ingles) {
        if (correo.isInvalid() || correo.getValue() == null || correo.getValue().isBlank()) {
            correo.setInvalid(true);
            correo.setErrorMessage(ingles
                    ? "Enter a valid email address." : "Escribe un correo válido.");
            return;
        }
        correoCuentaService.solicitarRecuperacion(correo.getValue());
        resultado.setText(ingles
                ? "If a verified account matches that email, recovery instructions will arrive shortly."
                : "Si existe una cuenta verificada con ese correo, recibirás instrucciones en breve.");
    }
}
