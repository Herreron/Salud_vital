# SaludVital

**Sistema Integral de Gestión Clínica** desarrollado como proyecto final de **Bases de Datos** (Universidad del Valle). Es una aplicación de escritorio en **Java 21 + Swing + FlatLaf 3.8** conectada a **PostgreSQL** mediante **JDBC puro** (`PreparedStatement` parametrizado y transacciones explícitas), siguiendo arquitectura **MVC + DAO**.

---

## Capturas de pantalla

### Inicio de sesión
![Inicio de sesión](docs/screenshots/01_login.png)

### Módulo de Recepción — Agendamiento de citas
![Recepción - Agendar cita](docs/screenshots/02_recepcion_agendar.png)

### Módulo de Facturación — Procesar pago
![Facturación - Procesar pago](docs/screenshots/03_facturacion_pago.png)

### Módulo de Médico — Agenda y atención clínica
![Médico - Mi agenda](docs/screenshots/04_medico_agenda.png)

### Módulo de Administrador — Gestión de personal
![Administrador - Personal](docs/screenshots/05_admin_personal.png)

### Módulo de Administrador — Reportes gerenciales
![Administrador - Reportes](docs/screenshots/06_admin_reportes.png)

---

## Funcionalidades por perfil

### Recepción (`RECEPCIONISTA`)
- Búsqueda, registro y actualización de pacientes con campos dinámicos según categoría (`Afiliado` EPS, `Convenio empresarial` y `Particular`).
- **Agendar cita** con filtros de especialidad, especialista, fecha (bloqueo de fechas pasadas) y hora; cálculo estimado de tarifa según tipo de consulta, convenio o copago EPS.
- **Reagendar y cancelar cita** aplicando validación de mínimo 6 horas de anticipación.
- **Registrar llegada** (`PROGRAMADA` → `EN_ESPERA`) para pacientes con cita del día.
- **Atención por urgencia** (asignación de turno inmediato en estado `EN_CURSO` sin cita previa).
- **Historial de citas** del paciente consultado por fecha y especialidad.

### Facturación (`RECEPCIONISTA` — pestaña `$ Facturación`)
- Búsqueda de facturas por estado (`Todas`, `Activa`, `Pagada`, `Con saldo / Deuda`), fecha o código de factura.
- Desglose consolidado: consulta neta (base − descuento/cobertura EPS), servicios adicionales autorizados y medicamentos recetados.
- **5 medios de pago** con íconos vectoriales 2D: `Efectivo`, `Débito`, `Crédito`, `Transferencia` y `Llave Bre-B`.
- Modalidades de **Pago total** y **Pago parcial (Abono)** con cálculo automático de cambio en efectivo, saldo restante y validaciones en línea.
- Registro de deuda pendiente y generación de comprobante de pago.

### Médico (`MEDICO`)
- **Mi agenda**: filtro por fecha y estado, orden cronológico, bloqueo automático para impedir iniciar una segunda consulta mientras haya otra `EN_CURSO`.
- Transición controlada de estados: `EN_ESPERA` → `EN_CURSO` (`Iniciar consulta`) → `FINALIZADA` (`Guardar evaluación y finalizar`).
- Evaluación médica y diagnóstico obligatorios, autorización de **servicios adicionales** y **receta de medicamentos** (dosis, frecuencia, duración e indicaciones) sin exposición de precios al perfil médico.
- **Historial de atenciones**: sincronizado en tiempo real con la agenda, búsqueda por documento, filtros por fecha/estado y diálogo modal de detalle en solo lectura.

### Administrador (`ADMINISTRADOR`)
- **Catálogos y Tarifas**: gestión de tipos de consulta, especialidades, servicios adicionales (código autogenerado y selector/creación de categorías) y medicamentos (precio unitario, presentación y vía de administración).
- **Convenios y EPS**: CRUD de empresas de convenio (NIT, contacto, porcentaje de descuento y vigencia) y aseguradoras/EPS (código, nombre y porcentaje de copago).
- **Personal**: gestión de empleados (rol único `ADMINISTRADOR` no duplicable en creación), especialidad médica, antigüedad calculada por fecha de ingreso, regla de supervisión médica (solo médicos con **≥ 5 años de antigüedad** y de la **misma especialidad**) y generación automática de usuario, correo institucional y contraseña inicial (número de documento) con comprobante imprimible.
- **Pacientes**: listado, búsqueda, registro y actualización reutilizando el formulario modal.
- **6 Reportes gerenciales**:
  1. Consulta de citas (fecha, especialidad y paciente).
  2. Ingresos mensuales por servicios adicionales.
  3. Cartera y deudas pendientes (con búsqueda por cédula).
  4. Facturación y recaudos por método de pago y categoría de paciente.
  5. Demanda por especialidad, servicios más solicitados y tasa de cancelación.
  6. Consumo de medicamentos recetados.

