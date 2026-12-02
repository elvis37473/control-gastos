package com.proyecto.gastos.com.proyecto;

import com.proyecto.gastos.com.proyecto.servicio.CorreoCuentaService;
import com.proyecto.gastos.com.proyecto.vistas.Utilidades;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import java.util.List;

@Route("verificar-correo")
@PageTitle("Verificar correo | Control de Gastos")
@AnonymousAllowed
public class VerificarCorreoView extends VerticalLayout implements BeforeEnterObserver {

    private final CorreoCuentaService correoCuentaService;
    private final Paragraph resultado = new Paragraph();
    private final boolean ingles = Utilidades.estaEnIngles();

    public VerificarCorreoView(CorreoCuentaService correoCuentaService) {
        this.correoCuentaService = correoCuentaService;
        setSizeFull();
        setPadding(true);
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        H2 titulo = new H2(ingles ? "Email verification" : "Verificación del correo");
        Button volver = new Button(ingles ? "Go to sign in" : "Ir al inicio de sesión",
                evento -> getUI().ifPresent(ui -> ui.navigate("login")));
        VerticalLayout tarjeta = new VerticalLayout(titulo, resultado, volver);
        tarjeta.setWidthFull();
        tarjeta.setMaxWidth("440px");
        tarjeta.setAlignItems(Alignment.CENTER);
        tarjeta.getStyle().set("padding", "28px")
                .set("background-color", Utilidades.SUPERFICIE)
                .set("border", "1px solid " + Utilidades.BORDE)
                .set("border-radius", "16px");
        add(tarjeta);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        String token = event.getLocation().getQueryParameters().getParameters()
                .getOrDefault("token", List.of()).stream().findFirst().orElse(null);
        boolean verificado = correoCuentaService.verificarCorreo(token);
        resultado.setText(verificado
                ? (ingles ? "Your recovery email is verified." : "Tu correo de recuperación quedó verificado.")
                : (ingles ? "This link is invalid or has expired." : "Este enlace no es válido o venció."));
    }
}
