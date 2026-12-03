package com.proyecto.gastos.com.proyecto;

import com.proyecto.gastos.com.proyecto.modelo.Usuario;
import com.proyecto.gastos.com.proyecto.modelo.Movimiento;
import com.proyecto.gastos.com.proyecto.servicio.PreferenciasRegionalesService;
import com.proyecto.gastos.com.proyecto.servicio.CorreoCuentaService;
import com.proyecto.gastos.com.proyecto.servicio.CuentaDatosService;
import com.proyecto.gastos.com.proyecto.servicio.CategoriaService;
import com.proyecto.gastos.com.proyecto.servicio.UsuarioActualService;
import com.proyecto.gastos.com.proyecto.vistas.SelectorRegional;
import com.proyecto.gastos.com.proyecto.vistas.Utilidades;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.menubar.MenuBar;
import com.vaadin.flow.component.contextmenu.MenuItem;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.shared.Tooltip;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.dom.Element;
import com.vaadin.flow.server.VaadinServletRequest;
import com.vaadin.flow.server.VaadinServletResponse;
import jakarta.annotation.security.PermitAll;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.mail.MailException;
import org.springframework.dao.DataAccessException;

@PermitAll
public class MainLayout extends AppLayout {

    private final PreferenciasRegionalesService preferenciasRegionalesService;
    private final CorreoCuentaService correoCuentaService;
    private final CuentaDatosService cuentaDatosService;
    private final CategoriaService categoriaService;
    private final Usuario usuarioActual;

    private static final String ESTILOS = """
            :root {
                --color-acento: #2563eb;
                --fondo: #f8fafc;
                --superficie: #ffffff;
                --texto: #0f172a;
                --texto-suave: #64748b;
                --borde: #e2e8f0;
                --ingreso: #16a34a;
                --gasto: #dc2626;
                --alerta: #f59e0b;
            }
            :root[data-theme="dark"] {
                --fondo: #0f172a;
                --superficie: #1e293b;
                --texto: #f8fafc;
                --texto-suave: #cbd5e1;
                --borde: #334155;
            }

            .marca {
                display: flex;
                align-items: center;
                gap: 10px;
                min-width: 0;
            }
            .marca-logo {
                display: flex;
                align-items: center;
                justify-content: center;
                width: 34px;
                height: 34px;
                flex-shrink: 0;
                border-radius: 10px;
                background: var(--color-acento);
                color: #ffffff;
                box-shadow: 0 2px 6px color-mix(in srgb, var(--color-acento) 40%, transparent);
            }
            .marca-logo vaadin-icon {
                width: 18px;
                height: 18px;
            }
            .marca-nombre {
                margin: 0;
                font-size: 1.05rem;
                font-weight: 700;
                letter-spacing: -0.01em;
                white-space: nowrap;
            }
            .punto-color {
                width: 22px;
                height: 22px;
                min-width: 22px;
                padding: 0;
                border: 2px solid #ffffff;
                border-radius: 50%;
                box-shadow: 0 0 0 1px var(--borde);
                cursor: pointer;
                transition: transform 0.15s ease;
            }
            .punto-color:hover {
                transform: scale(1.18);
            }

            .menu-etiqueta {
                display: block;
                padding: 16px 16px 4px 16px;
                font-size: 0.7rem;
                font-weight: 600;
                letter-spacing: 0.08em;
                color: var(--texto-suave);
            }
            vaadin-side-nav-item {
                border-radius: 8px;
                margin-bottom: 2px;
                transition: background-color 0.15s ease;
            }
            vaadin-side-nav-item:hover {
                background-color: color-mix(in srgb, var(--color-acento) 8%, transparent);
            }
            vaadin-side-nav-item[current] {
                background-color: color-mix(in srgb, var(--color-acento) 14%, transparent);
                box-shadow: inset 3px 0 0 var(--color-acento);
                font-weight: 600;
            }
            vaadin-side-nav-item:hover vaadin-icon,
            vaadin-side-nav-item[current] vaadin-icon {
                color: var(--color-acento);
            }

            .budget-progress-bar { width: 100%; }
            .budget-progress-bar::part(bar) { border-radius: 999px; }
            .budget-grid {
                display: grid;
                grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
                gap: 16px;
                width: 100%;
            }

            @media (max-width: 420px) {
                .marca-nombre { display: none; }
            }

            @media (prefers-reduced-motion: reduce) {
                * {
                    transition: none !important;
                    animation: none !important;
                }
            }
            """;

