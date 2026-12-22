
-- 1. AUTENTICACION DE USUARIO (JdbcUserDAO.authenticate)
-- En Java usa PreparedStatement: WHERE (usuario = ? OR correo = ?) AND contrasena = ? AND activo = TRUE
SELECT id, tipo_documento, numero_documento, nombre, correo, telefono,
       usuario, rol, supervisor_id, departamento, fecha_ingreso,
       tarjeta_profesional, turno_laboral, activo
FROM empleado
WHERE (usuario = 'camila.rios' OR correo = 'camila.rios')
  AND contrasena = '1234'
  AND activo = TRUE;

-- Variante: probar inicio de sesion como medico o administrador
-- WHERE (usuario = 'gerardo.ordonez' OR correo = 'gerardo.ordonez') AND contrasena = '1234' AND activo = TRUE;
-- WHERE (usuario = 'admin' OR correo = 'admin') AND contrasena = 'admin123' AND activo = TRUE;

-- 2. CONSULTA DE PACIENTE Y SU SUBTIPO (JdbcPatientDAO.findByDocument)
-- Paso 1: tabla padre paciente
SELECT id, tipo_documento, numero_documento, nombre, correo, telefono,
       fecha_nacimiento, direccion, categoria, numero_historia_clinica,
       codeudor_paciente_id, deuda_actual, activo
FROM paciente
WHERE numero_documento = '12345678';

-- Paso 2A: variante si categoria = 'CONVENIO_EMPRESARIAL'
SELECT pc.paciente_id, pc.empresa_convenio_id, pc.codigo_empleado,
       ec.razon_social, ec.porcentaje_descuento, ec.vigente_hasta
FROM paciente_convenio pc
INNER JOIN empresa_convenio ec ON pc.empresa_convenio_id = ec.id
WHERE pc.paciente_id = 1;

-- Paso 2B: variante si categoria = 'AFILIADO' (ejemplo Jorge Ramirez, id = 2)
SELECT pa.paciente_id, pa.aseguradora_id, pa.tipo_afiliacion, pa.estado_afiliacion,
       a.codigo, a.nombre AS aseguradora_nombre, a.porcentaje_copago
FROM paciente_afiliado pa
INNER JOIN aseguradora a ON pa.aseguradora_id = a.id
WHERE pa.paciente_id = 2;

-- 3. LISTADO DE MEDICOS DISPONIBLES POR ESPECIALIDAD (JdbcDoctorDAO)
SELECT m.id, m.numero_documento, m.nombre, e.nombre AS especialidad,
       m.tarjeta_profesional, m.consultorio, m.disponible
FROM medico m
INNER JOIN especialidad e ON m.especialidad_id = e.id
WHERE m.activo = TRUE
  AND m.disponible = TRUE
  AND e.nombre = 'Cardiología'
ORDER BY m.nombre;

-- Variante: validar que un medico NO tenga choque de horario en fecha/hora (NOT EXISTS)
SELECT m.id, m.nombre, m.consultorio
FROM medico m
INNER JOIN especialidad e ON m.especialidad_id = e.id
WHERE e.nombre = 'Cardiología'
  AND m.activo = TRUE
  AND m.disponible = TRUE
  AND NOT EXISTS (
      SELECT 1
      FROM cita c
      WHERE c.medico_id = m.id
        AND c.fecha = '2026-12-22'
        AND c.hora_inicio = '08:00:00'
        AND c.estado IN ('PROGRAMADA', 'EN_ESPERA', 'EN_CURSO')
  )
ORDER BY m.nombre;

-- 4. CATALOGOS Y TARIFAS VIGENTES (JdbcCatalogDAO, JdbcServiceDAO, JdbcMedicationDAO)
SELECT e.nombre AS especialidad, tc.nombre AS tipo_consulta_defecto,
       tc.costo_base, tc.duracion_minutos
FROM especialidad e
INNER JOIN tipo_consulta tc ON e.tipo_consulta_defecto_id = tc.id
WHERE e.activo = TRUE
ORDER BY e.nombre;

SELECT codigo, nombre, categoria, costo_unitario, activo
FROM servicio
ORDER BY categoria, nombre;

