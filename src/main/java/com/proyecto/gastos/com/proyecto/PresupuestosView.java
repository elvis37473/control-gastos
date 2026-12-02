package com.proyecto.gastos.com.proyecto;

import com.proyecto.gastos.com.proyecto.modelo.Movimiento;
import com.proyecto.gastos.com.proyecto.modelo.Presupuesto;
import com.proyecto.gastos.com.proyecto.modelo.Usuario;
import com.proyecto.gastos.com.proyecto.repositorio.MovimientoRepository;
import com.proyecto.gastos.com.proyecto.repositorio.PresupuestoRepository;
import com.proyecto.gastos.com.proyecto.servicio.UsuarioActualService;
import com.proyecto.gastos.com.proyecto.servicio.CategoriaService;
import com.proyecto.gastos.com.proyecto.vistas.Tarjeta;
import com.proyecto.gastos.com.proyecto.vistas.Utilidades;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.ColumnTextAlign;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.dom.Element;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.dao.DataAccessException;

@Route(value = "presupuestos", layout = MainLayout.class)
@PageTitle("Presupuestos | Control de Gastos")
@PermitAll
public class PresupuestosView extends VerticalLayout {

    private static final String ORDEN_CATEGORIA = "Por categoría";
    private static final String ORDEN_MAS_USADO = "Más usado primero";
    private static final String ORDEN_MENOS_USADO = "Menos usado primero";

    private final MovimientoRepository movimientoRepository;
    private final PresupuestoRepository presupuestoRepository;
    private final CategoriaService categoriaService;
    private final Usuario usuarioActual;
    private final Div listaTarjetas = new Div();
    private final Span resumen = new Span();
    private final Div avisos = new Div();
    private final HorizontalLayout filtrosEstado = new HorizontalLayout();
    private final Div mensajeVacio = new Div();
    private final ComboBox<YearMonth> selectorMes =
            new ComboBox<>(Utilidades.texto("Mes", "Month"));
    private final Select<String> selectorOrden = new Select<>();
    private final Dialog formulario = new Dialog();
    private final ComboBox<YearMonth> campoMes =
            new ComboBox<>(Utilidades.texto("Mes", "Month"));
    private final ComboBox<String> campoCategoria =
            new ComboBox<>(Utilidades.texto("Categoría", "Category"));
    private final NumberField campoValor =
            new NumberField(Utilidades.texto("Valor asignado", "Budget amount"));
    private List<Movimiento> movimientos = new ArrayList<>();
    private List<Presupuesto> presupuestos = new ArrayList<>();
    private Presupuesto presupuestoEnEdicion;
    private String estadoFiltrado;

    public PresupuestosView(MovimientoRepository movimientoRepository,
            PresupuestoRepository presupuestoRepository,
            CategoriaService categoriaService,
            UsuarioActualService usuarioActualService) {
        this.movimientoRepository = movimientoRepository;
        this.presupuestoRepository = presupuestoRepository;
        this.categoriaService = categoriaService;
        this.usuarioActual = usuarioActualService.obtener();
        setSizeFull();
        setPadding(true);
        setSpacing(false);
        setAlignItems(Alignment.CENTER);
        getStyle().set("background-color", "#f4f5f7");

        movimientos = movimientoRepository.findAllByUsuario_Id(usuarioActual.getId());
        presupuestos = presupuestoRepository.findAllByUsuario_Id(usuarioActual.getId());

        listaTarjetas.addClassName("budget-grid");
        prepararContenedores();
        configurarFormulario();
        configurarSelectorMes();
        configurarOrden();
        agregarEstilos();

        H2 heading = new H2(Utilidades.texto("Presupuestos", "Budgets"));
        heading.getStyle().set("font-size", "1.75rem").set("margin", "0");

        Paragraph description = new Paragraph(Utilidades.texto(
                "Define cuánto quieres gastar al mes en cada categoría.",
                "Set how much you want to spend each month in each category."));
        description.getStyle().set("color", "#6b7280").set("margin", "4px 0 0");

        Button botonNuevo = new Button(
                Utilidades.texto("Nuevo presupuesto", "New budget"), VaadinIcon.PLUS.create());
        Utilidades.estiloPrincipal(botonNuevo);
        botonNuevo.addClickListener(evento -> abrirFormulario(null));

        HorizontalLayout encabezado = new HorizontalLayout(heading, botonNuevo);
        encabezado.setWidthFull();
        encabezado.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        encabezado.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        encabezado.getStyle().set("flex-wrap", "wrap");

        HorizontalLayout controles = new HorizontalLayout(selectorMes, selectorOrden);
        controles.getStyle().set("flex-wrap", "wrap");

        VerticalLayout content = new VerticalLayout(encabezado, description, controles, resumen,
                avisos, filtrosEstado, new Tarjeta(listaTarjetas, mensajeVacio));
        content.setWidthFull();
        content.setMaxWidth("1400px");
        content.setPadding(false);
        content.setSpacing(true);
        content.getStyle().set("padding", "24px 0").set("margin", "0 auto");
        add(content);

        renderizarPresupuestos();
    }

