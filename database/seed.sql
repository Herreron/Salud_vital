-- Datos iniciales de prueba para SaludVital (SQL basico sin columnas SERIAL)

-- 1. Aseguradoras (IDs 1, 2, 3)
INSERT INTO aseguradora (codigo, nombre, porcentaje_copago, activo)
VALUES ('SURA', 'EPS Sura', 15.00, TRUE);

INSERT INTO aseguradora (codigo, nombre, porcentaje_copago, activo)
VALUES ('NEPS', 'Nueva EPS', 15.00, TRUE);

INSERT INTO aseguradora (codigo, nombre, porcentaje_copago, activo)
VALUES ('SAN', 'Sanitas EPS', 20.00, TRUE);

-- 2. Empresas de convenio (IDs 1, 2, 3)
INSERT INTO empresa_convenio (razon_social, nit, contacto, porcentaje_descuento, vigente_desde, vigente_hasta, beneficios, activo)
VALUES ('TechValle S.A.S', '900456123-1', 'rrhh@techvalle.com', 20.00, CURRENT_DATE - 180, CURRENT_DATE + 365, 'Descuento en consultas generales y laboratorio basico', TRUE);

INSERT INTO empresa_convenio (razon_social, nit, contacto, porcentaje_descuento, vigente_desde, vigente_hasta, beneficios, activo)
VALUES ('Cooperativa Agraria del Valle', '891300455-2', 'bienestar@coopagraria.com', 15.00, CURRENT_DATE - 90, CURRENT_DATE + 270, 'Atencion prioritaria para empleados y familias', TRUE);

INSERT INTO empresa_convenio (razon_social, nit, contacto, porcentaje_descuento, vigente_desde, vigente_hasta, beneficios, activo)
VALUES ('Banco del Pacífico', '860098712-4', 'salud@bancopacifico.com', 25.00, CURRENT_DATE - 120, CURRENT_DATE + 180, 'Cobertura empresarial preferencial en todas las especialidades', TRUE);

-- 3. Tipos de consulta (IDs 1, 2, 3, 4)
INSERT INTO tipo_consulta (nombre, costo_base, duracion_minutos, descripcion, activo)
VALUES ('Consulta General', 45000.00, 30, 'Valoracion medica general integral', TRUE);

INSERT INTO tipo_consulta (nombre, costo_base, duracion_minutos, descripcion, activo)
VALUES ('Consulta Especializada', 95000.00, 30, 'Atencion con medico especialista', TRUE);

INSERT INTO tipo_consulta (nombre, costo_base, duracion_minutos, descripcion, activo)
VALUES ('Consulta Odontológica', 70000.00, 30, 'Revision y diagnostico odontologico', TRUE);

INSERT INTO tipo_consulta (nombre, costo_base, duracion_minutos, descripcion, activo)
VALUES ('Urgencias', 120000.00, 30, 'Atencion prioritaria por urgencia medica', TRUE);

-- 4. Especialidades (IDs 1, 2, 3, 4, 5)
INSERT INTO especialidad (nombre, descripcion, tipo_consulta_defecto_id, activo)
VALUES ('Medicina General', 'Atencion primaria y control preventivo', 1, TRUE);

INSERT INTO especialidad (nombre, descripcion, tipo_consulta_defecto_id, activo)
VALUES ('Cardiología', 'Diagnostico y seguimiento cardiovascular', 2, TRUE);

INSERT INTO especialidad (nombre, descripcion, tipo_consulta_defecto_id, activo)
VALUES ('Odontología', 'Salud oral, prevencion y rehabilitacion', 3, TRUE);

INSERT INTO especialidad (nombre, descripcion, tipo_consulta_defecto_id, activo)
VALUES ('Pediatría', 'Control de crecimiento y atencion infantil', 2, TRUE);

INSERT INTO especialidad (nombre, descripcion, tipo_consulta_defecto_id, activo)
VALUES ('Medicina Interna', 'Manejo integral de patologias del adulto', 2, TRUE);

-- 5. Servicios adicionales (IDs 1 a 6)
INSERT INTO servicio (codigo, nombre, categoria, costo_unitario, descripcion, activo)
VALUES ('LAB-001', 'Hemograma completo', 'Laboratorio', 35000.00, 'Analisis sanguineo automatizado', TRUE);

