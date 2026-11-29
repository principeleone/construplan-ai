---
module: portero
type: walkthrough
status: done
related_task: 2611281732
created: 2611281732
---

# Walkthrough: Módulo Portero QR, Alertas a Campo y Puertas iOS (`/api/v1/**`)

## 1. Resumen de Implementación

### Rol Portero y Control de Asistencia QR
- Se incorporó `PORTERO` en [Rol.java](file:///c:/Users/eduar/Desktop/CIBERTEC/VI%20CICLO/PROYECTO%20INTEGRADOR/ConstruPlan2/src/main/java/com/construplan/model/entity/Rol.java) con redirección post-login a `/portero/escaner`.
- Se agregó `codigoQr` (UUID único, formato de payload `CP2:<uuid>`) en [Empleado.java](file:///c:/Users/eduar/Desktop/CIBERTEC/VI%20CICLO/PROYECTO%20INTEGRADOR/ConstruPlan2/src/main/java/com/construplan/empleado/model/entity/Empleado.java) con generación automática en `@PrePersist` y backfill al arranque en [QrCodeBackfillRunner.java](file:///c:/Users/eduar/Desktop/CIBERTEC/VI%20CICLO/PROYECTO%20INTEGRADOR/ConstruPlan2/src/main/java/com/construplan/portero/config/QrCodeBackfillRunner.java).
- Se desacopló [RegistroDiario.java](file:///c:/Users/eduar/Desktop/CIBERTEC/VI%20CICLO/PROYECTO%20INTEGRADOR/ConstruPlan2/src/main/java/com/construplan/empleado/model/entity/RegistroDiario.java) permitiendo `id_asignacion` nulo y almacenando `id_empleado`, `fecha`, `id_registrado_por` y `metodo_registro`, además de consultas `LEFT JOIN` explícitas en [RegistroDiarioRepository.java](file:///c:/Users/eduar/Desktop/CIBERTEC/VI%20CICLO/PROYECTO%20INTEGRADOR/ConstruPlan2/src/main/java/com/construplan/empleado/repository/RegistroDiarioRepository.java).
- [GateAccessService.java](file:///c:/Users/eduar/Desktop/CIBERTEC/VI%20CICLO/PROYECTO%20INTEGRADOR/ConstruPlan2/src/main/java/com/construplan/portero/service/GateAccessService.java) centraliza el escaneo QR/DNI en modo `AUTO`, `ENTRADA` y `SALIDA` con cooldown anti-rebote (`construplan.portero.scan-cooldown-seconds=120`) y cálculo automático de `horasBase` y `horasExtra`.

### Ingreso sin Tarea Asignada y Alerta al Ingeniero de Campo
- Cuando un trabajador activo escanea y no tiene `AsignacionTarea` para hoy, el sistema **registra igualmente su asistencia** y crea una alerta `PENDIENTE` en `alerta_campo` vía [FieldAlertService.java](file:///c:/Users/eduar/Desktop/CIBERTEC/VI%20CICLO/PROYECTO%20INTEGRADOR/ConstruPlan2/src/main/java/com/construplan/portero/service/FieldAlertService.java).
- La respuesta incluye `hasAssignedTask=false`, `alertSentToFieldEngineer=true` y el mensaje destacado para indicar al empleado que se acerque con su **MONITOR a cargo**.
- Al crear una asignación en [AsignacionTareaService.java](file:///c:/Users/eduar/Desktop/CIBERTEC/VI%20CICLO/PROYECTO%20INTEGRADOR/ConstruPlan2/src/main/java/com/construplan/campo/service/AsignacionTareaService.java), los registros sin asignación de ese empleado/fecha se vinculan automáticamente y sus alertas pendientes pasan a `ATENDIDA`.

### Puertas Abiertas para App Móvil iOS (`/api/v1/**`)
- [SecurityConfig.java](file:///c:/Users/eduar/Desktop/CIBERTEC/VI%20CICLO/PROYECTO%20INTEGRADOR/ConstruPlan2/src/main/java/com/construplan/config/SecurityConfig.java) implementa doble cadena de filtros: stateless JWT HS256 ([JwtService.java](file:///c:/Users/eduar/Desktop/CIBERTEC/VI%20CICLO/PROYECTO%20INTEGRADOR/ConstruPlan2/src/main/java/com/construplan/api/security/JwtService.java) + [JwtAuthenticationFilter.java](file:///c:/Users/eduar/Desktop/CIBERTEC/VI%20CICLO/PROYECTO%20INTEGRADOR/ConstruPlan2/src/main/java/com/construplan/api/security/JwtAuthenticationFilter.java)) para `/api/v1/**` y sesión web con CSRF para Thymeleaf.
- Contrato documentado en [IOS_API_CONTRACT.md](file:///c:/Users/eduar/Desktop/CIBERTEC/VI%20CICLO/PROYECTO%20INTEGRADOR/ConstruPlan2/docs/IOS_API_CONTRACT.md).

## 2. Instrucciones de Base de Datos y Pruebas Manuales

1. **Ejecutar migración SQL antes de arrancar** (porque `application-local.properties` usa `ddl-auto=validate`):
   Ejecutar [migration_portero_qr.sql](file:///c:/Users/eduar/Desktop/CIBERTEC/VI%20CICLO/PROYECTO%20INTEGRADOR/ConstruPlan2/src/main/resources/db/migration_portero_qr.sql) en MySQL sobre el esquema `construplan`.
2. **Probar flujo Web**:
   - Iniciar sesión como `ADMIN`, crear un usuario con rol `Portero` (nota: `UsuarioService.registrarUsuario` tiene actualmente comentado `passwordEncoder.encode(...)`; al arrancar, `PasswordMigrationRunner` migra contraseñas en texto plano existentes).
   - En `/admin/empleados`, abrir el ícono verde **Fotocheck QR** (`/admin/empleados/{id}/fotocheck`) para ver/imprimir el QR.
   - Iniciar sesión como `PORTERO` → abre `/portero/escaner` (cámara web con `html5-qrcode` o ingreso manual por DNI/QR).
   - Escanear a un empleado sin asignación hoy → confirma el ingreso, muestra el aviso de acercarse a su **MONITOR a cargo** y aparece la alerta en `/campo/dashboard` y `/campo/alertas` del Ingeniero de Campo.
3. **Probar puertas iOS con `curl`**:
   ```bash
   curl -X POST http://localhost:8080/api/v1/auth/login -H "Content-Type: application/json" -d "{\"username\":\"portero1\",\"password\":\"123456\"}"
   curl -X POST http://localhost:8080/api/v1/portero/scan -H "Authorization: Bearer <TOKEN>" -H "Content-Type: application/json" -d "{\"qrCode\":\"CP2:<UUID>\",\"mode\":\"AUTO\",\"source\":\"IOS_QR\"}"
   ```

## 3. Verificación Automatizada Ejecutada
- Se ejecutaron 9 pruebas unitarias con JUnit 5 y Mockito (`JwtServiceTest`, `GateAccessServiceTest`, `AsignacionTareaReconciliationTest`): **9 aprobadas, 0 fallos** (`BUILD SUCCESS`).