    public MainLayout(PreferenciasRegionalesService preferenciasRegionalesService,
            CorreoCuentaService correoCuentaService,
            CuentaDatosService cuentaDatosService,
            CategoriaService categoriaService,
            UsuarioActualService usuarioActualService) {
        this.preferenciasRegionalesService = preferenciasRegionalesService;
        this.correoCuentaService = correoCuentaService;
        this.cuentaDatosService = cuentaDatosService;
        this.categoriaService = categoriaService;
        this.usuarioActual = usuarioActualService.obtener();
        preferenciasRegionalesService.aplicarPreferencias(usuarioActual);
        createHeader();
        createNavigation();
        setDrawerOpened(true);
        agregarEstilos();
        recordarColor();
        recordarTema();
    }

    private void createHeader() {
        DrawerToggle drawerToggle = new DrawerToggle();
        String etiquetaMenu = Utilidades.texto(
                "Mostrar u ocultar el menú", "Show or hide the menu");
        drawerToggle.getElement().setAttribute("aria-label", etiquetaMenu);
        Tooltip.forComponent(drawerToggle).withText(etiquetaMenu);

        Div logo = new Div(VaadinIcon.WALLET.create());
        logo.addClassName("marca-logo");

        H1 title = new H1("Control de Gastos");
        title.addClassName("marca-nombre");

        Div marca = new Div(logo, title);
        marca.addClassName("marca");

        HorizontalLayout header = new HorizontalLayout(
                drawerToggle, marca, crearSelectorColor(), crearMenuUsuario());
        header.setWidthFull();
        header.expand(marca);
        header.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        header.getStyle().set("padding-right", "16px");

        addToNavbar(header);
    }

    private MenuBar crearMenuUsuario() {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        String nombreUsuario = autenticacion == null ? "Cuenta" : autenticacion.getName();
        boolean ingles = "en".equals(Utilidades.localeActual().getLanguage());
        MenuBar menu = new MenuBar();
        MenuItem cuenta = menu.addItem(nombreUsuario);
        cuenta.getSubMenu().addItem(
                ingles ? "Language and region" : "Idioma y región",
                evento -> abrirPreferenciasRegionales());
        cuenta.getSubMenu().addItem(
                ingles ? "Recovery email" : "Correo de recuperación",
                evento -> abrirConfiguracionCorreo());
        cuenta.getSubMenu().addItem(
                ingles ? "Export my data" : "Exportar mis datos",
                evento -> abrirExportacionDatos());
        cuenta.getSubMenu().addItem(
                ingles ? "Privacy" : "Privacidad",
                evento -> UI.getCurrent().navigate("privacidad"));
        cuenta.getSubMenu().addItem(
                ingles ? "Manage categories" : "Administrar categorías",
                evento -> abrirCategorias());
        cuenta.getSubMenu().addItem(
                ingles ? "Toggle dark mode" : "Cambiar modo oscuro",
                evento -> cambiarTema());
        cuenta.getSubMenu().addItem(
                ingles ? "Delete account" : "Eliminar cuenta",
                evento -> abrirEliminacionCuenta());
        cuenta.getSubMenu().addItem(
                ingles ? "Sign out" : "Cerrar sesión", evento -> cerrarSesion());
        return menu;
    }

    private void abrirExportacionDatos() {
        boolean ingles = "en".equals(Utilidades.localeActual().getLanguage());
        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle(ingles ? "Export your data" : "Exporta tus datos");
        dialogo.add(new Span(ingles
                ? "Download a copy containing your profile, transactions and budgets."
                : "Descarga una copia con tu perfil, movimientos y presupuestos."));

        StreamResource recurso = new StreamResource(
                "control-gastos-datos.csv",
                () -> new java.io.ByteArrayInputStream(
                        cuentaDatosService.exportarDatos(usuarioActual.getId())));
        recurso.setContentType("text/csv; charset=UTF-8");
        Anchor descargar = new Anchor(recurso, ingles ? "Download CSV" : "Descargar CSV");
        descargar.setTarget("_blank");
        descargar.getElement().setAttribute("download", true);

        Button cerrar = new Button(ingles ? "Close" : "Cerrar",
                evento -> dialogo.close());
        dialogo.getFooter().add(cerrar);
        dialogo.add(descargar);
        dialogo.setWidth("min(460px, 95vw)");
        dialogo.open();
    }

