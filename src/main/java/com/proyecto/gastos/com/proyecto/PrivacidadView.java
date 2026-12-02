package com.proyecto.gastos.com.proyecto;

import com.proyecto.gastos.com.proyecto.vistas.Utilidades;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route("privacidad")
@PageTitle("Privacidad | Control de Gastos")
@AnonymousAllowed
public class PrivacidadView extends VerticalLayout {

    public PrivacidadView() {
        setSizeFull();
        setPadding(true);
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

        H2 titulo = new H2("Privacidad y datos");
        Paragraph datos = new Paragraph(
                "Esta aplicación guarda tu cuenta, preferencias, movimientos y presupuestos "
                        + "en PostgreSQL. Los registros financieros se separan por usuario y no "
                        + "se muestran a otras cuentas.");
        Paragraph acceso = new Paragraph(
                "Las contraseñas se almacenan con BCrypt. Un correo opcional solo se utiliza "
                        + "para verificar la cuenta y recuperar la contraseña.");
        Paragraph responsable = new Paragraph(
                "Control de Gastos es una herramienta de organización financiera y no constituye "
                        + "asesoría financiera profesional.");
        Paragraph derechos = new Paragraph(
                "Desde el menú de tu cuenta puedes exportar una copia de tus datos o solicitar "
                        + "la eliminación de la cuenta. La eliminación requiere tu contraseña.");
        Anchor volver = new Anchor("/login", "Volver");

        VerticalLayout tarjeta = new VerticalLayout(
                titulo, datos, acceso, responsable, derechos, volver);
        tarjeta.setWidthFull();
        tarjeta.setMaxWidth("620px");
        tarjeta.setPadding(true);
        tarjeta.getStyle()
                .set("background", Utilidades.SUPERFICIE)
                .set("border", "1px solid " + Utilidades.BORDE)
                .set("border-radius", "20px")
                .set("box-shadow", "0 20px 55px rgba(15, 23, 42, 0.12)");
        add(tarjeta);
    }
}
