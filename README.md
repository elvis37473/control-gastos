# Control de Gastos Personales

Aplicación web para administrar ingresos y gastos, controlar presupuestos mensuales por categoría y consultar reportes sobre el uso del dinero.

- **Autor:** Joelvis Segovia
- **Materia:** Lógica de Programación / Aplicaciones Web
- **Fecha:** Noviembre de 2026
- **Repositorio:** https://github.com/elvis37473/control-gastos

## Descripción

Una persona puede registrar sus ingresos y gastos, definir presupuestos mensuales por categoría y consultar alertas cuando el gasto supera ciertos límites. Los movimientos y presupuestos se guardan en PostgreSQL.

## Funcionalidades

- **Movimientos:** crear, consultar, modificar y eliminar ingresos y gastos (tipo, valor, fecha, categoría y descripción), con búsqueda por descripción, categoría, valor o fecha y filtros por tipo, mes y categoría.
- **Presupuestos:** presupuesto mensual por categoría, gasto acumulado, porcentaje usado y estados en orden (hasta el 80 %), en alerta (más del 80 %) y superado (más del 100 %).
- **Reportes:** ingresos, gastos, saldo y gastos agrupados por categoría, con filtros por mes y categoría, descarga del reporte como `.txt` y una copia en `exportaciones/`.
- **Análisis (bonificación):** gráfico de barras con los gastos de los últimos seis meses y proyección del gasto al cierre del mes actual, con avisos según los presupuestos.
- Formularios con validación, notificaciones, confirmación antes de eliminar y ayudas emergentes (`Tooltip`).
- Interfaz con menú lateral adaptable y tarjetas que reorganizan su contenido según el espacio disponible.

## Tecnologías

- Java 21
- Spring Boot 4.1.2
- Vaadin 25.3.5 (Flow)
- Maven
- PostgreSQL para persistir movimientos y presupuestos
- Spring Data JPA y Flyway para el acceso y las migraciones de la base de datos
- Spring Security con BCrypt para autenticar cuentas

## Componentes de Vaadin investigados

| Componente | Dónde se usa | Para qué |
|---|---|---|
| `ProgressBar` | Presupuestos, reportes y análisis | Representa el porcentaje del presupuesto usado. |
| `MenuBar` | Reportes | Agrupa acciones para registrar movimientos, exportar y cambiar de mes. |
| `Tooltip` | Botones, barras y tarjetas | Muestra información adicional. |

## Requisitos previos

- Java 21 o superior
- PostgreSQL 18 local
- Conexión a internet la primera vez para descargar Maven y las dependencias
- Se puede usar el Maven Wrapper incluido, sin instalar Maven por separado

## PostgreSQL para desarrollo

La aplicación se conecta por defecto a `localhost:5432/control_gastos` con el usuario
`control_gastos`. Crea el usuario y la base de datos desde `psql`, conectándote como
`postgres`:

```sql
CREATE ROLE control_gastos LOGIN;
\password control_gastos
CREATE DATABASE control_gastos OWNER control_gastos;
```

`\password` solicita la contraseña sin incluirla en el comando. No guardes esa contraseña
en el repositorio. En PowerShell, establece `DB_PASSWORD` para la sesión actual antes de
ejecutar pruebas o iniciar la aplicación:

```powershell
$credential = Get-Credential -UserName control_gastos
$env:DB_PASSWORD = $credential.GetNetworkCredential().Password
```

También puedes definir `DB_URL` y `DB_USERNAME` si tu configuración local usa otros valores.
Al iniciar, Flyway aplica las migraciones pendientes. La primera cuenta registrada se hace
propietaria de los registros existentes; cada cuenta posterior recibe sus propios datos de
ejemplo. Registra tu cuenta inicial mientras la aplicación solo esté disponible localmente.

## Cómo ejecutar

Clona el repositorio y entra en la carpeta del proyecto:

```powershell
git clone https://github.com/elvis37473/control-gastos.git
cd control-gastos
```

En Windows, inicia la aplicación con:

```powershell
.\mvnw.cmd spring-boot:run
```

En macOS o Linux, usa:

```bash
./mvnw spring-boot:run
```

Luego abre <http://localhost:8080>. La primera ejecución puede tardar mientras Maven descarga los componentes necesarios. Para detener la aplicación, pulsa `Ctrl+C` en la terminal. Si el puerto 8080 está ocupado, cambia `server.port` en `src/main/resources/application.properties`.

## Cuentas y datos

El inicio de sesión usa un nombre de usuario (3–30 caracteres) y una contraseña de al menos
8 caracteres, almacenada con BCrypt. La primera cuenta registrada hereda los movimientos y
presupuestos existentes en la base. Cada cuenta nueva recibe sus propios datos de ejemplo para
los últimos seis meses. Las pantallas solo consultan y modifican los registros de la cuenta
autenticada. Los archivos antiguos de `datos-ejemplo/` son solo referencias y no se importan.

## Manual de uso

El menú lateral permite abrir las cuatro pantallas. Los botones de color de la barra superior cambian el color de acento de la aplicación.

### Movimientos

![Pantalla de movimientos](image.png)

- Escribe en la búsqueda para localizar movimientos por descripción, categoría, valor o fecha.
- Usa los filtros de tipo, mes y categoría. El resumen muestra los resultados que coinciden con la búsqueda y los filtros.
- Usa **Nuevo movimiento** para registrar un ingreso o un gasto. Los campos se validan antes de guardar.
- Edita o elimina registros desde la tabla. La eliminación solicita confirmación.
- Al registrar un gasto, la aplicación puede mostrar una advertencia si el presupuesto de esa categoría supera los umbrales de alerta.

### Presupuestos

![Pantalla de presupuestos](image-1.png)

- Elige el mes para consultar el valor presupuestado, el gasto, el saldo disponible y el porcentaje usado por categoría.
- Las tarjetas y filtros distinguen las categorías en orden, en alerta (más del 80 %) y superadas (más del 100 %).
- Puedes ordenar y filtrar la lista, consultar los gastos de una categoría, crear presupuestos, editar su valor y eliminarlos con confirmación.
- No se permite repetir una categoría en el mismo mes. Si no hay presupuestos, puedes copiar los del mes anterior.

### Reportes

![Pantalla de reportes](image-2.png)

- Elige el mes y, opcionalmente, una categoría. Las tarjetas muestran ingresos, gastos y saldo; el detalle presenta los gastos agrupados por categoría.
- El menú permite registrar un movimiento, exportar el reporte y cambiar de mes.
- El reporte se descarga como `.txt` y se intenta guardar una copia en `exportaciones/`.

### Análisis (bonificación)

![Pantalla de análisis y proyección](image-3.png)

La pantalla compara los gastos de los últimos seis meses. La barra del mes actual distingue lo gastado hasta hoy de la proyección de cierre, calculada así:

```text
proyección = gasto del mes hasta hoy ÷ día del mes actual × cantidad de días del mes
```

El gráfico se construye con componentes `Div`, sin una librería externa de gráficos. La altura de las barras es proporcional al gasto; la parte punteada de la barra del mes actual representa la diferencia entre lo gastado y la proyección.

La pantalla también compara la proyección de cada categoría con su presupuesto mensual: muestra un aviso de superación si pasa del 100 % y uno de alerta si pasa del 80 %. Para ver estos avisos, debe haber presupuestos cargados para el mes actual.

Para probar la bonificación:

1. Abre **Análisis** desde el menú lateral y revisa las seis barras y la proyección del mes.
2. Comprueba los avisos de categorías, si hay presupuestos para el mes actual.
3. En **Movimientos**, registra un gasto en una categoría presupuestada.
4. Vuelve a **Análisis** para ver el efecto del gasto en la barra y en la proyección.

## Pruebas

Ejecuta la suite automatizada con Maven Wrapper:

```powershell
.\mvnw.cmd clean test
```

En macOS o Linux:

```bash
./mvnw clean test
```

Las pruebas cubren el arranque con PostgreSQL, persistencia JPA, aislamiento entre cuentas,
modelos, utilidades y generación de datos de ejemplo. La base configurada debe estar disponible
y las variables de entorno deben estar definidas al ejecutar la suite.