    private void abrirEliminacionCuenta() {
        boolean ingles = "en".equals(Utilidades.localeActual().getLanguage());
        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle(ingles ? "Delete account" : "Eliminar cuenta");
        dialogo.add(new Span(ingles
                ? "This action permanently deletes your account, transactions and budgets."
                : "Esta acción elimina permanentemente tu cuenta, movimientos y presupuestos."));

        PasswordField contrasena = new PasswordField(
                ingles ? "Confirm your password" : "Confirma tu contraseña");
        contrasena.setWidthFull();
        dialogo.add(contrasena);

        Button cancelar = new Button(ingles ? "Cancel" : "Cancelar",
                evento -> dialogo.close());
        Button eliminar = new Button(ingles ? "Delete permanently" : "Eliminar permanentemente");
        eliminar.getElement().getThemeList().add("error");
        eliminar.addClickListener(evento -> {
            if (contrasena.isEmpty()) {
                contrasena.setInvalid(true);
                contrasena.setErrorMessage(ingles
                        ? "Enter your password." : "Escribe tu contraseña.");
                return;
            }
            try {
                cuentaDatosService.eliminarCuenta(usuarioActual.getId(), contrasena.getValue());
                dialogo.close();
                VaadinServletRequest solicitud = VaadinServletRequest.getCurrent();
                VaadinServletResponse respuesta = VaadinServletResponse.getCurrent();
                if (solicitud != null && respuesta != null) {
                    new SecurityContextLogoutHandler().logout(
                            solicitud.getHttpServletRequest(),
                            respuesta.getHttpServletResponse(),
                            SecurityContextHolder.getContext().getAuthentication());
                }
                UI.getCurrent().getPage().setLocation(
                        "/login?cuentaEliminada");
            } catch (IllegalArgumentException e) {
                Utilidades.mostrarError(e.getMessage());
            } catch (org.springframework.dao.DataAccessException e) {
                Utilidades.mostrarError(ingles
                        ? "The account could not be deleted."
                        : "No se pudo eliminar la cuenta.");
            }
        });
        dialogo.getFooter().add(cancelar, eliminar);
        dialogo.setWidth("min(460px, 95vw)");
        dialogo.open();
    }

    private void abrirCategorias() {
        boolean ingles = "en".equals(Utilidades.localeActual().getLanguage());
        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle(ingles ? "Personal categories" : "Categorías personales");

        Select<String> tipo = new Select<>();
        tipo.setLabel(ingles ? "Type" : "Tipo");
        tipo.setItems(Movimiento.INGRESO, Movimiento.GASTO);
        tipo.setItemLabelGenerator(valor -> Movimiento.INGRESO.equals(valor)
                ? (ingles ? "Income" : "Ingreso")
                : (ingles ? "Expense" : "Gasto"));
        tipo.setValue(Movimiento.GASTO);

        TextField nombre = new TextField(ingles ? "Name" : "Nombre");
        nombre.setMaxLength(40);
        nombre.setWidthFull();
        Div lista = new Div();
        lista.getStyle()
                .set("display", "flex")
                .set("flex-direction", "column")
                .set("gap", "8px")
                .set("width", "100%");

        java.util.concurrent.atomic.AtomicReference<Runnable> actualizarListaRef =
                new java.util.concurrent.atomic.AtomicReference<>();
        Runnable actualizarLista = () -> {
            lista.removeAll();
            categoriaService.obtenerPersonalizadas(usuarioActual.getId()).forEach(categoria -> {
                HorizontalLayout fila = new HorizontalLayout();
                fila.setWidthFull();
                fila.setAlignItems(FlexComponent.Alignment.CENTER);
                Span texto = new Span(categoria.getNombre());
                fila.expand(texto);
                Button eliminar = new Button(VaadinIcon.TRASH.create());
                eliminar.addThemeNames("tertiary-inline", "error");
                eliminar.addClickListener(evento -> {
                    try {
                        categoriaService.eliminar(usuarioActual.getId(), categoria.getId());
                        actualizarListaRef.get().run();
                    } catch (org.springframework.dao.DataAccessException e) {
                        Utilidades.mostrarError(ingles
                                ? "The category could not be deleted."
                                : "No se pudo eliminar la categoría.");
                }
                });
                fila.add(texto, eliminar);
                lista.add(fila);
            });
        };
        actualizarListaRef.set(actualizarLista);

        Button crear = new Button(ingles ? "Add category" : "Agregar categoría");
        Utilidades.estiloPrincipal(crear);
        crear.addClickListener(evento -> {
            try {
                categoriaService.crear(usuarioActual.getId(), tipo.getValue(), nombre.getValue());
                nombre.clear();
                actualizarLista.run();
                Utilidades.mostrarExito(ingles
                        ? "Category created."
                        : "Categoría creada.");
            } catch (IllegalArgumentException e) {
                Utilidades.mostrarError(e.getMessage());
            } catch (org.springframework.dao.DataAccessException e) {
                Utilidades.mostrarError(ingles
                        ? "The category could not be created."
                        : "No se pudo crear la categoría.");
            }
        });

        actualizarLista.run();
        dialogo.add(tipo, nombre, crear, lista);
        dialogo.setWidth("min(520px, 95vw)");
        dialogo.open();
    }