INSERT INTO servicio (codigo, nombre, categoria, costo_unitario, descripcion, activo)
VALUES ('CAR-001', 'Electrocardiograma', 'Cardiologia', 55000.00, 'Registro electrico de la actividad cardiaca', TRUE);

INSERT INTO servicio (codigo, nombre, categoria, costo_unitario, descripcion, activo)
VALUES ('IMG-001', 'Radiografía de tórax', 'Imagenologia', 65000.00, 'Estudio radiologico anteroposterior', TRUE);

INSERT INTO servicio (codigo, nombre, categoria, costo_unitario, descripcion, activo)
VALUES ('LAB-002', 'Perfil lipídico', 'Laboratorio', 48000.00, 'Colesterol total, HDL, LDL y trigliceridos', TRUE);

INSERT INTO servicio (codigo, nombre, categoria, costo_unitario, descripcion, activo)
VALUES ('ODO-001', 'Limpieza dental y profilaxis', 'Odontologia', 61000.00, 'Remocion de placa y pulido dental', TRUE);

INSERT INTO servicio (codigo, nombre, categoria, costo_unitario, descripcion, activo)
VALUES ('URG-001', 'Curación y sutura menor', 'Urgencias', 85000.00, 'Atencion ambulatoria de heridas menores', TRUE);

-- 6. Medicamentos (IDs 1 a 8)
INSERT INTO medicamento (nombre, concentracion, presentacion, via_administracion, descripcion, precio_unitario, activo)
VALUES ('Ibuprofeno', '400 mg', 'Tableta', 'Oral', 'Analgesico y antiinflamatorio no esteroideo', 1200.00, TRUE);

INSERT INTO medicamento (nombre, concentracion, presentacion, via_administracion, descripcion, precio_unitario, activo)
VALUES ('Acetaminofén', '500 mg', 'Tableta', 'Oral', 'Analgesico y antipiretico de uso general', 800.00, TRUE);

INSERT INTO medicamento (nombre, concentracion, presentacion, via_administracion, descripcion, precio_unitario, activo)
VALUES ('Amoxicilina', '500 mg', 'Cápsula', 'Oral', 'Antibiotico de amplio espectro', 2500.00, TRUE);

INSERT INTO medicamento (nombre, concentracion, presentacion, via_administracion, descripcion, precio_unitario, activo)
VALUES ('Losartán', '50 mg', 'Tableta', 'Oral', 'Antihipertensivo para control arterial', 1800.00, TRUE);

INSERT INTO medicamento (nombre, concentracion, presentacion, via_administracion, descripcion, precio_unitario, activo)
VALUES ('Omeprazol', '20 mg', 'Cápsula', 'Oral', 'Inhibidor de la bomba de protones', 1500.00, TRUE);

INSERT INTO medicamento (nombre, concentracion, presentacion, via_administracion, descripcion, precio_unitario, activo)
VALUES ('Loratadina', '10 mg', 'Tableta', 'Oral', 'Antihistaminico para alergias', 1100.00, TRUE);

INSERT INTO medicamento (nombre, concentracion, presentacion, via_administracion, descripcion, precio_unitario, activo)
VALUES ('Salbutamol', '100 mcg', 'Inhalador', 'Inhalatoria', 'Broncodilatador de accion rapida', 18500.00, TRUE);

INSERT INTO medicamento (nombre, concentracion, presentacion, via_administracion, descripcion, precio_unitario, activo)
VALUES ('Diclofenaco', '75 mg/3 ml', 'Ampolla', 'Intramuscular', 'Antiinflamatorio inyectable', 4500.00, TRUE);

-- 7. Empleados (IDs 1 a 7)
INSERT INTO empleado (tipo_documento, numero_documento, nombre, correo, telefono, usuario, contrasena, rol, supervisor_id, departamento, fecha_ingreso, tarjeta_profesional, turno_laboral, activo)
VALUES ('CC', '109001001', 'Dra. Patricia Vega', 'admin@saludvital.com', '3101001001', 'admin', 'admin123', 'ADMINISTRADOR', NULL, 'Direccion General', '2020-02-01', NULL, 'Tiempo completo', TRUE);

