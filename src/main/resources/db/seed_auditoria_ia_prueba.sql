-- ============================================================================
-- Script SQL de prueba para Auditoría IA (última semana actual)
-- Requisitos previos: haber ejecutado migration_portero_qr.sql y tener al menos
-- 1 usuario registrado en la tabla `usuario`.
-- Inserta tareas, asignaciones, asistencias y planillas con casos normales y
-- anomalías reales (ALTA / MEDIA / BAJA) visibles en Campo y Oficina.
-- ============================================================================

USE construplan;

START TRANSACTION;

-- 1. Obtener usuario asignador (preferentemente CAMPO o ADMIN) y proyecto activo
SET @id_asignador = (
    SELECT id_usuario FROM usuario
    ORDER BY FIELD(rol, 'CAMPO', 'ADMIN', 'OFICINA'), id_usuario
    LIMIT 1
);

INSERT INTO proyecto (nombre, descripcion, activo)
SELECT 'Obra Prueba Auditoria IA', 'Proyecto temporal para pruebas de detección de anomalías', 1
WHERE NOT EXISTS (SELECT 1 FROM proyecto WHERE nombre = 'Obra Prueba Auditoria IA');

SET @id_proyecto = (
    SELECT id_proyecto FROM proyecto
    WHERE nombre = 'Obra Prueba Auditoria IA'
    LIMIT 1
);

-- 2. Crear tarea y meta estándar de 8.00 horas equivalentes
INSERT INTO tarea (nombre, descripcion, unidad_medida)
SELECT 'Tarrajeo Prueba IA', 'Actividad de prueba para auditoría estadística', 'm2'
WHERE NOT EXISTS (SELECT 1 FROM tarea WHERE nombre = 'Tarrajeo Prueba IA');

SET @id_tarea = (SELECT id_tarea FROM tarea WHERE nombre = 'Tarrajeo Prueba IA' LIMIT 1);

INSERT INTO meta (id_tarea, cantidad, horas_equivalentes, es_libre)
SELECT @id_tarea, 40.00, 8.00, 0
WHERE NOT EXISTS (
    SELECT 1 FROM meta WHERE id_tarea = @id_tarea AND horas_equivalentes = 8.00
);

SET @id_meta = (
    SELECT id_meta FROM meta
    WHERE id_tarea = @id_tarea AND horas_equivalentes = 8.00
    LIMIT 1
);

-- 3. Crear 4 empleados de prueba (DNIs reservados 99000001..99000004)
INSERT INTO empleado (nombres, apellidos, dni, categoria, activo, codigo_qr)
SELECT 'Carlos', 'Rojas IA', '99000001', 'OPERARIO', 1, UUID()
WHERE NOT EXISTS (SELECT 1 FROM empleado WHERE dni = '99000001');

INSERT INTO empleado (nombres, apellidos, dni, categoria, activo, codigo_qr)
SELECT 'Miguel', 'Paredes IA', '99000002', 'OFICIAL', 1, UUID()
WHERE NOT EXISTS (SELECT 1 FROM empleado WHERE dni = '99000002');

INSERT INTO empleado (nombres, apellidos, dni, categoria, activo, codigo_qr)
SELECT 'Lucia', 'Quispe IA', '99000003', 'AYUDANTE', 1, UUID()
WHERE NOT EXISTS (SELECT 1 FROM empleado WHERE dni = '99000003');

INSERT INTO empleado (nombres, apellidos, dni, categoria, activo, codigo_qr)
SELECT 'Jorge', 'Salazar IA', '99000004', 'OPERARIO', 1, UUID()
WHERE NOT EXISTS (SELECT 1 FROM empleado WHERE dni = '99000004');

SET @emp1 = (SELECT id_empleado FROM empleado WHERE dni = '99000001' LIMIT 1);
SET @emp2 = (SELECT id_empleado FROM empleado WHERE dni = '99000002' LIMIT 1);
SET @emp3 = (SELECT id_empleado FROM empleado WHERE dni = '99000003' LIMIT 1);
SET @emp4 = (SELECT id_empleado FROM empleado WHERE dni = '99000004' LIMIT 1);

-- Fechas relativas a la última semana actual
SET @d_ayer   = DATE_SUB(CURDATE(), INTERVAL 1 DAY);
SET @d_hace_2 = DATE_SUB(CURDATE(), INTERVAL 2 DAY);
SET @d_hace_3 = DATE_SUB(CURDATE(), INTERVAL 3 DAY);
SET @d_hace_4 = DATE_SUB(CURDATE(), INTERVAL 4 DAY);
SET @d_hace_5 = DATE_SUB(CURDATE(), INTERVAL 5 DAY);
SET @lunes_actual  = DATE_SUB(CURDATE(), INTERVAL WEEKDAY(CURDATE()) DAY);
SET @sabado_actual = DATE_ADD(@lunes_actual, INTERVAL 5 DAY);