SELECT nombre, concentracion, presentacion, via_administracion, precio_unitario, activo
FROM medicamento
ORDER BY nombre;

-- 5. HISTORIAL DE CITAS POR PACIENTE (JdbcReportDAO.getPatientAppointmentsReport)
SELECT c.id, c.numero_turno, p.tipo_documento, p.numero_documento,
       p.nombre AS paciente, e.nombre AS especialidad,
       tc.nombre AS tipo_consulta, m.nombre AS medico,
       c.fecha, c.hora_inicio, c.estado, c.costo_base,
       c.monto_descuento, c.costo_total_consulta
FROM cita c
INNER JOIN paciente p ON c.paciente_id = p.id
INNER JOIN medico m ON c.medico_id = m.id
INNER JOIN especialidad e ON c.especialidad_id = e.id
INNER JOIN tipo_consulta tc ON c.tipo_consulta_id = tc.id
WHERE p.numero_documento ILIKE '%98765432%'
ORDER BY c.fecha DESC, c.hora_inicio DESC;

-- Variante: filtrar ademas por rango de fechas y especialidad
-- AND c.fecha BETWEEN '2026-11-01' AND '2026-12-31'
-- AND e.nombre = 'Medicina General'

-- 6. AGENDA DE UN MEDICO EN UNA FECHA (DoctorController / JdbcAppointmentDAO)
SELECT c.numero_turno, c.fecha, c.hora_inicio, p.numero_documento,
       p.nombre AS paciente, tc.nombre AS tipo_consulta, c.estado, c.sin_cita
FROM cita c
INNER JOIN paciente p ON c.paciente_id = p.id
INNER JOIN tipo_consulta tc ON c.tipo_consulta_id = tc.id
WHERE c.medico_id = 1
  AND c.fecha = '2026-12-21'
ORDER BY c.hora_inicio ASC;

-- Variante: filtrar solo citas pendientes de atender o en curso
-- AND c.estado IN ('EN_ESPERA', 'EN_CURSO')

-- 7. SERVICIOS ADICIONALES Y MEDICAMENTOS RECETADOS DE UNA CITA
SELECT c.numero_turno, s.codigo, s.nombre AS servicio,
       cs.cantidad, cs.costo_unitario, cs.subtotal, cs.fecha_cargo
FROM cita_servicio cs
INNER JOIN cita c ON cs.cita_id = c.id
INNER JOIN servicio s ON cs.servicio_id = s.id
WHERE cs.cita_id = 390
ORDER BY cs.fecha_cargo;

SELECT c.numero_turno, med.nombre, med.concentracion, med.presentacion,
       rm.cantidad, rm.precio_unitario, rm.dosis, rm.frecuencia, rm.duracion
FROM receta_medicamento rm
INNER JOIN cita c ON rm.cita_id = c.id
INNER JOIN medicamento med ON rm.medicamento_id = med.id
WHERE rm.cita_id = 390;

-- 8. FACTURAS ACTIVAS / CON SALDO PENDIENTE (BillingController / JdbcInvoiceDAO)
SELECT f.numero_factura, f.fecha_emision, p.numero_documento,
       p.nombre AS paciente, f.costo_consulta, f.monto_descuento,
       f.subtotal_servicios, f.subtotal_medicamentos,
       f.monto_total, f.monto_pagado, f.saldo_pendiente, f.estado
FROM factura f
INNER JOIN paciente p ON f.paciente_id = p.id
WHERE f.estado IN ('PENDIENTE', 'PARCIAL')
ORDER BY f.fecha_emision DESC;

-- Variante: buscar una factura especifica por codigo
-- WHERE f.numero_factura = 'FV-2026-0335'

-- 9. INGRESOS MENSUALES POR SERVICIOS ADICIONALES (REPORTE 2 — NOVIEMBRE 2026)
SELECT s.nombre AS servicio, s.categoria,
       SUM(cs.cantidad) AS total_cantidad,
       SUM(cs.subtotal) AS total_ingresos