    private void prepararContenedores() {
        avisos.getStyle()
                .set("display", "flex")
                .set("flex-direction", "column")
                .set("align-items", "flex-start")
                .set("gap", "8px");
        filtrosEstado.getStyle().set("flex-wrap", "wrap");

        mensajeVacio.add(new Span(Utilidades.texto(
                "No hay presupuestos para este mes. Crea uno o copia los del mes anterior.",
                "There are no budgets for this month. Create one or copy last month's budgets.")));
        Button copiar = new Button(
                Utilidades.texto("Copiar los del mes anterior", "Copy last month's budgets"),
                VaadinIcon.COPY.create());
        copiar.setTooltipText(Utilidades.texto(
                "Copia los presupuestos del mes anterior a este mes",
                "Copy last month's budgets to this month"));
        copiar.addClickListener(evento -> copiarMesAnterior());
        mensajeVacio.add(copiar);
        mensajeVacio.getStyle()
                .set("display", "flex")
                .set("flex-direction", "column")
                .set("align-items", "flex-start")
                .set("gap", "12px");
    }

    private void configurarOrden() {
        selectorOrden.setLabel(Utilidades.texto("Ordenar por", "Sort by"));
        selectorOrden.setItems(ORDEN_CATEGORIA, ORDEN_MAS_USADO, ORDEN_MENOS_USADO);
        selectorOrden.setItemLabelGenerator(orden -> switch (orden) {
            case ORDEN_CATEGORIA -> Utilidades.texto("Por categoría", "By category");
            case ORDEN_MAS_USADO -> Utilidades.texto("Más usado primero", "Highest used first");
            case ORDEN_MENOS_USADO -> Utilidades.texto("Menos usado primero", "Lowest used first");
            default -> orden;
        });
        selectorOrden.setValue(ORDEN_CATEGORIA);
        selectorOrden.addValueChangeListener(evento -> renderizarPresupuestos());
    }

    private void agregarEstilos() {
        Element estilos = new Element("style");
        estilos.setText("""
                .budget-category-card {
                    transition: transform 0.2s ease, box-shadow 0.2s ease;
                }
                .budget-category-card:hover {
                    transform: translateY(-4px);
                    box-shadow: 0 8px 20px rgba(0, 0, 0, 0.12) !important;
                }
                @keyframes budget-fill {
                    from { transform: scaleX(0); }
                }
                .budget-category-card vaadin-progress-bar::part(value) {
                    transform-origin: left center;
                    animation: budget-fill 0.9s ease-out;
                }
                .budget-progress-bar { cursor: pointer; }
                """);
        getElement().appendChild(estilos);
    }

    private void configurarSelectorMes() {
        selectorMes.setItemLabelGenerator(Utilidades::nombreMes);
        actualizarMeses(elegirMesInicial());
        selectorMes.setPlaceholder(Utilidades.texto("Selecciona el mes", "Select a month"));
        selectorMes.addValueChangeListener(evento -> {
            estadoFiltrado = null;
            renderizarPresupuestos();
        });
    }

    private YearMonth elegirMesInicial() {
        YearMonth mesActual = YearMonth.now();
        return presupuestos.stream()
                .map(Presupuesto::getMes)
                .filter(mes -> mes.equals(mesActual))
                .findFirst()
                .orElseGet(() -> presupuestos.stream()
                        .map(Presupuesto::getMes)
                        .max(Comparator.naturalOrder())
                        .orElse(mesActual));
    }

    private void actualizarMeses(YearMonth mesSeleccionado) {
        List<YearMonth> meses = presupuestos.stream()
                .map(Presupuesto::getMes)
                .distinct()
                .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
        YearMonth actual = YearMonth.now();
        if (!meses.contains(actual)) {
            meses.add(actual);
        }
        if (mesSeleccionado != null && !meses.contains(mesSeleccionado)) {
            meses.add(mesSeleccionado);
        }
        meses.sort(Comparator.reverseOrder());
        selectorMes.setItems(meses);
        if (mesSeleccionado != null) {
            selectorMes.setValue(mesSeleccionado);
        }
    }