### Perfil de empleado (todos los roles)
- Al hacer clic en las iniciales del usuario en la barra superior se abre el diálogo de perfil para actualizar la contraseña de forma segura.

---

## Arquitectura y estructura del proyecto

```text
Salud_vital/
├── config/
│   └── db.properties.example        # Plantilla de conexión local (db.properties está en .gitignore)
├── database/
│   ├── schema.sql                   # DDL de las 16 tablas normalizadas en 3FN
│   └── seed.sql                     # Datos de prueba 2025-2026 (55 pacientes, 25 médicos, 392 citas, 336 facturas)
├── docs/
│   ├── Informe_Proyecto.docx        # Documento académico del proyecto
│   ├── proyecto_final_bd 2026-2.pdf # Enunciado de la asignatura
│   └── screenshots/                 # Capturas de la aplicación en ejecución
├── resources/
│   ├── fonts/                       # Roboto Condensed (Regular y Bold)
│   └── icons/                       # Logotipo, íconos de interfaz y app_icon.png
├── src/com/saludvital/
│   ├── App.java                     # Punto de entrada de la aplicación
│   ├── config/                      # DatabaseConnection, DaoFactory, ConnectionTestMain
│   ├── controller/                  # Controladores MVC (Auth, Reception, Billing, Doctor, Admin, Reports)
│   ├── dao/                         # Interfaces DAO
│   │   ├── jdbc/                    # Implementaciones PostgreSQL JDBC parametrizadas (activas por defecto)
│   │   └── mock/                    # Implementaciones en memoria (respaldo)
│   ├── model/                       # Entidades de dominio y enumeraciones
│   ├── util/                        # FormatUtil, ValidationUtil, PricingUtil, JdbcUtil, ResourceManager
│   └── view/
│       ├── MainFrame.java           # Ventana principal con CardLayout y barra superior
│       ├── components/              # Componentes Swing reutilizables e íconos vectoriales Graphics2D
│       ├── dialogs/                 # Diálogos modales (calendario, paciente, detalle, credenciales, contraseña)
│       └── panels/                  # Vistas principales de cada módulo
└── pom.xml                          # Configuración Maven (Java 21, FlatLaf 3.8, PostgreSQL JDBC 42.7.4)
```

---

## Base de datos (PostgreSQL — 16 tablas en 3FN)

| Dominio | Tablas |
| --- | --- |
| **Catálogos** | `aseguradora`, `empresa_convenio`, `especialidad`, `tipo_consulta`, `servicio`, `medicamento` |
| **Pacientes** | `paciente`, `paciente_afiliado`, `paciente_convenio` |
| **Personal** | `empleado` (relación reflexiva `supervisor_id`), `medico` |
| **Atención clínica** | `cita`, `cita_servicio`, `receta_medicamento` |
| **Facturación** | `factura`, `pago` |

- **Estados de cita (`CHECK`)**: `PROGRAMADA`, `EN_ESPERA`, `EN_CURSO`, `FINALIZADA`, `CANCELADA`.
- **Estados de factura (`CHECK`)**: `PENDIENTE`, `PARCIAL`, `PAGADA`, `ANULADA`.
- **Roles (`CHECK`)**: `ADMINISTRADOR`, `RECEPCIONISTA`, `MEDICO`.
- **Cálculo tarifario consistente**:
  - `PARTICULAR`: paga el 100% del costo base.
  - `CONVENIO_EMPRESARIAL`: aplica `porcentaje_descuento` de la empresa de convenio sobre el costo base.
  - `AFILIADO`: aplica `porcentaje_copago` de la aseguradora/EPS como valor a pagar por el paciente; la EPS cubre la diferencia.