FROM cita_servicio cs
INNER JOIN servicio s ON cs.servicio_id = s.id
WHERE cs.fecha_cargo BETWEEN '2026-11-01 00:00:00' AND '2026-11-30 23:59:59'
GROUP BY s.nombre, s.categoria
ORDER BY total_ingresos DESC;

-- Variante: total consolidado unico del mes (JdbcReportDAO.getMonthlyAdditionalServicesIncome)
SELECT SUM(subtotal) AS ingreso_total_servicios_nov_2026
FROM cita_servicio
WHERE fecha_cargo BETWEEN '2026-11-01 00:00:00' AND '2026-11-30 23:59:59';

-- 10. CARTERA Y DEUDAS PENDIENTES (REPORTE 3 — ReportsController)
SELECT p.tipo_documento, p.numero_documento, p.nombre AS paciente,
       p.categoria, COUNT(f.id) AS facturas_pendientes,
       SUM(f.saldo_pendiente) AS saldo_total_adeudado
FROM factura f
INNER JOIN paciente p ON f.paciente_id = p.id
WHERE f.estado IN ('PENDIENTE', 'PARCIAL')
  AND f.saldo_pendiente > 0
GROUP BY p.tipo_documento, p.numero_documento, p.nombre, p.categoria
ORDER BY saldo_total_adeudado DESC;

-- Variante: buscar deuda de una cedula especifica
-- AND p.numero_documento = '98765432'

-- 11. FACTURACION Y RECAUDOS POR METODO DE PAGO (REPORTE 4 — NOVIEMBRE 2026)
SELECT pg.metodo_pago, COUNT(pg.id) AS cantidad_pagos,
       SUM(pg.monto) AS total_recaudado
FROM pago pg
WHERE pg.fecha_pago BETWEEN '2026-11-01 00:00:00' AND '2026-11-30 23:59:59'
GROUP BY pg.metodo_pago
ORDER BY total_recaudado DESC;

-- Variante: facturado, recaudado y pendiente por categoria de paciente en noviembre 2026
SELECT p.categoria, COUNT(f.id) AS total_facturas,
       SUM(f.monto_total) AS total_facturado,
       SUM(f.monto_pagado) AS total_recaudado,
       SUM(f.saldo_pendiente) AS saldo_pendiente
FROM factura f
INNER JOIN paciente p ON f.paciente_id = p.id
WHERE f.fecha_emision BETWEEN '2026-11-01 00:00:00' AND '2026-11-30 23:59:59'
GROUP BY p.categoria
ORDER BY total_facturado DESC;

-- 12. DEMANDA POR ESPECIALIDAD Y SERVICIOS MAS SOLICITADOS (REPORTE 5)
SELECT e.nombre AS especialidad, COUNT(c.id) AS total_citas
FROM cita c
INNER JOIN especialidad e ON c.especialidad_id = e.id
GROUP BY e.nombre
ORDER BY total_citas DESC;

SELECT s.nombre AS servicio, SUM(cs.cantidad) AS veces_solicitado,
       SUM(cs.subtotal) AS ingreso_acumulado
FROM cita_servicio cs
INNER JOIN servicio s ON cs.servicio_id = s.id
GROUP BY s.nombre
ORDER BY veces_solicitado DESC;

-- 13. CONTEO DE CITAS POR ESTADO PARA TASA DE CANCELACION (JdbcReportDAO.getCancellationRate)
-- El porcentaje final se calcula en Java: (canceladas * 100.0) / total
SELECT estado, COUNT(*) AS cantidad_citas
FROM cita
GROUP BY estado
ORDER BY cantidad_citas DESC;

-- 14. CONSUMO DE MEDICAMENTOS RECETADOS (REPORTE 6 — NOVIEMBRE 2026)
SELECT med.nombre, med.concentracion, med.presentacion,
       COUNT(rm.id) AS recetas, SUM(rm.cantidad) AS unidades_totales
FROM receta_medicamento rm
INNER JOIN cita c ON rm.cita_id = c.id
INNER JOIN medicamento med ON rm.medicamento_id = med.id
WHERE c.fecha BETWEEN '2026-11-01' AND '2026-11-30'
GROUP BY med.nombre, med.concentracion, med.presentacion
ORDER BY unidades_totales DESC;
