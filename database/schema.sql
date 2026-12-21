-- Esquema relacional en 3FN para el sistema SaludVital (PostgreSQL - SQL basico)

CREATE TABLE aseguradora (
    id SERIAL PRIMARY KEY,
    codigo VARCHAR(30) NOT NULL UNIQUE,
    nombre VARCHAR(120) NOT NULL UNIQUE,
    porcentaje_copago NUMERIC(5,2) NOT NULL DEFAULT 0 CHECK (porcentaje_copago >= 0 AND porcentaje_copago <= 100),
    activo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE empresa_convenio (
    id SERIAL PRIMARY KEY,
    razon_social VARCHAR(150) NOT NULL,
    nit VARCHAR(40) NOT NULL UNIQUE,
    contacto VARCHAR(150),
    porcentaje_descuento NUMERIC(5,2) NOT NULL DEFAULT 0 CHECK (porcentaje_descuento >= 0 AND porcentaje_descuento <= 100),
    vigente_desde DATE,
    vigente_hasta DATE,
    beneficios TEXT,
    activo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE tipo_consulta (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    costo_base NUMERIC(12,2) NOT NULL CHECK (costo_base >= 0),
    duracion_minutos INTEGER NOT NULL DEFAULT 30 CHECK (duracion_minutos > 0),
    descripcion TEXT,
    activo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE especialidad (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    descripcion TEXT,
    tipo_consulta_defecto_id INTEGER NOT NULL REFERENCES tipo_consulta(id),
    activo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE servicio (
    id SERIAL PRIMARY KEY,
    codigo VARCHAR(30) NOT NULL UNIQUE,
    nombre VARCHAR(150) NOT NULL UNIQUE,
    categoria VARCHAR(80),
    costo_unitario NUMERIC(12,2) NOT NULL CHECK (costo_unitario >= 0),
    descripcion TEXT,
    activo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE medicamento (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    concentracion VARCHAR(60) NOT NULL,
    presentacion VARCHAR(60) NOT NULL,
    via_administracion VARCHAR(60) NOT NULL,
    descripcion TEXT,
    precio_unitario NUMERIC(12,2) NOT NULL CHECK (precio_unitario >= 0),
    activo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE paciente (
    id SERIAL PRIMARY KEY,
    tipo_documento VARCHAR(20) NOT NULL,
    numero_documento VARCHAR(40) NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    correo VARCHAR(150),
    telefono VARCHAR(40),
    fecha_nacimiento DATE,
    direccion VARCHAR(200),
    categoria VARCHAR(30) NOT NULL CHECK (categoria IN ('AFILIADO', 'PARTICULAR', 'CONVENIO_EMPRESARIAL')),
    numero_historia_clinica VARCHAR(40) UNIQUE,
    codeudor_paciente_id INTEGER REFERENCES paciente(id),
    deuda_actual NUMERIC(12,2) NOT NULL DEFAULT 0 CHECK (deuda_actual >= 0),
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    UNIQUE (tipo_documento, numero_documento)
);

CREATE TABLE empleado (
    id SERIAL PRIMARY KEY,
    tipo_documento VARCHAR(20) NOT NULL,
    numero_documento VARCHAR(40) NOT NULL UNIQUE,
    nombre VARCHAR(150) NOT NULL,
    correo VARCHAR(150),
    telefono VARCHAR(40),
    usuario VARCHAR(80) NOT NULL UNIQUE,
    contrasena VARCHAR(120) NOT NULL,
    rol VARCHAR(30) NOT NULL CHECK (rol IN ('ADMINISTRADOR', 'RECEPCIONISTA', 'MEDICO', 'DIRECTOR')),
    supervisor_id INTEGER REFERENCES empleado(id),
    departamento VARCHAR(100),
    fecha_ingreso DATE,
    tarjeta_profesional VARCHAR(60),
    turno_laboral VARCHAR(40),
    activo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE paciente_afiliado (
    paciente_id INTEGER PRIMARY KEY REFERENCES paciente(id),
    aseguradora_id INTEGER NOT NULL REFERENCES aseguradora(id),
    tipo_afiliacion VARCHAR(40) NOT NULL DEFAULT 'Cotizante',
    estado_afiliacion VARCHAR(40) NOT NULL DEFAULT 'Activo'
);

CREATE TABLE paciente_convenio (
    paciente_id INTEGER PRIMARY KEY REFERENCES paciente(id),
    empresa_convenio_id INTEGER NOT NULL REFERENCES empresa_convenio(id),
    codigo_empleado VARCHAR(60)
);

CREATE TABLE medico (
    id SERIAL PRIMARY KEY,
    empleado_id INTEGER UNIQUE REFERENCES empleado(id),
    tipo_documento VARCHAR(20) NOT NULL,
    numero_documento VARCHAR(40) NOT NULL UNIQUE,
    nombre VARCHAR(150) NOT NULL,
    correo VARCHAR(150),
    telefono VARCHAR(40),
    especialidad_id INTEGER NOT NULL REFERENCES especialidad(id),
    tarjeta_profesional VARCHAR(60) NOT NULL,
    consultorio VARCHAR(80) NOT NULL,
    disponible BOOLEAN NOT NULL DEFAULT TRUE,
    activo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE cita (
    id SERIAL PRIMARY KEY,
    numero_turno VARCHAR(30) NOT NULL UNIQUE,
    paciente_id INTEGER NOT NULL REFERENCES paciente(id),
    medico_id INTEGER NOT NULL REFERENCES medico(id),
    especialidad_id INTEGER NOT NULL REFERENCES especialidad(id),
    tipo_consulta_id INTEGER NOT NULL REFERENCES tipo_consulta(id),
    fecha DATE NOT NULL,
    hora_inicio TIME NOT NULL,
    hora_fin TIME NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'PROGRAMADA' CHECK (estado IN ('PROGRAMADA', 'EN_ESPERA', 'EN_CURSO', 'FINALIZADA', 'CANCELADA')),
    sin_cita BOOLEAN NOT NULL DEFAULT FALSE,
    costo_base NUMERIC(12,2) NOT NULL DEFAULT 0 CHECK (costo_base >= 0),
    monto_descuento NUMERIC(12,2) NOT NULL DEFAULT 0 CHECK (monto_descuento >= 0),
    costo_total_consulta NUMERIC(12,2) NOT NULL DEFAULT 0 CHECK (costo_total_consulta >= 0),
    notas TEXT,
    evaluacion_clinica TEXT,
    hora_llegada TIMESTAMP
);

CREATE TABLE cita_servicio (
    id SERIAL PRIMARY KEY,
    cita_id INTEGER NOT NULL REFERENCES cita(id),
    paciente_id INTEGER NOT NULL REFERENCES paciente(id),
    servicio_id INTEGER NOT NULL REFERENCES servicio(id),
    cantidad INTEGER NOT NULL DEFAULT 1 CHECK (cantidad >= 1),
    costo_unitario NUMERIC(12,2) NOT NULL CHECK (costo_unitario >= 0),
    subtotal NUMERIC(12,2) NOT NULL CHECK (subtotal >= 0),
    fecha_cargo TIMESTAMP NOT NULL,
    notas TEXT
);

CREATE TABLE receta_medicamento (
    id SERIAL PRIMARY KEY,
    cita_id INTEGER NOT NULL REFERENCES cita(id),
    medicamento_id INTEGER NOT NULL REFERENCES medicamento(id),
    cantidad INTEGER NOT NULL DEFAULT 1 CHECK (cantidad >= 1),
    precio_unitario NUMERIC(12,2) NOT NULL DEFAULT 0 CHECK (precio_unitario >= 0),
    dosis VARCHAR(100) NOT NULL,
    frecuencia VARCHAR(100) NOT NULL,
    duracion VARCHAR(100) NOT NULL,
    indicaciones TEXT
);

CREATE TABLE factura (
    id SERIAL PRIMARY KEY,
    numero_factura VARCHAR(40) NOT NULL UNIQUE,
    cita_id INTEGER NOT NULL UNIQUE REFERENCES cita(id),
    paciente_id INTEGER NOT NULL REFERENCES paciente(id),
    fecha_emision TIMESTAMP NOT NULL,
    costo_consulta NUMERIC(12,2) NOT NULL DEFAULT 0 CHECK (costo_consulta >= 0),
    subtotal_servicios NUMERIC(12,2) NOT NULL DEFAULT 0 CHECK (subtotal_servicios >= 0),
    subtotal_medicamentos NUMERIC(12,2) NOT NULL DEFAULT 0 CHECK (subtotal_medicamentos >= 0),
    monto_descuento NUMERIC(12,2) NOT NULL DEFAULT 0 CHECK (monto_descuento >= 0),
    monto_total NUMERIC(12,2) NOT NULL DEFAULT 0 CHECK (monto_total >= 0),
    monto_pagado NUMERIC(12,2) NOT NULL DEFAULT 0 CHECK (monto_pagado >= 0),
    saldo_pendiente NUMERIC(12,2) NOT NULL DEFAULT 0 CHECK (saldo_pendiente >= 0),
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE' CHECK (estado IN ('PENDIENTE', 'PARCIAL', 'PAGADA', 'ANULADA')),
    metodo_pago VARCHAR(50)
);

CREATE TABLE pago (
    id SERIAL PRIMARY KEY,
    factura_id INTEGER NOT NULL REFERENCES factura(id),
    empleado_id INTEGER REFERENCES empleado(id),
    fecha_pago TIMESTAMP NOT NULL,
    monto NUMERIC(12,2) NOT NULL CHECK (monto > 0),
    metodo_pago VARCHAR(50) NOT NULL,
    referencia VARCHAR(100),
    registrado_por VARCHAR(120)
);