INSERT INTO empleado (tipo_documento, numero_documento, nombre, correo, telefono, usuario, contrasena, rol, supervisor_id, departamento, fecha_ingreso, tarjeta_profesional, turno_laboral, activo)
VALUES ('CC', '109001002', 'Camila Ríos', 'camila.rios@saludvital.com', '3102002002', 'camila.rios', '1234', 'RECEPCIONISTA', 1, 'Recepcion', '2022-05-10', NULL, 'Mañana', TRUE);

INSERT INTO empleado (tipo_documento, numero_documento, nombre, correo, telefono, usuario, contrasena, rol, supervisor_id, departamento, fecha_ingreso, tarjeta_profesional, turno_laboral, activo)
VALUES ('CC', '109001003', 'Mateo Castro', 'mateo.castro@saludvital.com', '3103003003', 'mateo.castro', '1234', 'RECEPCIONISTA', 1, 'Recepcion', '2023-03-15', NULL, 'Tarde', TRUE);

INSERT INTO empleado (tipo_documento, numero_documento, nombre, correo, telefono, usuario, contrasena, rol, supervisor_id, departamento, fecha_ingreso, tarjeta_profesional, turno_laboral, activo)
VALUES ('CC', '16700101', 'Dr. Gerardo Ordóñez', 'g.ordonez@saludvital.com', '3104001001', 'gerardo.ordonez', '1234', 'MEDICO', 1, 'Medicina General', '2021-08-20', 'RM-10421', 'Tiempo completo', TRUE);

INSERT INTO empleado (tipo_documento, numero_documento, nombre, correo, telefono, usuario, contrasena, rol, supervisor_id, departamento, fecha_ingreso, tarjeta_profesional, turno_laboral, activo)
VALUES ('CC', '66700102', 'Dra. Elena Manrique', 'e.manrique@saludvital.com', '3104001002', 'elena.manrique', '1234', 'MEDICO', 1, 'Medicina General', '2022-01-12', 'RM-10538', 'Tiempo completo', TRUE);

INSERT INTO empleado (tipo_documento, numero_documento, nombre, correo, telefono, usuario, contrasena, rol, supervisor_id, departamento, fecha_ingreso, tarjeta_profesional, turno_laboral, activo)
VALUES ('CC', '16700103', 'Dr. Carlos Méndez', 'c.mendez@saludvital.com', '3104001003', 'carlos.mendez', '1234', 'MEDICO', 1, 'Cardiologia', '2021-04-05', 'RM-10614', 'Tiempo completo', TRUE);

INSERT INTO empleado (tipo_documento, numero_documento, nombre, correo, telefono, usuario, contrasena, rol, supervisor_id, departamento, fecha_ingreso, tarjeta_profesional, turno_laboral, activo)
VALUES ('CC', '66700104', 'Dra. Sofía Navarro', 's.navarro@saludvital.com', '3104001004', 'sofia.navarro', '1234', 'MEDICO', 1, 'Odontologia', '2023-01-20', 'RM-10702', 'Tiempo completo', TRUE);

-- 8. Medicos (IDs 1 a 4)
INSERT INTO medico (empleado_id, tipo_documento, numero_documento, nombre, correo, telefono, especialidad_id, tarjeta_profesional, consultorio, disponible, activo)
VALUES (4, 'CC', '16700101', 'Dr. Gerardo Ordóñez', 'g.ordonez@saludvital.com', '3104001001', 1, 'RM-10421', 'Consultorio 101', TRUE, TRUE);

INSERT INTO medico (empleado_id, tipo_documento, numero_documento, nombre, correo, telefono, especialidad_id, tarjeta_profesional, consultorio, disponible, activo)
VALUES (5, 'CC', '66700102', 'Dra. Elena Manrique', 'e.manrique@saludvital.com', '3104001002', 1, 'RM-10538', 'Consultorio 102', TRUE, TRUE);

INSERT INTO medico (empleado_id, tipo_documento, numero_documento, nombre, correo, telefono, especialidad_id, tarjeta_profesional, consultorio, disponible, activo)
VALUES (6, 'CC', '16700103', 'Dr. Carlos Méndez', 'c.mendez@saludvital.com', '3104001003', 2, 'RM-10614', 'Consultorio 201', TRUE, TRUE);

