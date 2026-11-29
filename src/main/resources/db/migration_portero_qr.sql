-- ============================================================================
-- Migración: Módulo Portero (Control de Asistencia por QR) + Alertas a Campo
-- Base de datos: MySQL 8+ (construplan)
-- Nota: application-local.properties utiliza hibernate.ddl-auto=validate,
--       por lo que este script debe ejecutarse antes de iniciar el sistema.
-- ============================================================================

-- 1. Ampliar la columna rol en la tabla usuario para soportar 'PORTERO'
--    Se migra a VARCHAR(30) para evitar bloqueos futuros si se agregan nuevos roles.
ALTER TABLE usuario
    MODIFY COLUMN rol VARCHAR(30) NOT NULL;

-- 2. Agregar identificador único QR en la tabla empleado y poblar empleados existentes
ALTER TABLE empleado
    ADD COLUMN codigo_qr VARCHAR(64) NULL,
    ADD CONSTRAINT uk_empleado_codigo_qr UNIQUE (codigo_qr);

UPDATE empleado
SET codigo_qr = UUID()
WHERE codigo_qr IS NULL;

-- 3. Permitir registros de asistencia sin tarea asignada y guardar trazabilidad del portero
ALTER TABLE registro_diario
    MODIFY COLUMN id_asignacion INT NULL,
    ADD COLUMN id_empleado INT NULL,
    ADD COLUMN fecha DATE NULL,
    ADD COLUMN id_registrado_por INT NULL,
    ADD COLUMN metodo_registro VARCHAR(30) NULL,
    ADD CONSTRAINT fk_registro_diario_empleado
        FOREIGN KEY (id_empleado) REFERENCES empleado (id_empleado),
    ADD CONSTRAINT fk_registro_diario_usuario
        FOREIGN KEY (id_registrado_por) REFERENCES usuario (id_usuario);

-- Backfill de registros históricos que ya tienen asignación
UPDATE registro_diario r
INNER JOIN asignacion_tarea a ON r.id_asignacion = a.id_asignacion
SET r.id_empleado = a.id_empleado,
    r.fecha = a.fecha
WHERE r.id_empleado IS NULL;

CREATE INDEX idx_registro_diario_emp_fecha
    ON registro_diario (id_empleado, fecha);

-- 4. Tabla de alertas al Ingeniero de Campo por empleados que ingresan sin tarea asignada
CREATE TABLE IF NOT EXISTS alerta_campo (
    id_alerta INT AUTO_INCREMENT PRIMARY KEY,
    id_empleado INT NOT NULL,
    id_registro INT NULL,
    id_portero INT NULL,
    fecha DATE NOT NULL,
    fecha_creacion DATETIME NOT NULL,
    mensaje VARCHAR(300) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    id_atendido_por INT NULL,
    fecha_atencion DATETIME NULL,
    CONSTRAINT fk_alerta_campo_empleado
        FOREIGN KEY (id_empleado) REFERENCES empleado (id_empleado),
    CONSTRAINT fk_alerta_campo_registro
        FOREIGN KEY (id_registro) REFERENCES registro_diario (id_registro),
    CONSTRAINT fk_alerta_campo_portero
        FOREIGN KEY (id_portero) REFERENCES usuario (id_usuario),
    CONSTRAINT fk_alerta_campo_atendido_por
        FOREIGN KEY (id_atendido_por) REFERENCES usuario (id_usuario)
);

CREATE INDEX idx_alerta_campo_emp_fecha_estado
    ON alerta_campo (id_empleado, fecha, estado);