    private void abrirConfiguracionCorreo() {
        boolean ingles = "en".equals(Utilidades.localeActual().getLanguage());
        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle(ingles ? "Recovery email" : "Correo de recuperación");
        EmailField correo = new EmailField(
                ingles ? "Email address" : "Dirección de correo");
        correo.setMaxLength(254);
        correo.setWidthFull();
        correo.setClearButtonVisible(true);
        if (usuarioActual.getEmail() != null) {
            correo.setValue(usuarioActual.getEmail());
        }
        Span estado = new Span(usuarioActual.isEmailVerificado()
                ? (ingles ? "Verified" : "Verificado")
                : (ingles ? "Not verified" : "Sin verificar"));
        dialogo.add(correo, estado);

        Button cancelar = new Button(ingles ? "Cancel" : "Cancelar",
                evento -> dialogo.close());
        Button guardar = new Button(ingles ? "Save and verify" : "Guardar y verificar",
                evento -> {
                    if (correo.isInvalid()) {
                        correo.setErrorMessage(ingles
                                ? "Enter a valid email address."
                                : "Escribe un correo válido.");
                        correo.setInvalid(true);
                        return;
                    }
                    try {
                        String valor = correo.getValue();
                        correoCuentaService.actualizarCorreo(usuarioActual.getId(), valor);
                        usuarioActual.setEmail(valor == null || valor.isBlank()
                                ? null : valor.strip().toLowerCase(java.util.Locale.ROOT));
                        usuarioActual.setEmailVerificado(false);
                        dialogo.close();
                        Utilidades.mostrarExito(valor == null || valor.isBlank()
                                ? (ingles ? "Recovery email removed." : "Correo eliminado.")
                                : (ingles ? "Verification email sent."
                                        : "Correo de verificación enviado."));
                    } catch (IllegalArgumentException e) {
                        Utilidades.mostrarError(e.getMessage());
                    } catch (MailException e) {
                        Utilidades.mostrarError(ingles
                                ? "Email saved, but verification could not be sent. Check SMTP settings and retry."
                                : "Correo guardado, pero no se pudo enviar la verificación. Revisa SMTP e inténtalo de nuevo.");
                    } catch (DataAccessException e) {
                        Utilidades.mostrarError(ingles
                                ? "Could not update the recovery email."
                                : "No se pudo actualizar el correo de recuperación.");
                    }
                });
        Utilidades.estiloPrincipal(guardar);
        dialogo.getFooter().add(cancelar, guardar);
        dialogo.setWidth("min(460px, 95vw)");
        dialogo.open();
    }

    private void abrirPreferenciasRegionales() {
        boolean ingles = "en".equals(Utilidades.localeActual().getLanguage());
        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle(ingles ? "Language and region" : "Idioma y región");
        SelectorRegional selector = new SelectorRegional(
                preferenciasRegionalesService,
                usuarioActual.getLanguageCode(),
                usuarioActual.getCountryCode(),
                preferenciasRegionalesService::aplicar);

        Button cancelar = new Button(ingles ? "Cancel" : "Cancelar", evento -> {
            preferenciasRegionalesService.aplicarPreferencias(usuarioActual);
            dialogo.close();
        });
        Button guardar = new Button(ingles ? "Save preferences" : "Guardar preferencias", evento -> {
            preferenciasRegionalesService.guardar(
                    selector.getLanguageCode(), selector.getCountryCode());
            usuarioActual.setLanguageCode(selector.getLanguageCode());
            usuarioActual.setCountryCode(selector.getCountryCode());
            preferenciasRegionalesService.aplicarPreferencias(usuarioActual);
            dialogo.close();
            UI.getCurrent().getPage().reload();
        });
        Utilidades.estiloPrincipal(guardar);
        dialogo.add(selector);
        dialogo.getFooter().add(cancelar, guardar);
        dialogo.setWidth("min(460px, 95vw)");
        dialogo.open();
    }