- **SQL básico y seguro**: consultas parametrizadas con `PreparedStatement`, `try-with-resources`, recuperación de llaves autogeneradas (`Statement.RETURN_GENERATED_KEYS`) y transacciones explícitas (`setAutoCommit(false)`, `commit`, `rollback`) en escrituras compuestas.

---

## Instalación y ejecución

### 1. Requisitos previos
- **JDK 21** (verificable con `java -version`).
- **PostgreSQL 14+** activo en local o remoto.
- No requiere instalar Maven globalmente: se incluye **Maven Wrapper** (`./mvnw` en Linux/macOS y `mvnw.cmd` en Windows).

### 2. Crear la base de datos y cargar los scripts
```bash
psql -U postgres -c "CREATE DATABASE salud_vital;"
psql -U postgres -d salud_vital -f database/schema.sql
psql -U postgres -d salud_vital -f database/seed.sql
```

### 3. Configurar credenciales locales
Copia la plantilla y define tu contraseña real de PostgreSQL (el archivo `config/db.properties` está ignorado en `.gitignore`):
```bash
cp config/db.properties.example config/db.properties
```

Contenido de `config/db.properties`:
```properties
db.host=127.0.0.1
db.port=5432
db.name=salud_vital
db.user=postgres
db.password=TU_CONTRASEÑA_LOCAL
```
> También puedes usar variables de entorno (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`), las cuales tienen prioridad sobre `config/db.properties`.

### 4. Compilar, probar conexión y ejecutar
```bash
# Compilar
./mvnw clean compile

# Probar conexión a PostgreSQL
./mvnw exec:java -Dexec.mainClass="com.saludvital.config.ConnectionTestMain"

# Iniciar SaludVital
./mvnw exec:java
```
> Para alternar temporalmente a los datos mock en memoria (sin PostgreSQL), cambia `USE_JDBC` a `false` en `src/com/saludvital/config/DaoFactory.java`.

---

## Credenciales y datos de prueba

Incluidos en `database/seed.sql`:

| Rol | Usuario | Contraseña | Nombre |
| --- | --- | --- | --- |
| **Administrador** | `admin` | `admin123` | Dra. Patricia Vega |
| **Recepcionista** | `camila.rios` | `1234` | Camila Ríos (Mañana) |
| **Recepcionista** | `mateo.castro` | `1234` | Mateo Castro (Tarde) |
| **Médico** | `gerardo.ordonez` | `1234` | Dr. Gerardo Ordóñez (Medicina General) |
| **Médico** | `carlos.mendez` | `1234` | Dr. Carlos Méndez (Cardiología) |

**Pacientes de ejemplo** (hay 55 pacientes con historial 2025–2026):

| Documento | Nombre | Categoría |
| --- | --- | --- |
| `CC 12345678` | Maria Fernanda Lopez Benitez | Convenio empresarial (`TechValle S.A.S` — 20% desc.) |
| `CC 98765432` | Jorge Alejandro Ramirez | Afiliado (`EPS Sura` — 15% copago) |
| `CC 1113456789` | Laura Catalina Gomez | Particular |
| `CE 789456` | Ana Sofia Herrera | Convenio empresarial (`Banco del Pacífico` — 25% desc.) |

---

## Estándares técnicos aplicados
- **POO clásica estricta**: sin expresiones lambda, referencias a método, streams ni operadores ternarios; clases anónimas explícitas y condicionales `if / else`.
- **Una sola clase por archivo `.java`**, identificadores en inglés y comentarios breves en español.
- **SQL introductorio limpio**: sin CTEs, funciones ventana, `CASE WHEN`, `COALESCE`, vistas ni triggers; toda la lógica condicional y cálculo de porcentajes se realiza en Java.
- **Tipografía consistente**: `Roboto Condensed` cargada desde recursos con íconos vectoriales 2D en `Graphics2D` para evitar glifos faltantes entre sistemas operativos.
- **Utilidades compartidas** (`com.saludvital.util`): `FormatUtil`, `ValidationUtil`, `PricingUtil`, `JdbcUtil` y `ResourceManager`.