-- ============================================================================
-- ESCENARIO A: SALIDA_OLVIDADA (Prioridad ALTA) -> @emp1 ayer sin hora_fin
-- ============================================================================
INSERT INTO asignacion_tarea (id_empleado, id_asignador, id_proyecto, id_meta, fecha, modalidad, hora_meta_completada)
VALUES (@emp1, @id_asignador, @id_proyecto, @id_meta, @d_ayer, 'JORNAL', NULL);
SET @a1 = LAST_INSERT_ID();

INSERT INTO registro_diario (id_asignacion, id_empleado, fecha, metodo_registro, hora_inicio, hora_fin, horas_base, horas_extra, estado)
VALUES (@a1, @emp1, @d_ayer, 'QR_PORTERO', '07:30:00', NULL, 0.00, 0.00, 'PENDIENTE');

-- ============================================================================
-- ESCENARIO B: JORNADA_ATIPICA (ALTA >13h) + INCOHERENCIA_PRODUCCION (MEDIA)
-- -> @emp2 hace 2 días trabajó 14.50 h frente a meta de 8.00 h
-- ============================================================================
INSERT INTO asignacion_tarea (id_empleado, id_asignador, id_proyecto, id_meta, fecha, modalidad, hora_meta_completada)
VALUES (@emp2, @id_asignador, @id_proyecto, @id_meta, @d_hace_2, 'JORNAL', '20:30:00');
SET @a2 = LAST_INSERT_ID();

INSERT INTO registro_diario (id_asignacion, id_empleado, fecha, metodo_registro, hora_inicio, hora_fin, horas_base, horas_extra, estado)
VALUES (@a2, @emp2, @d_hace_2, 'QR_PORTERO', '06:30:00', '21:00:00', 8.50, 6.00, 'PENDIENTE');

-- ============================================================================
-- ESCENARIO C: INCOHERENCIA_PRODUCCION (ALTA)
-- -> @emp3 marcó meta completada a las 16:00 pero no tiene hora_inicio
-- ============================================================================
INSERT INTO asignacion_tarea (id_empleado, id_asignador, id_proyecto, id_meta, fecha, modalidad, hora_meta_completada)
VALUES (@emp3, @id_asignador, @id_proyecto, @id_meta, @d_hace_2, 'TAREA', '16:00:00');
SET @a3 = LAST_INSERT_ID();

INSERT INTO registro_diario (id_asignacion, id_empleado, fecha, metodo_registro, hora_inicio, hora_fin, horas_base, horas_extra, estado)
VALUES (@a3, @emp3, @d_hace_2, 'AUTO_EMPLEADO', NULL, '17:00:00', 0.00, 0.00, 'PENDIENTE');

-- ============================================================================
-- ESCENARIO D: MARCACION_REPETITIVA (MEDIA)
-- -> @emp4 en 3 días distintos con exactamente 08:00:00 a 17:00:00
-- ============================================================================
INSERT INTO asignacion_tarea (id_empleado, id_asignador, id_proyecto, id_meta, fecha, modalidad, hora_meta_completada)
VALUES (@emp4, @id_asignador, @id_proyecto, @id_meta, @d_hace_3, 'JORNAL', '16:45:00');
SET @a4_1 = LAST_INSERT_ID();
INSERT INTO registro_diario (id_asignacion, id_empleado, fecha, metodo_registro, hora_inicio, hora_fin, horas_base, horas_extra, estado)
VALUES (@a4_1, @emp4, @d_hace_3, 'QR_PORTERO', '08:00:00', '17:00:00', 8.50, 0.50, 'PENDIENTE');

INSERT INTO asignacion_tarea (id_empleado, id_asignador, id_proyecto, id_meta, fecha, modalidad, hora_meta_completada)
VALUES (@emp4, @id_asignador, @id_proyecto, @id_meta, @d_hace_4, 'JORNAL', '16:50:00');
SET @a4_2 = LAST_INSERT_ID();
INSERT INTO registro_diario (id_asignacion, id_empleado, fecha, metodo_registro, hora_inicio, hora_fin, horas_base, horas_extra, estado)
VALUES (@a4_2, @emp4, @d_hace_4, 'QR_PORTERO', '08:00:00', '17:00:00', 8.50, 0.50, 'PENDIENTE');

INSERT INTO asignacion_tarea (id_empleado, id_asignador, id_proyecto, id_meta, fecha, modalidad, hora_meta_completada)
VALUES (@emp4, @id_asignador, @id_proyecto, @id_meta, @d_hace_5, 'JORNAL', '16:40:00');
SET @a4_3 = LAST_INSERT_ID();
INSERT INTO registro_diario (id_asignacion, id_empleado, fecha, metodo_registro, hora_inicio, hora_fin, horas_base, horas_extra, estado)
VALUES (@a4_3, @emp4, @d_hace_5, 'QR_PORTERO', '08:00:00', '17:00:00', 8.50, 0.50, 'PENDIENTE');

-- ============================================================================
-- ESCENARIO E: REGISTRO NORMAL (para contrastar badge verde "Normal" en Campo)
-- ============================================================================
INSERT INTO asignacion_tarea (id_empleado, id_asignador, id_proyecto, id_meta, fecha, modalidad, hora_meta_completada)
VALUES (@emp1, @id_asignador, @id_proyecto, @id_meta, @d_hace_3, 'JORNAL', '17:05:00');
SET @a5 = LAST_INSERT_ID();

