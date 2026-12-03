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
import com.vaadin.flow.component.datepicker.DatePicker;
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
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;
import jakarta.annotation.security.PermitAll;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.springframework.dao.DataAccessException;

@Route(value = "movimientos", layout = MainLayout.class)
@PageTitle("Movimientos | Control de Gastos")
@PermitAll
public class MovimientosView extends VerticalLayout {

    private final MovimientoRepository movimientoRepository;
    private final PresupuestoRepository presupuestoRepository;
    private final CategoriaService categoriaService;
    private final Usuario usuarioActual;
    private List<Movimiento> movimientos = new ArrayList<>();
    private List<Presupuesto> presupuestos = new ArrayList<>();

    private final Grid<Movimiento> tabla = new Grid<>();
    private final TextField campoBusqueda = new TextField(
            Utilidades.texto("Buscar", "Search"));
    private final Select<String> filtroTipo = new Select<>();
    private final ComboBox<YearMonth> filtroMes = new ComboBox<>(Utilidades.texto("Mes", "Month"));
    private final ComboBox<String> filtroCategoria =
            new ComboBox<>(Utilidades.texto("Categoría", "Category"));
    private final Span resumen = new Span();

    private final Span valorIngresos = new Span();
    private final Span valorGastos = new Span();
    private final Span valorSaldo = new Span();
    private final Span valorCantidad = new Span();

    private final Div estadoVacio = new Div();
    private final Span tituloVacio = new Span();
    private final Span detalleVacio = new Span();

    private final Dialog formulario = new Dialog();
    private final Select<String> campoTipo = new Select<>();
    private final NumberField campoValor = new NumberField(Utilidades.texto("Valor", "Amount"));
    private final DatePicker campoFecha = new DatePicker(Utilidades.texto("Fecha", "Date"));
    private final ComboBox<String> campoCategoria =
            new ComboBox<>(Utilidades.texto("Categoría", "Category"));
    private final TextField campoDescripcion =
            new TextField(Utilidades.texto("Descripción", "Description"));

    private Movimiento movimientoEnEdicion;

    public MovimientosView(MovimientoRepository movimientoRepository,
            PresupuestoRepository presupuestoRepository,
            CategoriaService categoriaService,
            UsuarioActualService usuarioActualService) {
        this.movimientoRepository = movimientoRepository;
        this.presupuestoRepository = presupuestoRepository;
        this.categoriaService = categoriaService;
        this.usuarioActual = usuarioActualService.obtener();
        setSizeFull();
        setPadding(true);
        getStyle().set("background-color", Utilidades.FONDO);

        movimientos = movimientoRepository.findAllByUsuario_Id(usuarioActual.getId());
        presupuestos = presupuestoRepository.findAllByUsuario_Id(usuarioActual.getId());

        configurarTabla();
        configurarFormulario();
        configurarFiltros();
        configurarEstadoVacio();
        actualizarMeses();
        aplicarFiltros();

        Tarjeta tarjetaTabla = new Tarjeta(crearBarraFiltros(), resumen, tabla, estadoVacio);
        add(Utilidades.crearPagina(crearEncabezado(), crearTarjetasResumen(), tarjetaTabla));

        addAttachListener(evento -> {
            VaadinSession session = evento.getUI().getSession();
            if (Boolean.TRUE.equals(
                    session.getAttribute(ReportesView.ABRIR_FORMULARIO_NUEVO))) {
                session.setAttribute(ReportesView.ABRIR_FORMULARIO_NUEVO, null);
                abrirFormulario(null);
            }
        });
    }

