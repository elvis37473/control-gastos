package com.proyecto.gastos.com.proyecto.vistas;

import com.proyecto.gastos.com.proyecto.servicio.PreferenciasRegionalesService;
import com.proyecto.gastos.com.proyecto.servicio.PreferenciasRegionalesService.RegionOption;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import java.util.Locale;
import java.util.function.Consumer;

public class SelectorRegional extends VerticalLayout {

    private final PreferenciasRegionalesService preferenciasService;
    private final Consumer<Locale> alCambiar;
    private final Select<String> idioma = new Select<>();
    private final ComboBox<RegionOption> pais = new ComboBox<>();
    private final Span avisoMoneda = new Span();

    public SelectorRegional(PreferenciasRegionalesService preferenciasService,
            String idiomaInicial, String paisInicial, Consumer<Locale> alCambiar) {
        this.preferenciasService = preferenciasService;
        this.alCambiar = alCambiar;

        idioma.setItems("es", "en");
        idioma.setItemLabelGenerator(codigo -> "en".equals(codigo) ? "English" : "Español");
        idioma.setValue(idiomaInicial);
        idioma.setWidthFull();

        pais.setItems(preferenciasService.obtenerPaises(idiomaInicial));
        pais.setItemLabelGenerator(region ->
                region.displayName() + " (" + region.currencyCode() + ")");
        pais.setValue(preferenciasService.obtenerPais(paisInicial, idiomaInicial));
        pais.setClearButtonVisible(false);
        pais.setWidthFull();

        actualizarEtiquetas(idiomaInicial);
        actualizarAviso(idiomaInicial);

        FormLayout campos = new FormLayout(idioma, pais);
        campos.setWidthFull();
        campos.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("440px", 2));
        add(campos, avisoMoneda);
        setWidthFull();
        setPadding(false);
        setSpacing(false);
        getStyle().set("gap", "8px");
        avisoMoneda.getStyle()
                .set("margin", "0")
                .set("color", Utilidades.TEXTO_SUAVE)
                .set("font-size", "0.78rem");

        idioma.addValueChangeListener(evento -> {
            if (evento.getValue() == null) {
                return;
            }
            String country = getCountryCode();
            pais.setItems(preferenciasService.obtenerPaises(evento.getValue()));
            pais.setValue(preferenciasService.obtenerPais(country, evento.getValue()));
            actualizarEtiquetas(evento.getValue());
            actualizarAviso(evento.getValue());
            notificarCambio();
        });
        pais.addValueChangeListener(evento -> notificarCambio());
    }

    public String getLanguageCode() {
        return idioma.getValue();
    }

    public String getCountryCode() {
        return pais.getValue() == null ? null : pais.getValue().countryCode();
    }

    private void actualizarAviso(String languageCode) {
        avisoMoneda.setText("en".equals(languageCode)
                ? "Changing country changes currency formatting only; existing amounts are not converted."
                : "Cambiar el país solo cambia el formato de moneda; los importes existentes no se convierten.");
    }

    private void actualizarEtiquetas(String languageCode) {
        boolean ingles = "en".equals(languageCode);
        idioma.setLabel(ingles ? "Language" : "Idioma");
        pais.setLabel(ingles ? "Country / region" : "País / región");
    }

    private void notificarCambio() {
        String languageCode = getLanguageCode();
        String countryCode = getCountryCode();
        if (languageCode != null && countryCode != null) {
            alCambiar.accept(preferenciasService.crearLocale(languageCode, countryCode));
        }
    }
}