    private void configurarFormulario() {
        List<YearMonth> meses = new ArrayList<>();
        YearMonth actual = YearMonth.now();
        for (int i = 3; i >= -12; i--) {
            meses.add(actual.plusMonths(i));
        }
        for (Presupuesto presupuesto : presupuestos) {
            if (!meses.contains(presupuesto.getMes())) {
                meses.add(presupuesto.getMes());
            }
        }
        campoMes.setItems(meses);
        campoMes.setItemLabelGenerator(Utilidades::nombreMes);
        campoMes.setRequiredIndicatorVisible(true);

        campoCategoria.setItems(categoriaService.obtenerCategorias(
                usuarioActual.getId(), Movimiento.GASTO));
        campoCategoria.setItemLabelGenerator(Utilidades::nombreCategoria);
        campoCategoria.setRequiredIndicatorVisible(true);
        campoMes.addValueChangeListener(evento -> campoMes.setInvalid(false));
        campoCategoria.addValueChangeListener(evento -> campoCategoria.setInvalid(false));
        campoValor.setPrefixComponent(new Span(Utilidades.simboloMoneda()));
        campoValor.setMin(0);
        campoValor.setRequiredIndicatorVisible(true);
        campoValor.addValueChangeListener(evento -> campoValor.setInvalid(false));

        FormLayout formularioLayout = new FormLayout(campoMes, campoCategoria, campoValor);
        formularioLayout.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        formulario.add(formularioLayout);
        formulario.setWidth("420px");
        formulario.setMaxWidth("95vw");

        Button cancelar = new Button(
                Utilidades.texto("Cancelar", "Cancel"), evento -> formulario.close());
        Button guardar = new Button(Utilidades.texto("Guardar", "Save"), evento -> guardarPresupuesto());
        Utilidades.estiloPrincipal(guardar);
        formulario.getFooter().add(cancelar, guardar);
    }

    private void renderizarResumen() {
        YearMonth mesSeleccionado = selectorMes.getValue();
        if (mesSeleccionado == null) {
            resumen.setText(Utilidades.texto(
                    "Selecciona un mes para ver el resumen",
                    "Select a month to view the summary"));
            return;
        }

        double totalAsignado = presupuestos.stream()
                .filter(p -> p.getMes().equals(mesSeleccionado))
                .mapToDouble(Presupuesto::getValorAsignado)
                .sum();
        double totalGastado = movimientos.stream()
                .filter(m -> Movimiento.GASTO.equals(m.getTipo()))
                .filter(m -> YearMonth.from(m.getFecha()).equals(mesSeleccionado))
                .mapToDouble(Movimiento::getValor)
                .sum();
        double disponible = totalAsignado - totalGastado;
        resumen.setText(Utilidades.texto("Presupuestado: ", "Budgeted: ")
                + Utilidades.formatoDinero(totalAsignado)
                + Utilidades.texto(" | Gastado: ", " | Spent: ")
                + Utilidades.formatoDinero(totalGastado)
                + Utilidades.texto(" | Disponible: ", " | Available: ")
                + Utilidades.formatoDinero(disponible));
    }

    private void renderizarPresupuestos() {
        renderizarResumen();
        listaTarjetas.removeAll();
        avisos.removeAll();
        filtrosEstado.removeAll();

        YearMonth mesSeleccionado = selectorMes.getValue();
        if (mesSeleccionado == null) {
            listaTarjetas.add(new Span(Utilidades.texto(
                    "Selecciona un mes para ver tus presupuestos.",
                    "Select a month to view your budgets.")));
            return;
        }

        List<Presupuesto> delMes = new ArrayList<>(presupuestos.stream()
                .filter(p -> p.getMes().equals(mesSeleccionado))
                .toList());
        ordenarPresupuestos(delMes);

        if (delMes.isEmpty()) {
            mensajeVacio.setVisible(true);
            listaTarjetas.setVisible(false);
            resumen.setVisible(false);
            avisos.setVisible(false);
            filtrosEstado.setVisible(false);
            selectorOrden.setVisible(false);
            return;
        }

        mensajeVacio.setVisible(false);
        listaTarjetas.setVisible(true);
        resumen.setVisible(true);
        avisos.setVisible(true);
        filtrosEstado.setVisible(true);
        selectorOrden.setVisible(true);

        List<String> categoriasSuperadas = new ArrayList<>();
        List<String> categoriasEnAlerta = new ArrayList<>();
        int cantidadEnOrden = 0;
        int cantidadMostrada = 0;
        for (Presupuesto presupuesto : delMes) {
            double gastado = presupuesto.calcularGastado(movimientos);
            double porcentaje = presupuesto.calcularPorcentaje(gastado);
            String estado = Presupuesto.obtenerEstado(porcentaje);
            if (Presupuesto.SUPERADO.equals(estado)) {
                categoriasSuperadas.add(presupuesto.getCategoria());
            } else if (Presupuesto.ALERTA.equals(estado)) {
                categoriasEnAlerta.add(presupuesto.getCategoria());
            } else {
                cantidadEnOrden++;
            }

            if (estadoFiltrado == null || estadoFiltrado.equals(estado)) {
                listaTarjetas.add(crearTarjetaPresupuesto(presupuesto, gastado, porcentaje, estado));
                cantidadMostrada++;
            }
        }

        if (cantidadMostrada == 0) {
            Span sinResultados = new Span(Utilidades.texto(
                    "No hay presupuestos con ese estado en este mes.",
                    "No budgets have this status for the selected month."));
            sinResultados.getStyle().set("grid-column", "1 / -1").set("color", "#6b7280");
            listaTarjetas.add(sinResultados);
        }

        mostrarAvisos(categoriasSuperadas, categoriasEnAlerta, delMes.size());
        crearFiltrosEstado(delMes.size(), categoriasSuperadas.size(), categoriasEnAlerta.size(), cantidadEnOrden);
    }