    private HorizontalLayout crearEncabezado() {
        H2 titulo = new H2(Utilidades.texto("Movimientos", "Transactions"));
        titulo.getStyle()
                .set("margin", "0")
                .set("color", Utilidades.TEXTO);

        Paragraph subtitulo = new Paragraph(Utilidades.texto(
                "Registra y consulta tus ingresos y gastos.",
                "Record and review your income and expenses."));
        subtitulo.getStyle()
                .set("margin", "4px 0 0")
                .set("color", Utilidades.TEXTO_SUAVE);

        Button botonNuevo = new Button(
                Utilidades.texto("Nuevo movimiento", "New transaction"), VaadinIcon.PLUS.create());
        Utilidades.estiloPrincipal(botonNuevo);
        Utilidades.aplicarTooltip(botonNuevo,
                Utilidades.texto("Registra un ingreso o un gasto", "Record income or an expense"));
        botonNuevo.addClickListener(evento -> abrirFormulario(null));

        HorizontalLayout encabezado =
                new HorizontalLayout(new Div(titulo, subtitulo), botonNuevo);
        encabezado.setWidthFull();
        encabezado.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        encabezado.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        encabezado.getStyle().set("flex-wrap", "wrap");
        return encabezado;
    }

    private Div crearTarjetasResumen() {
        Div tarjetas = new Div(
                Utilidades.crearTarjetaEstadistica(VaadinIcon.ARROW_UP,
                        Utilidades.texto("Total de ingresos", "Total income"),
                        valorIngresos, "#16a34a",
                        Utilidades.texto("Suma de los ingresos que se ven con los filtros actuales",
                                "Income shown with the current filters")),
                Utilidades.crearTarjetaEstadistica(VaadinIcon.ARROW_DOWN,
                        Utilidades.texto("Total de gastos", "Total expenses"),
                        valorGastos, "#dc2626",
                        Utilidades.texto("Suma de los gastos que se ven con los filtros actuales",
                                "Expenses shown with the current filters")),
                Utilidades.crearTarjetaEstadistica(VaadinIcon.WALLET,
                        Utilidades.texto("Balance disponible", "Available balance"),
                        valorSaldo, "#2563eb", Utilidades.texto("Ingresos menos gastos", "Income minus expenses")),
                Utilidades.crearTarjetaEstadistica(VaadinIcon.LIST,
                        Utilidades.texto("Movimientos", "Transactions"),
                        valorCantidad, "#7c3aed",
                        Utilidades.texto("Cantidad de movimientos que se ven en la tabla",
                                "Number of transactions shown in the table")));
        tarjetas.setWidthFull();
        tarjetas.getStyle()
                .set("display", "grid")
                .set("grid-template-columns", "repeat(auto-fit, minmax(210px, 1fr))")
                .set("gap", "16px");
        return tarjetas;
    }

    private HorizontalLayout crearBarraFiltros() {
        Button botonLimpiar = new Button(
                Utilidades.texto("Limpiar filtros", "Clear filters"), VaadinIcon.CLOSE_SMALL.create());
        botonLimpiar.getStyle().set("background-color", "transparent");
        Utilidades.aplicarTooltip(botonLimpiar,
                Utilidades.texto("Quita la búsqueda y todos los filtros",
                        "Clear the search and all filters"));
        botonLimpiar.addClickListener(evento -> limpiarFiltros());

        HorizontalLayout barra = new HorizontalLayout(
                campoBusqueda, filtroTipo, filtroMes, filtroCategoria, botonLimpiar);
        barra.setWidthFull();
        barra.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.END);
        barra.getStyle()
                .set("flex-wrap", "wrap")
                .set("margin-bottom", "8px");

        campoBusqueda.getStyle().set("flex", "2 1 260px");
        filtroTipo.getStyle().set("flex", "1 1 150px");
        filtroMes.getStyle().set("flex", "1 1 170px");
        filtroCategoria.getStyle().set("flex", "1 1 170px");