INSERT INTO medico (empleado_id, tipo_documento, numero_documento, nombre, correo, telefono, especialidad_id, tarjeta_profesional, consultorio, disponible, activo)
VALUES (7, 'CC', '66700104', 'Dra. Sofía Navarro', 's.navarro@saludvital.com', '3104001004', 3, 'RM-10702', 'Consultorio 301', TRUE, TRUE);

-- 9. Pacientes (IDs 1 a 5)
INSERT INTO paciente (tipo_documento, numero_documento, nombre, correo, telefono, fecha_nacimiento, direccion, categoria, numero_historia_clinica, codeudor_paciente_id, deuda_actual, activo)
VALUES ('CC', '12345678', 'Maria Fernanda Lopez Benitez', 'marfer@gmail.com', '555555', '1994-07-18', 'Calle 25 # 14-30, Tuluá', 'CONVENIO_EMPRESARIAL', 'HC-2026-0001', NULL, 210000.00, TRUE);

INSERT INTO paciente (tipo_documento, numero_documento, nombre, correo, telefono, fecha_nacimiento, direccion, categoria, numero_historia_clinica, codeudor_paciente_id, deuda_actual, activo)
VALUES ('CC', '98765432', 'Jorge Alejandro Ramirez', 'jorge.ramirez@correo.com', '3125551020', '1985-03-22', 'Carrera 30 # 18-09, Tuluá', 'AFILIADO', 'HC-2026-0002', NULL, 71750.00, TRUE);

INSERT INTO paciente (tipo_documento, numero_documento, nombre, correo, telefono, fecha_nacimiento, direccion, categoria, numero_historia_clinica, codeudor_paciente_id, deuda_actual, activo)
VALUES ('CC', '1113456789', 'Laura Catalina Gomez', 'laura.gomez@correo.com', '3158882233', '1998-11-05', 'Avenida Cali # 40-12, Tuluá', 'PARTICULAR', 'HC-2026-0003', NULL, 35000.00, TRUE);

INSERT INTO paciente (tipo_documento, numero_documento, nombre, correo, telefono, fecha_nacimiento, direccion, categoria, numero_historia_clinica, codeudor_paciente_id, deuda_actual, activo)
VALUES ('TI', '1098765432', 'Samuel Esteban Morales', 'acudiente.morales@correo.com', '3187774455', '2014-09-10', 'Calle 12 # 8-45, Tuluá', 'AFILIADO', 'HC-2026-0004', 2, 0.00, TRUE);

INSERT INTO paciente (tipo_documento, numero_documento, nombre, correo, telefono, fecha_nacimiento, direccion, categoria, numero_historia_clinica, codeudor_paciente_id, deuda_actual, activo)
VALUES ('CE', '789456', 'Ana Sofia Herrera', 'ana.herrera@correo.com', '3206667788', '1990-01-28', 'Carrera 22 # 27-50, Tuluá', 'CONVENIO_EMPRESARIAL', 'HC-2026-0005', NULL, 0.00, TRUE);

-- 10. Tablas hijas de paciente
INSERT INTO paciente_convenio (paciente_id, empresa_convenio_id, codigo_empleado)
VALUES (1, 1, 'TV-4021');

INSERT INTO paciente_convenio (paciente_id, empresa_convenio_id, codigo_empleado)
VALUES (5, 3, 'BP-0912');

INSERT INTO paciente_afiliado (paciente_id, aseguradora_id, tipo_afiliacion, estado_afiliacion)
VALUES (2, 1, 'Cotizante', 'Activo');

INSERT INTO paciente_afiliado (paciente_id, aseguradora_id, tipo_afiliacion, estado_afiliacion)
VALUES (4, 2, 'Beneficiario', 'Activo');