    private void ordenarPresupuestos(List<Presupuesto> lista) {
        String orden = selectorOrden.getValue();
        Comparator<Presupuesto> porCategoria = Comparator.comparingInt(p -> {
            int indice = Movimiento.CATEGORIAS_GASTO.indexOf(p.getCategoria());
            return indice < 0 ? Integer.MAX_VALUE : indice;
        });
        if (ORDEN_MAS_USADO.equals(orden)) {
            lista.sort(Comparator.comparingDouble(this::porcentajeDe).reversed().thenComparing(porCategoria));
        } else if (ORDEN_MENOS_USADO.equals(orden)) {
            lista.sort(Comparator.comparingDouble(this::porcentajeDe).thenComparing(porCategoria));
        } else {
            lista.sort(porCategoria);
        }
    }

    private double porcentajeDe(Presupuesto presupuesto) {
        return presupuesto.calcularPorcentaje(presupuesto.calcularGastado(movimientos));
    }

    private void crearFiltrosEstado(int total, int superados, int enAlerta, int enOrden) {
        filtrosEstado.add(
                crearBotonFiltro(Utilidades.texto("Todos", "All") + " (" + total + ")", null,
                        Utilidades.texto("Mostrar todos los presupuestos", "Show all budgets")),
                crearBotonFiltro(Utilidades.texto("Superados", "Exceeded")
                        + " (" + superados + ")", Presupuesto.SUPERADO,
                        Utilidades.texto("Mostrar los presupuestos por encima del 100 %",
                                "Show budgets over 100%")),
                crearBotonFiltro(Utilidades.texto("En alerta", "At risk")
                        + " (" + enAlerta + ")", Presupuesto.ALERTA,
                        Utilidades.texto("Mostrar los presupuestos entre 80 % y 100 %",
                                "Show budgets between 80% and 100%")),
                crearBotonFiltro(Utilidades.texto("En orden", "On track")
                        + " (" + enOrden + ")", Presupuesto.NORMAL,
                        Utilidades.texto("Mostrar los presupuestos hasta el 80 %",
                                "Show budgets up to 80%")));
    }

    private Button crearBotonFiltro(String texto, String estado, String ayuda) {
        Button boton = new Button(texto);
        boton.setTooltipText(ayuda);
        boolean activo = estado == null ? estadoFiltrado == null : estado.equals(estadoFiltrado);
        if (activo) {
            Utilidades.estiloPrincipal(boton);
        } else {
            boton.getStyle().set("--vaadin-button-background", "#e5e7eb");
        }
        boton.addClickListener(evento -> {
            estadoFiltrado = estado;
            renderizarPresupuestos();
        });
        return boton;
    }