## Estructura del proyecto

```text
control-gastos/
├── pom.xml
├── mvnw, mvnw.cmd
├── datos-ejemplo/          (archivos de referencia)
├── exportaciones/          (copias de reportes exportados)
├── image.png               (captura de Movimientos)
├── image-1.png             (captura de Presupuestos)
├── image-2.png             (captura de Reportes)
├── image-3.png             (captura de Análisis)
└── src/
    ├── main/
    │   ├── java/com/proyecto/gastos/com/proyecto/
    │   │   ├── Application.java
    │   │   ├── MainLayout.java
    │   │   ├── LoginView.java
    │   │   ├── RegistroView.java
    │   │   ├── MovimientosView.java
    │   │   ├── PresupuestosView.java
    │   │   ├── ReportesView.java
    │   │   ├── AnalisisView.java
    │   │   ├── archivos/GestorArchivos.java (exportación de reportes)
    │   │   ├── modelo/
    │   │   ├── repositorio/
    │   │   ├── inicializacion/
    │   │   ├── servicio/
    │   │   ├── configuracion/SecurityConfiguration.java
    │   │   └── vistas/
    │   └── resources/
    │       ├── application.properties
    │       └── db/migration/
    │           ├── V1__esquema_inicial.sql
    │           └── V2__usuarios_y_ownership.sql
    └── test/java/com/proyecto/gastos/com/proyecto/
        ├── ApplicationTests.java
        ├── archivos/GestorArchivosTest.java
        ├── inicializacion/DatosDeEjemploTest.java
        ├── modelo/ModelosTest.java
        └── vistas/UtilidadesTest.java
```

## Manejo de errores y validaciones

- Los formularios validan los campos antes de guardar y muestran los errores en la interfaz.
- Los modelos validan los datos antes de persistirlos; PostgreSQL aplica además las restricciones de la migración.
- Las consultas de movimientos y presupuestos se limitan a la cuenta autenticada.
- Los errores al guardar o eliminar registros se notifican en la interfaz.

## Limitaciones

- La primera cuenta registrada recibe los datos existentes. No expongas el registro públicamente antes de crear esa cuenta.
- Los datos se almacenan en una base PostgreSQL local; los archivos `.txt` antiguos no se importan automáticamente.
- La aplicación se ejecuta mediante la configuración de desarrollo de Spring Boot.

## Preparación para producción
El proyecto incluye un `Dockerfile` multietapa con Java 21.

### Publicación en Render

La raíz del repositorio incluye `render.yaml`, un Blueprint que crea:

- una aplicación web con Docker;
- una base PostgreSQL administrada;
- variables de conexión separadas;
- un código de registro generado automáticamente;
- comprobación de salud en `/actuator/health`.

Para desplegar:

1. Crea una cuenta en Render.
2. Conecta el repositorio de GitHub.
3. Selecciona **Blueprint** y usa `render.yaml`.
4. Confirma la creación de la aplicación y la base de datos.
5. Cuando exista el dominio definitivo, reemplaza `APP_BASE_URL` por la URL HTTPS asignada.
6. Para recuperar contraseñas por correo, configura `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD` y `MAIL_FROM`.

Variables mínimas para ejecutar el contenedor:

- `DB_URL`: URL JDBC de PostgreSQL, por ejemplo `jdbc:postgresql://host:5432/control_gastos`
- `DB_USERNAME`: usuario de la base de datos
- `DB_PASSWORD`: contraseña de la base de datos
- `APP_BASE_URL`: URL pública HTTPS usada en los enlaces de correo
- `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`: configuración SMTP
- `MAIL_FROM`: remitente de los correos

Ejemplo local de imagen:

```powershell
docker build -t control-gastos .
docker run --rm -p 8080:8080 `
  -e DB_URL="jdbc:postgresql://host.docker.internal:5432/control_gastos" `
  -e DB_USERNAME="control_gastos" `
  -e DB_PASSWORD="tu-contraseña" `
  -e APP_BASE_URL="http://localhost:8080" `
  control-gastos
```