-- 11. Citas (IDs 1 a 11) cubriendo PROGRAMADA, EN_ESPERA, EN_CURSO, FINALIZADA y CANCELADA
INSERT INTO cita (numero_turno, paciente_id, medico_id, especialidad_id, tipo_consulta_id, fecha, hora_inicio, hora_fin, estado, sin_cita, costo_base, monto_descuento, costo_total_consulta, notas, evaluacion_clinica, hora_llegada)
VALUES ('C-101', 1, 1, 1, 1, CURRENT_DATE + 1, '15:00:00', '15:30:00', 'PROGRAMADA', FALSE, 45000.00, 9000.00, 36000.00, 'Control anual de medicina general', NULL, NULL);

INSERT INTO cita (numero_turno, paciente_id, medico_id, especialidad_id, tipo_consulta_id, fecha, hora_inicio, hora_fin, estado, sin_cita, costo_base, monto_descuento, costo_total_consulta, notas, evaluacion_clinica, hora_llegada)
VALUES ('C-102', 1, 2, 1, 1, CURRENT_DATE + 2, '15:30:00', '16:00:00', 'PROGRAMADA', FALSE, 45000.00, 9000.00, 36000.00, 'Revision de examenes de laboratorio', NULL, NULL);

INSERT INTO cita (numero_turno, paciente_id, medico_id, especialidad_id, tipo_consulta_id, fecha, hora_inicio, hora_fin, estado, sin_cita, costo_base, monto_descuento, costo_total_consulta, notas, evaluacion_clinica, hora_llegada)
VALUES ('C-103', 1, 4, 3, 3, CURRENT_DATE + 3, '10:00:00', '10:30:00', 'PROGRAMADA', FALSE, 70000.00, 14000.00, 56000.00, 'Valoracion odontologica preventiva', NULL, NULL);

INSERT INTO cita (numero_turno, paciente_id, medico_id, especialidad_id, tipo_consulta_id, fecha, hora_inicio, hora_fin, estado, sin_cita, costo_base, monto_descuento, costo_total_consulta, notas, evaluacion_clinica, hora_llegada)
VALUES ('C-104', 1, 1, 1, 1, CURRENT_DATE, '16:00:00', '16:30:00', 'PROGRAMADA', FALSE, 45000.00, 9000.00, 36000.00, 'Cita del dia para control', NULL, NULL);

INSERT INTO cita (numero_turno, paciente_id, medico_id, especialidad_id, tipo_consulta_id, fecha, hora_inicio, hora_fin, estado, sin_cita, costo_base, monto_descuento, costo_total_consulta, notas, evaluacion_clinica, hora_llegada)
VALUES ('C-090', 1, 3, 2, 2, CURRENT_DATE - 5, '09:00:00', '09:30:00', 'FINALIZADA', FALSE, 95000.00, 19000.00, 76000.00, 'Valoracion cardiologica inicial', 'Ritmo sinusal normal. Se solicita hemograma, electrocardiograma y proteccion gastrica.', (CURRENT_DATE - 5) + TIME '08:50:00');

INSERT INTO cita (numero_turno, paciente_id, medico_id, especialidad_id, tipo_consulta_id, fecha, hora_inicio, hora_fin, estado, sin_cita, costo_base, monto_descuento, costo_total_consulta, notas, evaluacion_clinica, hora_llegada)
VALUES ('C-088', 2, 1, 1, 1, CURRENT_DATE - 2, '08:30:00', '09:00:00', 'FINALIZADA', FALSE, 45000.00, 38250.00, 6750.00, 'Control de tension arterial', 'Paciente estable, TA 120/80 mmHg. Se ordena radiografia de torax de control.', (CURRENT_DATE - 2) + TIME '08:22:00');

INSERT INTO cita (numero_turno, paciente_id, medico_id, especialidad_id, tipo_consulta_id, fecha, hora_inicio, hora_fin, estado, sin_cita, costo_base, monto_descuento, costo_total_consulta, notas, evaluacion_clinica, hora_llegada)
VALUES ('C-095', 2, 1, 1, 1, CURRENT_DATE, '10:00:00', '10:30:00', 'EN_ESPERA', FALSE, 45000.00, 38250.00, 6750.00, 'Paciente en sala de espera', NULL, CURRENT_DATE + TIME '09:52:00');