    private void mostrarAvisos(List<String> superados, List<String> enAlerta, int total) {
        if (!superados.isEmpty()) {
            avisos.add(crearAviso(VaadinIcon.EXCLAMATION_CIRCLE,
                    Utilidades.texto("Superadas: ", "Exceeded: ")
                            + String.join(", ", superados.stream()
                                    .map(Utilidades::nombreCategoria).toList()),
                    "#fee2e2", "#991b1b",
                    Presupuesto.SUPERADO));
        }
        if (!enAlerta.isEmpty()) {
            avisos.add(crearAviso(VaadinIcon.WARNING,
                    Utilidades.texto("Sobre el 80 %: ", "Over 80%: ")
                            + String.join(", ", enAlerta.stream()
                                    .map(Utilidades::nombreCategoria).toList()),
                    "#fef3c7", "#92400e",
                    Presupuesto.ALERTA));
        }
        if (superados.isEmpty() && enAlerta.isEmpty() && total > 0) {
            avisos.add(crearAviso(VaadinIcon.CHECK_CIRCLE,
                    Utilidades.texto("Todo en orden: ninguna categoría pasa del 80 %",
                            "All good: no category is over 80%"),
                    "#dcfce7", "#166534", null));
        }
    }

    private Div crearAviso(VaadinIcon icono, String texto, String fondo, String color, String estado) {
        Div aviso = Utilidades.crearAviso(icono, texto, fondo, color);
        if (estado != null) {
            aviso.getStyle().set("cursor", "pointer");
            aviso.getElement().setAttribute("title", Utilidades.texto(
                    "Haz clic para filtrar estas categorías",
                    "Click to filter these categories"));
            aviso.addClickListener(evento -> {
                estadoFiltrado = estado;
                renderizarPresupuestos();
            });
        }
        return aviso;
    }

    private Div crearTarjetaPresupuesto(Presupuesto presupuesto, double gastado, double porcentaje,
            String estado) {
        String colorEstado = Utilidades.colorDelEstado(estado);
        Div tarjeta = new Div();
        tarjeta.addClassName("budget-category-card");
        tarjeta.getStyle()
                .set("background-color", "#ffffff")
                .set("border-radius", "12px")
                .set("border", "1px solid #e5e7eb")
                .set("border-left", "6px solid " + colorEstado)
                .set("padding", "16px")
                .set("box-sizing", "border-box")
                .set("box-shadow", "0 1px 3px rgba(0, 0, 0, 0.08)")
                .set("height", "100%");

        Span titulo = new Span(Utilidades.nombreCategoria(presupuesto.getCategoria()));
        titulo.getStyle().set("font-weight", "700").set("font-size", "1.05rem");
        HorizontalLayout cabecera = new HorizontalLayout(titulo, crearBotonesAcciones(presupuesto));
        cabecera.setWidthFull();
        cabecera.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        cabecera.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);

        Span detalleGastado = new Span(Utilidades.texto("Gastado: ", "Spent: ")
                + Utilidades.formatoDinero(gastado)
                + Utilidades.texto(" de ", " of ")
                + Utilidades.formatoDinero(presupuesto.getValorAsignado())
                + " · " + Utilidades.formatoPorcentaje(porcentaje));
        detalleGastado.getStyle().set("color", "#6b7280").set("line-height", "1.3");
        double disponible = presupuesto.getValorAsignado() - gastado;
        Span detalleDisponible = new Span(disponible >= 0
                ? Utilidades.texto("Disponible: ", "Available: ") + Utilidades.formatoDinero(disponible)
                : Utilidades.texto("Te pasaste por: ", "Over budget by: ")
                        + Utilidades.formatoDinero(Math.abs(disponible)));
        detalleDisponible.getStyle()
                .set("color", disponible >= 0 ? "#166534" : "#b91c1c")
                .set("font-weight", "600");
        Div detalle = new Div(detalleGastado, detalleDisponible);
        detalle.getStyle().set("display", "grid").set("gap", "4px");

        ProgressBar barra = new ProgressBar(0, 1, Math.min(Math.max(porcentaje / 100, 0), 1));
        barra.setWidthFull();
        barra.addClassName("budget-progress-bar");
        barra.getStyle()
                .set("--vaadin-progress-bar-value-background", colorEstado)
                .set("--vaadin-progress-bar-background", "#e5e7eb")
                .set("margin", "8px 0 10px");
        barra.getElement().setAttribute("title", Utilidades.texto("Usado ", "Used ")
                + Utilidades.formatoPorcentaje(porcentaje)
                + Utilidades.texto("; haz clic para ver los gastos",
                        "; click to view expenses"));
        barra.getElement().addEventListener("click", evento -> abrirDetalleGastos(presupuesto));