        resumen.getStyle()
                .set("display", "block")
                .set("margin", "4px 0 12px")
                .set("font-size", "0.9rem")
                .set("color", Utilidades.TEXTO_SUAVE);
        return barra;
    }

    private void configurarEstadoVacio() {
        Icon icono = VaadinIcon.SEARCH.create();
        icono.setSize("32px");
        icono.getStyle().set("color", Utilidades.TEXTO_SUAVE);

        tituloVacio.getStyle()
                .set("font-weight", "600")
                .set("color", Utilidades.TEXTO);
        detalleVacio.getStyle().set("color", Utilidades.TEXTO_SUAVE);

        Button botonLimpiar = new Button(
                Utilidades.texto("Limpiar filtros", "Clear filters"),
                evento -> limpiarFiltros());

        estadoVacio.add(icono, tituloVacio, detalleVacio, botonLimpiar);
        estadoVacio.getStyle()
                .set("display", "flex")
                .set("flex-direction", "column")
                .set("align-items", "center")
                .set("gap", "8px")
                .set("padding", "40px 16px")
                .set("text-align", "center");
        estadoVacio.setVisible(false);
    }

    private void configurarTabla() {
        tabla.addComponentColumn(movimiento -> Utilidades.crearEtiquetaTipo(movimiento.getTipo()))
                .setHeader(Utilidades.texto("Tipo", "Type"))
                .setAutoWidth(true)
                .setFlexGrow(0);
        tabla.addColumn(movimiento -> Utilidades.formatoFecha(movimiento.getFecha()))
                .setHeader(Utilidades.texto("Fecha", "Date"))
                .setAutoWidth(true);
        tabla.addColumn(movimiento -> Utilidades.nombreCategoria(movimiento.getCategoria()))
                .setHeader(Utilidades.texto("Categoría", "Category"))
                .setAutoWidth(true);
        tabla.addColumn(Movimiento::getDescripcion)
                .setHeader(Utilidades.texto("Descripción", "Description"))
                .setAutoWidth(true)
                .setFlexGrow(1);
        tabla.addColumn(movimiento -> Utilidades.formatoDinero(movimiento.getValor()))
                .setHeader(Utilidades.texto("Valor", "Amount"))
                .setAutoWidth(true)
                .setTextAlign(ColumnTextAlign.END);
        tabla.addComponentColumn(this::crearBotonesAcciones)
                .setHeader(Utilidades.texto("Acciones", "Actions"))
                .setAutoWidth(true)
                .setFlexGrow(0);
        tabla.setWidthFull();
        tabla.setHeight("55vh");
        tabla.setMinHeight("320px");
    }

    private HorizontalLayout crearBotonesAcciones(Movimiento movimiento) {
        Button botonEditar =
                Utilidades.crearBotonIcono(VaadinIcon.EDIT.create(),
                        Utilidades.texto("Editar movimiento", "Edit transaction"));
        botonEditar.addClickListener(evento -> abrirFormulario(movimiento));

        Icon iconoBorrar = VaadinIcon.TRASH.create();
        iconoBorrar.getStyle().set("color", "#dc2626");
        Button botonEliminar =
                Utilidades.crearBotonIcono(iconoBorrar,
                        Utilidades.texto("Eliminar movimiento", "Delete transaction"));
        botonEliminar.addClickListener(evento -> confirmarEliminacion(movimiento));

        HorizontalLayout acciones = new HorizontalLayout(botonEditar, botonEliminar);
        acciones.setSpacing(false);
        return acciones;
    }

    private void configurarFiltros() {
        campoBusqueda.setPlaceholder(Utilidades.texto(
                "Descripción, categoría, valor o fecha...",
                "Description, category, amount, or date..."));
        campoBusqueda.setPrefixComponent(VaadinIcon.SEARCH.create());
        campoBusqueda.setClearButtonVisible(true);
        campoBusqueda.setValueChangeMode(ValueChangeMode.EAGER);
        campoBusqueda.addValueChangeListener(evento -> aplicarFiltros());

        filtroTipo.setLabel(Utilidades.texto("Tipo", "Type"));
        filtroTipo.setItems(Movimiento.INGRESO, Movimiento.GASTO);
        filtroTipo.setItemLabelGenerator(Utilidades::nombreTipo);
        filtroTipo.setEmptySelectionAllowed(true);
        filtroTipo.setEmptySelectionCaption(Utilidades.texto("Todos", "All"));
        filtroTipo.addValueChangeListener(evento -> aplicarFiltros());

        filtroMes.setItemLabelGenerator(Utilidades::nombreMes);
        filtroMes.setPlaceholder(Utilidades.texto("Todos", "All"));
        filtroMes.setClearButtonVisible(true);
        filtroMes.addValueChangeListener(evento -> aplicarFiltros());

        List<String> categorias = new ArrayList<>(Movimiento.CATEGORIAS_GASTO);
        categorias.addAll(Movimiento.CATEGORIAS_INGRESO);
        categorias.addAll(categoriaService.obtenerPersonalizadas(usuarioActual.getId()).stream()
                .map(categoria -> categoria.getNombre())
                .toList());
        filtroCategoria.setItems(categorias);
        filtroCategoria.setPlaceholder(Utilidades.texto("Todas", "All"));
        filtroCategoria.setItemLabelGenerator(Utilidades::nombreCategoria);
        filtroCategoria.setClearButtonVisible(true);
        filtroCategoria.addValueChangeListener(evento -> aplicarFiltros());
    }

    private void limpiarFiltros() {
        campoBusqueda.clear();
        filtroTipo.clear();
        filtroMes.clear();
        filtroCategoria.clear();
        aplicarFiltros();
    }

    private void actualizarMeses() {
        List<YearMonth> meses = movimientos.stream()
                .map(movimiento -> YearMonth.from(movimiento.getFecha()))
                .distinct()
                .sorted(Comparator.reverseOrder())
                .toList();

        YearMonth seleccionado = filtroMes.getValue();
        filtroMes.setItems(meses);
        if (seleccionado != null && meses.contains(seleccionado)) {
            filtroMes.setValue(seleccionado);
        } else if (seleccionado != null) {
            filtroMes.clear();
        }
    }

    private void aplicarFiltros() {
        String texto = campoBusqueda.getValue() == null
                ? ""
                : campoBusqueda.getValue().trim().toLowerCase(Locale.ROOT);
        List<Movimiento> filtrados = new ArrayList<>();
        double totalIngresos = 0;
        double totalGastos = 0;

        for (Movimiento movimiento : movimientos) {
            if (!cumpleFiltros(movimiento, texto)) {
                continue;
            }
            filtrados.add(movimiento);
            if (Movimiento.INGRESO.equals(movimiento.getTipo())) {
                totalIngresos += movimiento.getValor();
            } else {
                totalGastos += movimiento.getValor();
            }
        }

        filtrados.sort(Comparator.comparing(Movimiento::getFecha)
                .thenComparingInt(Movimiento::getId)
                .reversed());
        tabla.setItems(filtrados);

        double saldo = totalIngresos - totalGastos;
        valorIngresos.setText(Utilidades.formatoDinero(totalIngresos));
        valorGastos.setText(Utilidades.formatoDinero(totalGastos));
        valorSaldo.setText(Utilidades.formatoDinero(saldo));
        valorSaldo.getStyle().set("color", saldo >= 0 ? "#166534" : "#991b1b");
        valorCantidad.setText(String.valueOf(filtrados.size()));
        resumen.setText(Utilidades.estaEnIngles()
                ? (filtrados.size() == 1 ? "1 transaction" : filtrados.size() + " transactions")
                : (filtrados.size() == 1 ? "1 movimiento" : filtrados.size() + " movimientos"));

        boolean vacio = filtrados.isEmpty();
        tabla.setVisible(!vacio);
        estadoVacio.setVisible(vacio);
        if (vacio) {
            if (movimientos.isEmpty()) {
                tituloVacio.setText(Utilidades.texto(
                        "Todavía no tienes movimientos", "You don't have any transactions yet"));
                detalleVacio.setText(Utilidades.texto(
                        "Pulsa “Nuevo movimiento” para registrar el primero.",
                        "Select “New transaction” to record your first one."));
            } else {
                tituloVacio.setText(Utilidades.texto(
                        "No encontramos movimientos", "No transactions found"));
                detalleVacio.setText(Utilidades.texto(
                        "Prueba con otra búsqueda o quita algún filtro.",
                        "Try a different search or remove a filter."));
            }
        }
    }

    private boolean cumpleFiltros(Movimiento movimiento, String texto) {
        String tipo = filtroTipo.getValue();
        if (tipo != null && !tipo.equals(movimiento.getTipo())) {
            return false;
        }
        YearMonth mes = filtroMes.getValue();
        if (mes != null && !mes.equals(YearMonth.from(movimiento.getFecha()))) {
            return false;
        }
        String categoria = filtroCategoria.getValue();
        if (categoria != null && !categoria.equals(movimiento.getCategoria())) {
            return false;
        }
        if (texto.isEmpty()) {
            return true;
        }

        String contenido = (movimiento.getDescripcion() + " "
                + movimiento.getCategoria() + " "
                + Utilidades.nombreCategoria(movimiento.getCategoria()) + " "
                + Utilidades.formatoDinero(movimiento.getValor()) + " "
                + movimiento.getFecha() + " "
                + Utilidades.formatoFecha(movimiento.getFecha()))
                .toLowerCase(Locale.ROOT);
        return contenido.contains(texto);
    }

    private void configurarFormulario() {
        campoTipo.setLabel(Utilidades.texto("Tipo", "Type"));
        campoTipo.setItems(Movimiento.INGRESO, Movimiento.GASTO);
        campoTipo.setItemLabelGenerator(Utilidades::nombreTipo);
        campoTipo.addValueChangeListener(evento -> actualizarCategoriasDelFormulario());

        campoValor.setPrefixComponent(new Span(Utilidades.simboloMoneda()));
        campoValor.setMin(0);
        campoValor.setPlaceholder("0");
        campoFecha.setLocale(Utilidades.localeActual());
        campoCategoria.setPlaceholder(Utilidades.texto("Elige una categoría", "Choose a category"));
        campoCategoria.setItemLabelGenerator(Utilidades::nombreCategoria);
        campoDescripcion.setPlaceholder(Utilidades.texto("Ej.: Mercado del mes", "E.g. groceries"));
        campoDescripcion.setMaxLength(60);
        campoDescripcion.setHelperText(Utilidades.texto("Máximo 60 caracteres", "Up to 60 characters"));

        FormLayout disposicion = new FormLayout(
                campoTipo, campoValor, campoFecha, campoCategoria, campoDescripcion);
        disposicion.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("460px", 2));
        disposicion.setColspan(campoDescripcion, 2);

        formulario.add(disposicion);
        formulario.setWidth("520px");
        formulario.setMaxWidth("95vw");

        Button botonCancelar = new Button(
                Utilidades.texto("Cancelar", "Cancel"), evento -> formulario.close());
        Button botonGuardar = new Button(
                Utilidades.texto("Guardar", "Save"), evento -> guardarMovimiento());
        Utilidades.estiloPrincipal(botonGuardar);
        formulario.getFooter().add(botonCancelar, botonGuardar);
    }

    private void actualizarCategoriasDelFormulario() {
        if (Movimiento.INGRESO.equals(campoTipo.getValue())) {
            campoCategoria.setItems(categoriaService.obtenerCategorias(
                    usuarioActual.getId(), Movimiento.INGRESO));
        } else {
            campoCategoria.setItems(categoriaService.obtenerCategorias(
                    usuarioActual.getId(), Movimiento.GASTO));
        }
        campoCategoria.clear();
    }

    private void abrirFormulario(Movimiento movimiento) {
        movimientoEnEdicion = movimiento;
        limpiarErrores();

        if (movimiento == null) {
            formulario.setHeaderTitle(Utilidades.texto("Nuevo movimiento", "New transaction"));
            campoTipo.setValue(Movimiento.GASTO);
            campoValor.clear();
            campoFecha.setValue(LocalDate.now());
            campoCategoria.clear();
            campoDescripcion.clear();
        } else {
            formulario.setHeaderTitle(Utilidades.texto("Editar movimiento", "Edit transaction"));
            campoTipo.setValue(movimiento.getTipo());
            campoValor.setValue(movimiento.getValor());
            campoFecha.setValue(movimiento.getFecha());
            campoCategoria.setValue(movimiento.getCategoria());
            campoDescripcion.setValue(movimiento.getDescripcion());
        }
        formulario.open();
    }

    private void limpiarErrores() {
        campoTipo.setInvalid(false);
        campoValor.setInvalid(false);
        campoFecha.setInvalid(false);
        campoCategoria.setInvalid(false);
        campoDescripcion.setInvalid(false);
    }

    private boolean formularioEsValido() {
        limpiarErrores();
        boolean valido = true;

        if (campoTipo.getValue() == null) {
            campoTipo.setInvalid(true);
            campoTipo.setErrorMessage(Utilidades.texto(
                    "Elige el tipo de movimiento", "Choose a transaction type"));
            valido = false;
        }
        if (campoValor.getValue() == null || !Double.isFinite(campoValor.getValue())
                || campoValor.getValue() <= 0) {
            campoValor.setInvalid(true);
            campoValor.setErrorMessage(Utilidades.texto(
                    "Escribe un valor mayor que cero", "Enter an amount greater than zero"));
            valido = false;
        }
        if (campoFecha.getValue() == null) {
            campoFecha.setInvalid(true);
            campoFecha.setErrorMessage(Utilidades.texto("Elige la fecha", "Choose a date"));
            valido = false;
        }
        if (campoCategoria.getValue() == null || campoCategoria.getValue().isBlank()) {
            campoCategoria.setInvalid(true);
            campoCategoria.setErrorMessage(Utilidades.texto(
                    "Elige una categoría", "Choose a category"));
            valido = false;
        }
        if (campoDescripcion.getValue() == null
                || campoDescripcion.getValue().isBlank()
                || campoDescripcion.getValue().length() > 60) {
            campoDescripcion.setInvalid(true);
            campoDescripcion.setErrorMessage(Utilidades.texto(
                    "Escribe una descripción de hasta 60 caracteres",
                    "Enter a description of up to 60 characters"));
            valido = false;
        }
        return valido;
    }

    private void guardarMovimiento() {
        if (!formularioEsValido()) {
            Utilidades.mostrarError(Utilidades.texto(
                    "Revisa los campos marcados en rojo", "Check the fields marked in red"));
            return;
        }

        boolean esNuevo = movimientoEnEdicion == null;
        Movimiento movimientoNuevo = esNuevo
                ? new Movimiento(campoTipo.getValue(), campoValor.getValue(), campoFecha.getValue(),
                        campoCategoria.getValue(), campoDescripcion.getValue().trim())
                : new Movimiento(movimientoEnEdicion.getId(), campoTipo.getValue(),
                        campoValor.getValue(), campoFecha.getValue(),
                        campoCategoria.getValue(), campoDescripcion.getValue().trim());
        movimientoNuevo.setUsuario(usuarioActual);

        try {
            movimientoNuevo.validar();
        } catch (IllegalArgumentException e) {
            Utilidades.mostrarError(e.getMessage());
            return;
        }

        if (!esNuevo && movimientoRepository.findByIdAndUsuario_Id(
                movimientoEnEdicion.getId(), usuarioActual.getId()).isEmpty()) {
            Utilidades.mostrarError(Utilidades.texto(
                    "El movimiento ya no está disponible. Recarga la página.",
                    "This transaction is no longer available. Reload the page."));
            return;
        }

        try {
            movimientoRepository.save(movimientoNuevo);
            movimientos = movimientoRepository.findAllByUsuario_Id(usuarioActual.getId());
            presupuestos = presupuestoRepository.findAllByUsuario_Id(usuarioActual.getId());
            formulario.close();
            actualizarMeses();
            aplicarFiltros();
            Utilidades.mostrarExito(esNuevo
                    ? Utilidades.texto("Movimiento registrado", "Transaction added")
                    : Utilidades.texto("Movimiento actualizado", "Transaction updated"));
            comprobarAlertaPresupuesto(movimientoNuevo);
        } catch (DataAccessException | IllegalArgumentException e) {
            aplicarFiltros();
            Utilidades.mostrarError(Utilidades.texto(
                    "No se pudo guardar el movimiento en la base de datos: ",
                    "Could not save the transaction to the database: ") + e.getMessage());
        }
    }

    private void comprobarAlertaPresupuesto(Movimiento movimiento) {
        if (!Movimiento.GASTO.equals(movimiento.getTipo())) {
            return;
        }
        YearMonth mes = YearMonth.from(movimiento.getFecha());
        Presupuesto presupuesto = presupuestos.stream()
                .filter(p -> p.getMes().equals(mes))
                .filter(p -> p.getCategoria().equals(movimiento.getCategoria()))
                .findFirst()
                .orElse(null);
        if (presupuesto == null) {
            return;
        }
        double gastado = presupuesto.calcularGastado(movimientos);
        double porcentaje = presupuesto.calcularPorcentaje(gastado);
        String estado = Presupuesto.obtenerEstado(porcentaje);
        if (Presupuesto.ALERTA.equals(estado)) {
            Utilidades.mostrarAdvertencia(Utilidades.texto(
                    "¡Alerta! Este gasto lleva a ", "Warning! This expense brings spending to ")
                    + Utilidades.formatoPorcentaje(porcentaje)
                    + Utilidades.texto(" del presupuesto de ", " of the ")
                    + Utilidades.nombreCategoria(presupuesto.getCategoria())
                    + Utilidades.texto(" presupuesto.", " budget."));
        } else if (Presupuesto.SUPERADO.equals(estado)) {
            Utilidades.mostrarError(Utilidades.texto(
                    "¡Presupuesto superado! Ya llevas ", "Budget exceeded! Spending is at ")
                    + Utilidades.formatoPorcentaje(porcentaje)
                    + Utilidades.texto(" del límite de ", " of the limit for ")
                    + Utilidades.nombreCategoria(presupuesto.getCategoria()) + ".");
        }
    }

    private void confirmarEliminacion(Movimiento movimiento) {
        ConfirmDialog dialogo = new ConfirmDialog();
        dialogo.setHeader(Utilidades.texto("Eliminar movimiento", "Delete transaction"));
        dialogo.setText(Utilidades.estaEnIngles()
                ? "Delete “" + movimiento.getDescripcion() + "” for "
                        + Utilidades.formatoDinero(movimiento.getValor())
                        + "? This action cannot be undone."
                : "¿Seguro que quieres eliminar “" + movimiento.getDescripcion()
                        + "” por " + Utilidades.formatoDinero(movimiento.getValor())
                        + "? Esta acción no se puede deshacer.");
        dialogo.setCancelable(true);
        dialogo.setCancelText(Utilidades.texto("Cancelar", "Cancel"));
        dialogo.setConfirmText(Utilidades.texto("Eliminar", "Delete"));
        dialogo.setConfirmButtonTheme("error primary");
        dialogo.addConfirmListener(evento -> eliminarMovimiento(movimiento));
        dialogo.open();
    }

    private void eliminarMovimiento(Movimiento movimiento) {
        Movimiento movimientoPropio = movimientoRepository.findByIdAndUsuario_Id(
                movimiento.getId(), usuarioActual.getId()).orElse(null);
        if (movimientoPropio == null) {
            Utilidades.mostrarError(Utilidades.texto(
                    "El movimiento ya no está disponible. Recarga la página.",
                    "This transaction is no longer available. Reload the page."));
            return;
        }

        try {
            movimientoRepository.delete(movimientoPropio);
            movimientos = movimientoRepository.findAllByUsuario_Id(usuarioActual.getId());
            actualizarMeses();
            aplicarFiltros();
            Utilidades.mostrarExito(Utilidades.texto("Movimiento eliminado", "Transaction deleted"));
        } catch (DataAccessException e) {
            aplicarFiltros();
            Utilidades.mostrarError(Utilidades.texto(
                    "No se pudo eliminar el movimiento de la base de datos: ",
                    "Could not delete the transaction from the database: ") + e.getMessage());
        }
    }
}