INSERT INTO cita (numero_turno, paciente_id, medico_id, especialidad_id, tipo_consulta_id, fecha, hora_inicio, hora_fin, estado, sin_cita, costo_base, monto_descuento, costo_total_consulta, notas, evaluacion_clinica, hora_llegada)
VALUES ('C-096', 3, 4, 3, 3, CURRENT_DATE - 2, '14:00:00', '14:30:00', 'CANCELADA', FALSE, 70000.00, 0.00, 70000.00, 'Cancelada por motivo laboral', NULL, NULL);

INSERT INTO cita (numero_turno, paciente_id, medico_id, especialidad_id, tipo_consulta_id, fecha, hora_inicio, hora_fin, estado, sin_cita, costo_base, monto_descuento, costo_total_consulta, notas, evaluacion_clinica, hora_llegada)
VALUES ('C-099', 1, 1, 1, 1, CURRENT_DATE - 1, '11:00:00', '11:30:00', 'FINALIZADA', FALSE, 45000.00, 9000.00, 36000.00, 'Control integral preventivo', 'Chequeo preventivo completo. Se ordena perfil lipidico, rayos X y profilaxis.', (CURRENT_DATE - 1) + TIME '10:50:00');

INSERT INTO cita (numero_turno, paciente_id, medico_id, especialidad_id, tipo_consulta_id, fecha, hora_inicio, hora_fin, estado, sin_cita, costo_base, monto_descuento, costo_total_consulta, notas, evaluacion_clinica, hora_llegada)
VALUES ('C-105', 3, 2, 1, 1, CURRENT_DATE - 3, '14:00:00', '14:30:00', 'FINALIZADA', FALSE, 45000.00, 0.00, 45000.00, 'Cuadro de cefalea y fiebre leve', 'Se indica analgesico y hemograma de seguimiento.', (CURRENT_DATE - 3) + TIME '13:50:00');

INSERT INTO cita (numero_turno, paciente_id, medico_id, especialidad_id, tipo_consulta_id, fecha, hora_inicio, hora_fin, estado, sin_cita, costo_base, monto_descuento, costo_total_consulta, notas, evaluacion_clinica, hora_llegada)
VALUES ('U-106', 5, 2, 1, 1, CURRENT_DATE, '11:00:00', '11:30:00', 'EN_CURSO', TRUE, 45000.00, 11250.00, 33750.00, 'Atencion prioritaria en curso', NULL, CURRENT_DATE + TIME '10:55:00');

-- 12. Servicios adicionales autorizados (cita_servicio)
INSERT INTO cita_servicio (cita_id, paciente_id, servicio_id, cantidad, costo_unitario, subtotal, fecha_cargo, notas)
VALUES (5, 1, 1, 1, 35000.00, 35000.00, (CURRENT_DATE - 5) + TIME '09:15:00', 'Orden de control cardiologico');

INSERT INTO cita_servicio (cita_id, paciente_id, servicio_id, cantidad, costo_unitario, subtotal, fecha_cargo, notas)
VALUES (5, 1, 2, 1, 55000.00, 55000.00, (CURRENT_DATE - 5) + TIME '09:20:00', 'Electrocardiograma en reposo');

INSERT INTO cita_servicio (cita_id, paciente_id, servicio_id, cantidad, costo_unitario, subtotal, fecha_cargo, notas)
VALUES (6, 2, 3, 1, 65000.00, 65000.00, (CURRENT_DATE - 2) + TIME '08:45:00', 'Radiografia de control respiratorio');

INSERT INTO cita_servicio (cita_id, paciente_id, servicio_id, cantidad, costo_unitario, subtotal, fecha_cargo, notas)
VALUES (9, 1, 4, 1, 48000.00, 48000.00, (CURRENT_DATE - 1) + TIME '11:10:00', 'Control anual preventivo');

INSERT INTO cita_servicio (cita_id, paciente_id, servicio_id, cantidad, costo_unitario, subtotal, fecha_cargo, notas)
VALUES (9, 1, 3, 1, 65000.00, 65000.00, (CURRENT_DATE - 1) + TIME '11:15:00', 'Estudio complementario');

INSERT INTO cita_servicio (cita_id, paciente_id, servicio_id, cantidad, costo_unitario, subtotal, fecha_cargo, notas)
VALUES (9, 1, 5, 1, 61000.00, 61000.00, (CURRENT_DATE - 1) + TIME '11:20:00', 'Profilaxis preventiva');