        String estadoTexto = Presupuesto.SUPERADO.equals(estado)
                ? Utilidades.texto("Superado", "Exceeded")
                : Presupuesto.ALERTA.equals(estado) ? Utilidades.texto("Alerta", "At risk")
                        : Utilidades.texto("En orden", "On track");
        Span etiqueta = new Span(estadoTexto);
        etiqueta.getStyle()
                .set("display", "inline-flex")
                .set("padding", "4px 10px")
                .set("border-radius", "999px")
                .set("font-size", "0.8rem")
                .set("font-weight", "700")
                .set("background-color", Presupuesto.SUPERADO.equals(estado) ? "#fee2e2"
                        : Presupuesto.ALERTA.equals(estado) ? "#fef3c7" : "#dcfce7")
                .set("color", Presupuesto.SUPERADO.equals(estado) ? "#b91c1c"
                        : Presupuesto.ALERTA.equals(estado) ? "#b45309" : "#166534");
        etiqueta.getElement().setAttribute("title",
                Utilidades.texto("Estado del presupuesto: ", "Budget status: ") + estadoTexto);

        tarjeta.add(cabecera, detalle, barra, etiqueta);
        return tarjeta;
    }

    private HorizontalLayout crearBotonesAcciones(Presupuesto presupuesto) {
        Button ver = Utilidades.crearBotonIcono(VaadinIcon.LIST.create(),
                Utilidades.texto("Ver los gastos de esta categoría", "View this category's expenses"));
        ver.addClickListener(evento -> abrirDetalleGastos(presupuesto));
        ver.setTooltipText(Utilidades.texto(
                "Ver los gastos de esta categoría", "View this category's expenses"));

        Button editar = Utilidades.crearBotonIcono(VaadinIcon.EDIT.create(),
                Utilidades.texto("Editar presupuesto", "Edit budget"));
        editar.addClickListener(evento -> abrirFormulario(presupuesto));
        editar.setTooltipText(Utilidades.texto("Editar presupuesto", "Edit budget"));

        Icon iconoEliminar = VaadinIcon.TRASH.create();
        iconoEliminar.getStyle().set("color", "#dc2626");
        Button eliminar = Utilidades.crearBotonIcono(iconoEliminar,
                Utilidades.texto("Eliminar presupuesto", "Delete budget"));
        eliminar.addClickListener(evento -> confirmarEliminacion(presupuesto));
        eliminar.setTooltipText(Utilidades.texto("Eliminar presupuesto", "Delete budget"));

        HorizontalLayout acciones = new HorizontalLayout(ver, editar, eliminar);
        acciones.setSpacing(false);
        acciones.setPadding(false);
        return acciones;
    }

    private void abrirDetalleGastos(Presupuesto presupuesto) {
        List<Movimiento> gastos = movimientos.stream()
                .filter(m -> Movimiento.GASTO.equals(m.getTipo()))
                .filter(m -> m.getCategoria().equals(presupuesto.getCategoria()))
                .filter(m -> YearMonth.from(m.getFecha()).equals(presupuesto.getMes()))
                .sorted(Comparator.comparing(Movimiento::getFecha).reversed())
                .toList();
        double gastado = presupuesto.calcularGastado(movimientos);
        double porcentaje = presupuesto.calcularPorcentaje(gastado);

        Dialog detalle = new Dialog();
        detalle.setHeaderTitle(Utilidades.nombreCategoria(presupuesto.getCategoria())
                + " · " + Utilidades.nombreMes(presupuesto.getMes()));
        VerticalLayout contenido = new VerticalLayout();
        contenido.setPadding(false);
        contenido.add(new Span(Utilidades.texto("Gastado: ", "Spent: ")
                + Utilidades.formatoDinero(gastado)
                + Utilidades.texto(" de ", " of ")
                + Utilidades.formatoDinero(presupuesto.getValorAsignado())
                + " (" + Utilidades.formatoPorcentaje(porcentaje) + ")"));

        if (gastos.isEmpty()) {
            contenido.add(new Span(Utilidades.texto(
                    "Todavía no hay gastos en esta categoría y mes.",
                    "There are no expenses for this category and month yet.")));
        } else {
            Grid<Movimiento> tabla = new Grid<>();
            tabla.addColumn(m -> Utilidades.formatoFecha(m.getFecha()))
                    .setHeader(Utilidades.texto("Fecha", "Date")).setAutoWidth(true);
            tabla.addColumn(Movimiento::getDescripcion)
                    .setHeader(Utilidades.texto("Descripción", "Description"))
                    .setAutoWidth(true).setFlexGrow(1);
            tabla.addColumn(m -> Utilidades.formatoDinero(m.getValor()))
                    .setHeader(Utilidades.texto("Valor", "Amount"))
                    .setAutoWidth(true).setTextAlign(ColumnTextAlign.END);
            tabla.setItems(gastos);
            if (gastos.size() <= 6) {
                tabla.setAllRowsVisible(true);
            } else {
                tabla.setHeight("300px");
            }
            contenido.add(tabla);
        }
        detalle.add(contenido);
        Button cerrar = new Button(Utilidades.texto("Cerrar", "Close"), evento -> detalle.close());
        Button irAMovimientos = new Button(
                Utilidades.texto("Ir a Movimientos", "Go to transactions"),
                VaadinIcon.EXCHANGE.create(), evento -> {
            detalle.close();
            UI.getCurrent().navigate(MovimientosView.class);
        });
        Utilidades.estiloPrincipal(irAMovimientos);
        detalle.getFooter().add(cerrar, irAMovimientos);
        detalle.open();
    }

    private void copiarMesAnterior() {
        YearMonth mes = selectorMes.getValue();
        if (mes == null) {
            Utilidades.mostrarError(Utilidades.texto(
                    "Selecciona un mes antes de copiar presupuestos",
                    "Select a month before copying budgets"));
            return;
        }
        YearMonth anterior = mes.minusMonths(1);
        List<Presupuesto> delMesAnterior = presupuestos.stream()
                .filter(p -> p.getMes().equals(anterior))
                .toList();
        if (delMesAnterior.isEmpty()) {
            Utilidades.mostrarError(Utilidades.texto("No hay presupuestos en ",
                    "There are no budgets in ") + Utilidades.nombreMes(anterior)
                    + Utilidades.texto(" para copiar", " to copy"));
            return;
        }

        boolean yaExisteDestino = delMesAnterior.stream()
                .anyMatch(origen -> presupuestos.stream()
                        .anyMatch(destino -> destino.getMes().equals(mes)
                                && destino.getCategoria().equals(origen.getCategoria())));
        if (yaExisteDestino) {
            Utilidades.mostrarError(Utilidades.texto(
                    "Ya hay presupuestos para una o más categorías en ",
                    "Budgets already exist for one or more categories in ")
                    + Utilidades.nombreMes(mes));
            return;
        }

        List<Presupuesto> copiados = delMesAnterior.stream()
                .map(presupuesto -> new Presupuesto(
                        mes, presupuesto.getCategoria(), presupuesto.getValorAsignado()))
                .toList();
        copiados.forEach(presupuesto -> presupuesto.setUsuario(usuarioActual));
        try {
            presupuestoRepository.saveAll(copiados);
            presupuestos = presupuestoRepository.findAllByUsuario_Id(usuarioActual.getId());
            estadoFiltrado = null;
            renderizarPresupuestos();
            Utilidades.mostrarExito(delMesAnterior.size()
                    + Utilidades.texto(" presupuestos copiados de ", " budgets copied from ")
                    + Utilidades.nombreMes(anterior));
        } catch (DataAccessException | IllegalArgumentException e) {
            Utilidades.mostrarError(Utilidades.texto(
                    "No se pudieron copiar los presupuestos: ",
                    "Could not copy the budgets: ") + e.getMessage());
        }
    }

    private void abrirFormulario(Presupuesto presupuesto) {
        presupuestoEnEdicion = presupuesto;
        campoMes.setReadOnly(presupuesto != null);
        campoCategoria.setReadOnly(presupuesto != null);
        campoMes.setInvalid(false);
        if (presupuesto == null) {
            formulario.setHeaderTitle(Utilidades.texto("Nuevo presupuesto", "New budget"));
            campoMes.setValue(selectorMes.getValue());
            campoCategoria.clear();
            campoValor.clear();
        } else {
            formulario.setHeaderTitle(Utilidades.texto("Editar presupuesto", "Edit budget"));
            campoMes.setValue(presupuesto.getMes());
            campoCategoria.setValue(presupuesto.getCategoria());
            campoValor.setValue(presupuesto.getValorAsignado());
        }
        campoCategoria.setInvalid(false);
        campoValor.setInvalid(false);
        formulario.open();
    }

    private void guardarPresupuesto() {
        boolean mesInvalido = campoMes.getValue() == null;
        boolean categoriaInvalida = campoCategoria.getValue() == null || campoCategoria.getValue().isBlank();
        boolean valorInvalido = campoValor.getValue() == null || !Double.isFinite(campoValor.getValue())
                || campoValor.getValue() <= 0;
        campoMes.setErrorMessage(Utilidades.texto("Debes elegir un mes", "Choose a month"));
        campoMes.setInvalid(mesInvalido);
        campoCategoria.setErrorMessage(Utilidades.texto(
                "Debes elegir una categoría", "Choose a category"));
        campoCategoria.setInvalid(categoriaInvalida);
        campoValor.setErrorMessage(Utilidades.texto(
                "El presupuesto debe ser mayor que cero",
                "Budget amount must be greater than zero"));
        campoValor.setInvalid(valorInvalido);
        if (mesInvalido || categoriaInvalida || valorInvalido) {
            return;
        }

        YearMonth mes = campoMes.getValue();

        boolean categoriaDuplicada = presupuestos.stream()
                .anyMatch(p -> p != presupuestoEnEdicion
                        && p.getMes().equals(mes)
                        && p.getCategoria().equals(campoCategoria.getValue()));
        if (categoriaDuplicada) {
            campoCategoria.setErrorMessage(Utilidades.texto(
                    "Ya existe un presupuesto para esta categoría y este mes",
                    "A budget already exists for this category and month"));
            campoCategoria.setInvalid(true);
            return;
        }

        Integer id = presupuestoEnEdicion == null ? null : presupuestoEnEdicion.getId();
        Presupuesto nuevo = new Presupuesto(
                id, mes, campoCategoria.getValue(), campoValor.getValue());
        nuevo.setUsuario(usuarioActual);
        try {
            nuevo.validar();
        } catch (IllegalArgumentException e) {
            Utilidades.mostrarError(e.getMessage());
            return;
        }

        if (presupuestoEnEdicion != null && presupuestoRepository.findByIdAndUsuario_Id(
                presupuestoEnEdicion.getId(), usuarioActual.getId()).isEmpty()) {
            Utilidades.mostrarError(Utilidades.texto(
                    "El presupuesto ya no está disponible. Recarga la página.",
                    "This budget is no longer available. Reload the page."));
            return;
        }

        try {
            presupuestoRepository.save(nuevo);
            presupuestos = presupuestoRepository.findAllByUsuario_Id(usuarioActual.getId());
            formulario.close();
            estadoFiltrado = null;
            actualizarMeses(nuevo.getMes());
            renderizarPresupuestos();
            Utilidades.mostrarExito(presupuestoEnEdicion == null
                    ? Utilidades.texto("Presupuesto creado", "Budget created")
                    : Utilidades.texto("Presupuesto actualizado", "Budget updated"));
        } catch (DataAccessException | IllegalArgumentException e) {
            Utilidades.mostrarError(Utilidades.texto(
                    "No se pudo guardar el presupuesto: ",
                    "Could not save the budget: ") + e.getMessage());
        }
    }

    private void confirmarEliminacion(Presupuesto presupuesto) {
        ConfirmDialog dialogo = new ConfirmDialog();
        dialogo.setHeader(Utilidades.texto("Eliminar presupuesto", "Delete budget"));
        dialogo.setText(Utilidades.estaEnIngles()
                ? "Delete the budget for " + Utilidades.nombreCategoria(presupuesto.getCategoria())
                        + " in " + Utilidades.nombreMes(presupuesto.getMes()) + "?"
                : "¿Seguro que quieres eliminar el presupuesto de "
                        + Utilidades.nombreCategoria(presupuesto.getCategoria())
                        + " para " + Utilidades.nombreMes(presupuesto.getMes()) + "?");
        dialogo.setCancelable(true);
        dialogo.setCancelText(Utilidades.texto("Cancelar", "Cancel"));
        dialogo.setConfirmText(Utilidades.texto("Eliminar", "Delete"));
        dialogo.setConfirmButtonTheme("error primary");
        dialogo.addConfirmListener(evento -> eliminarPresupuesto(presupuesto));
        dialogo.open();
    }

    private void eliminarPresupuesto(Presupuesto presupuesto) {
        Presupuesto presupuestoPropio = presupuestoRepository.findByIdAndUsuario_Id(
                presupuesto.getId(), usuarioActual.getId()).orElse(null);
        if (presupuestoPropio == null) {
            Utilidades.mostrarError(Utilidades.texto(
                    "El presupuesto ya no está disponible. Recarga la página.",
                    "This budget is no longer available. Reload the page."));
            return;
        }

        try {
            presupuestoRepository.delete(presupuestoPropio);
            presupuestos = presupuestoRepository.findAllByUsuario_Id(usuarioActual.getId());
            actualizarMeses(selectorMes.getValue());
            renderizarPresupuestos();
            Utilidades.mostrarExito(Utilidades.texto("Presupuesto eliminado", "Budget deleted"));
        } catch (DataAccessException e) {
            Utilidades.mostrarError(Utilidades.texto(
                    "No se pudo eliminar el presupuesto: ",
                    "Could not delete the budget: ") + e.getMessage());
        }
    }
}