    private void cerrarSesion() {
        VaadinServletRequest solicitud = VaadinServletRequest.getCurrent();
        VaadinServletResponse respuesta = VaadinServletResponse.getCurrent();
        if (solicitud == null || respuesta == null) {
            throw new IllegalStateException("No se pudo completar el cierre de sesión");
        }
        new SecurityContextLogoutHandler().logout(
                solicitud.getHttpServletRequest(),
                respuesta.getHttpServletResponse(),
                SecurityContextHolder.getContext().getAuthentication());
        UI.getCurrent().getPage().setLocation("/login");
    }

    private HorizontalLayout crearSelectorColor() {
        HorizontalLayout selector = new HorizontalLayout(
                crearPuntoColor(Utilidades.texto("Azul", "Blue"), "#2563eb"),
                crearPuntoColor(Utilidades.texto("Verde", "Green"), "#16a34a"),
                crearPuntoColor(Utilidades.texto("Violeta", "Purple"), "#7c3aed"),
                crearPuntoColor(Utilidades.texto("Naranja", "Orange"), "#ea580c"));
        selector.setSpacing(false);
        selector.getStyle().set("gap", "8px");
        selector.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        return selector;
    }

    private Button crearPuntoColor(String nombre, String color) {
        Button punto = new Button();
        punto.addClassName("punto-color");
        punto.setAriaLabel(Utilidades.texto("Color de la aplicación: ", "App color: ") + nombre);
        punto.getStyle().set("background-color", color);
        Tooltip.forComponent(punto).withText(
                Utilidades.texto("Color ", "Color ") + nombre.toLowerCase());
        punto.addClickListener(evento -> cambiarColor(color));
        return punto;
    }

    private void cambiarColor(String color) {
        UI.getCurrent().getPage().executeJs(
                "document.documentElement.style.setProperty('--color-acento', $0);"
                        + "document.documentElement.style.setProperty('--aura-accent-color', $0);"
                        + "try { localStorage.setItem('color-acento', $0); } catch (e) {}",
                color);
    }

    private void recordarColor() {
        addAttachListener(evento -> evento.getUI().getPage().executeJs(
                "let c = null;"
                        + "try { c = localStorage.getItem('color-acento'); } catch (e) {}"
                        + "if (c) {"
                        + "  document.documentElement.style.setProperty('--color-acento', c);"
                        + "  document.documentElement.style.setProperty('--aura-accent-color', c);"
                        + "}"));
    }

    private void cambiarTema() {
        UI.getCurrent().getPage().executeJs("""
                        const oscuro = document.documentElement.dataset.theme !== 'dark';
                        document.documentElement.dataset.theme = oscuro ? 'dark' : 'light';
                        localStorage.setItem('tema-control-gastos', oscuro ? 'dark' : 'light');
                        """);
    }

    private void recordarTema() {
        addAttachListener(evento -> evento.getUI().getPage().executeJs("""
                        const tema = localStorage.getItem('tema-control-gastos');
                        if (tema === 'dark') {
                            document.documentElement.dataset.theme = 'dark';
                        }
                        """));
    }

    private void createNavigation() {
        boolean ingles = "en".equals(Utilidades.localeActual().getLanguage());
        Span label = new Span(ingles ? "MAIN MENU" : "MENÚ PRINCIPAL");
        label.addClassName("menu-etiqueta");

        SideNav navigation = new SideNav();
        navigation.getStyle().set("padding", "8px");
        navigation.addItem(new SideNavItem(ingles ? "Transactions" : "Movimientos", MovimientosView.class,
                VaadinIcon.EXCHANGE.create()));
        navigation.addItem(new SideNavItem(ingles ? "Budgets" : "Presupuestos", PresupuestosView.class,
                VaadinIcon.WALLET.create()));
        navigation.addItem(new SideNavItem(ingles ? "Reports" : "Reportes", ReportesView.class,
                VaadinIcon.CHART.create()));
        navigation.addItem(new SideNavItem(ingles ? "Insights" : "Análisis", AnalisisView.class,
                VaadinIcon.BAR_CHART.create()));

        addToDrawer(label, navigation);
    }

    private void agregarEstilos() {
        Element style = new Element("style");
        style.setText(ESTILOS);
        getElement().appendChild(style);
        Utilidades.aplicarEstilosInteractivos(this);
    }
}