INSERT INTO cita_servicio (cita_id, paciente_id, servicio_id, cantidad, costo_unitario, subtotal, fecha_cargo, notas)
VALUES (10, 3, 1, 1, 35000.00, 35000.00, (CURRENT_DATE - 3) + TIME '14:15:00', 'Hemograma por sindrome febril');

-- 13. Medicamentos recetados (receta_medicamento)
INSERT INTO receta_medicamento (cita_id, medicamento_id, cantidad, precio_unitario, dosis, frecuencia, duracion, indicaciones)
VALUES (5, 5, 10, 1500.00, '1 capsula', 'Cada 24 horas', '10 dias', 'Tomar en ayunas');

INSERT INTO receta_medicamento (cita_id, medicamento_id, cantidad, precio_unitario, dosis, frecuencia, duracion, indicaciones)
VALUES (10, 1, 10, 1200.00, '1 tableta', 'Cada 8 horas', '3 dias', 'Tomar despues de las comidas');

INSERT INTO receta_medicamento (cita_id, medicamento_id, cantidad, precio_unitario, dosis, frecuencia, duracion, indicaciones)
VALUES (10, 2, 10, 800.00, '1 tableta', 'Cada 6 horas', '3 dias', 'En caso de fiebre o dolor');

-- 14. Facturas (IDs 1 a 4) cuadradas con cita, cita_servicio, receta_medicamento y paciente.deuda_actual
INSERT INTO factura (numero_factura, cita_id, paciente_id, fecha_emision, costo_consulta, subtotal_servicios, subtotal_medicamentos, monto_descuento, monto_total, monto_pagado, saldo_pendiente, estado, metodo_pago)
VALUES ('FV-2026-0001', 5, 1, (CURRENT_DATE - 5) + TIME '09:35:00', 95000.00, 90000.00, 15000.00, 19000.00, 181000.00, 181000.00, 0.00, 'PAGADA', 'Débito');

INSERT INTO factura (numero_factura, cita_id, paciente_id, fecha_emision, costo_consulta, subtotal_servicios, subtotal_medicamentos, monto_descuento, monto_total, monto_pagado, saldo_pendiente, estado, metodo_pago)
VALUES ('FV-2026-0002', 6, 2, (CURRENT_DATE - 2) + TIME '09:10:00', 45000.00, 65000.00, 0.00, 38250.00, 71750.00, 0.00, 71750.00, 'PENDIENTE', 'Pendiente');

INSERT INTO factura (numero_factura, cita_id, paciente_id, fecha_emision, costo_consulta, subtotal_servicios, subtotal_medicamentos, monto_descuento, monto_total, monto_pagado, saldo_pendiente, estado, metodo_pago)
VALUES ('FV-2026-0003', 9, 1, (CURRENT_DATE - 1) + TIME '11:30:00', 45000.00, 174000.00, 0.00, 9000.00, 210000.00, 0.00, 210000.00, 'PENDIENTE', 'Pendiente');

INSERT INTO factura (numero_factura, cita_id, paciente_id, fecha_emision, costo_consulta, subtotal_servicios, subtotal_medicamentos, monto_descuento, monto_total, monto_pagado, saldo_pendiente, estado, metodo_pago)
VALUES ('FV-2026-0004', 10, 3, (CURRENT_DATE - 3) + TIME '14:40:00', 45000.00, 35000.00, 20000.00, 0.00, 100000.00, 65000.00, 35000.00, 'PARCIAL', 'Efectivo');

-- 15. Pagos y abonos (pago)
INSERT INTO pago (factura_id, empleado_id, fecha_pago, monto, metodo_pago, referencia, registrado_por)
VALUES (1, 2, (CURRENT_DATE - 5) + TIME '09:40:00', 181000.00, 'Débito', 'DB-88412', 'Camila Ríos');

INSERT INTO pago (factura_id, empleado_id, fecha_pago, monto, metodo_pago, referencia, registrado_por)
VALUES (4, 3, (CURRENT_DATE - 3) + TIME '14:45:00', 65000.00, 'Efectivo', 'EF-10042', 'Mateo Castro');