INSERT INTO registro_diario (id_asignacion, id_empleado, fecha, metodo_registro, hora_inicio, hora_fin, horas_base, horas_extra, estado)
VALUES (@a5, @emp1, @d_hace_3, 'QR_PORTERO', '08:05:00', '17:10:00', 8.50, 0.58, 'PENDIENTE');

-- ============================================================================
-- ESCENARIO F: PLANILLAS SEMANALES EN OFICINA (PICO_HORAS_EXTRA + DESCUENTO_ANOMALO)
-- Se insertan 4 planillas de la semana actual (3 normales + 1 anómala) para que
-- Z-score y P90 tengan muestra comparativa real.
-- ============================================================================
INSERT INTO planilla (id_empleado, fecha_inicio, fecha_fin, total_horas_base, total_horas_extra, total_pago, estado)
VALUES (@emp1, @lunes_actual, @sabado_actual, 48.00, 2.00, 820.00, 'GENERADA');
SET @p1 = LAST_INSERT_ID();
INSERT INTO planilla_detalle (id_planilla, fecha, horas_base, horas_extra, pago_dia)
VALUES (@p1, @lunes_actual, 8.00, 0.50, 140.00);

INSERT INTO planilla (id_empleado, fecha_inicio, fecha_fin, total_horas_base, total_horas_extra, total_pago, estado)
VALUES (@emp3, @lunes_actual, @sabado_actual, 48.00, 1.50, 790.00, 'GENERADA');
SET @p3 = LAST_INSERT_ID();
INSERT INTO planilla_detalle (id_planilla, fecha, horas_base, horas_extra, pago_dia)
VALUES (@p3, @lunes_actual, 8.00, 0.50, 135.00);

INSERT INTO planilla (id_empleado, fecha_inicio, fecha_fin, total_horas_base, total_horas_extra, total_pago, estado)
VALUES (@emp4, @lunes_actual, @sabado_actual, 48.00, 2.50, 840.00, 'GENERADA');
SET @p4 = LAST_INSERT_ID();
INSERT INTO planilla_detalle (id_planilla, fecha, horas_base, horas_extra, pago_dia)
VALUES (@p4, @lunes_actual, 8.00, 0.50, 145.00);

-- Planilla anómala de @emp2: 18.00 h extra (>15h + Z-score >= 2) y descuento de S/ 450 (~38% del bruto)
INSERT INTO planilla (id_empleado, fecha_inicio, fecha_fin, total_horas_base, total_horas_extra, total_pago, estado)
VALUES (@emp2, @lunes_actual, @sabado_actual, 51.00, 18.00, 750.00, 'GENERADA');
SET @p2 = LAST_INSERT_ID();
INSERT INTO planilla_detalle (id_planilla, fecha, horas_base, horas_extra, pago_dia)
VALUES (@p2, @lunes_actual, 8.50, 3.00, 200.00);

INSERT INTO ajuste_planilla (id_planilla, tipo, monto, motivo)
VALUES (@p2, 'DESCUENTO', 450.00, 'Descuento prueba auditoría IA (>30% del bruto)');

COMMIT;

-- ============================================================================
-- LIMPIEZA OPCIONAL (descomentar solo si deseas borrar los datos de prueba)
-- ============================================================================
-- DELETE ap FROM ajuste_planilla ap INNER JOIN planilla p ON ap.id_planilla = p.id_planilla
-- INNER JOIN empleado e ON p.id_empleado = e.id_empleado WHERE e.dni IN ('99000001','99000002','99000003','99000004');
-- DELETE pd FROM planilla_detalle pd INNER JOIN planilla p ON pd.id_planilla = p.id_planilla
-- INNER JOIN empleado e ON p.id_empleado = e.id_empleado WHERE e.dni IN ('99000001','99000002','99000003','99000004');
-- DELETE p FROM planilla p INNER JOIN empleado e ON p.id_empleado = e.id_empleado
-- WHERE e.dni IN ('99000001','99000002','99000003','99000004');
-- DELETE r FROM registro_diario r INNER JOIN empleado e ON r.id_empleado = e.id_empleado
-- WHERE e.dni IN ('99000001','99000002','99000003','99000004');
-- DELETE a FROM asignacion_tarea a INNER JOIN empleado e ON a.id_empleado = e.id_empleado
-- WHERE e.dni IN ('99000001','99000002','99000003','99000004');
-- DELETE FROM empleado WHERE dni IN ('99000001','99000002','99000003','99000004');
-- DELETE FROM meta WHERE id_tarea IN (SELECT id_tarea FROM tarea WHERE nombre = 'Tarrajeo Prueba IA');
-- DELETE FROM tarea WHERE nombre = 'Tarrajeo Prueba IA';
-- DELETE FROM proyecto WHERE nombre = 'Obra Prueba Auditoria IA';
