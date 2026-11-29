---
module: portero
type: task
status: done
related_task: 2611281732
created: 2611281732
---

# Checklist: Módulo Portero QR + Alertas Campo + Puertas iOS

- [x] Inicializar memoria y artefactos en `history/`
- [x] Crear `src/main/resources/db/migration_portero_qr.sql` y propiedades en `application.properties`
- [x] Actualizar `Rol`, `Empleado`, `EmpleadoRepository`, `RegistroDiario`, `RegistroDiarioRepository` y consumidores null-safe
- [x] Implementar módulo `com.construplan.portero` (`FieldAlert`, servicios, runner y controladores web) y conciliación en `AsignacionTareaService`
- [x] Implementar `com.construplan.api` (JWT HS256, filtro, `SecurityConfig` dual, endpoints v1 y `docs/IOS_API_CONTRACT.md`)
- [x] Implementar vistas Thymeleaf (Portero, Campo Alertas, Fotocheck Admin, QR Perfil Empleado, Navbar/Dashboard)
- [x] Crear y ejecutar pruebas unitarias (`JwtServiceTest`, `GateAccessServiceTest`, `AsignacionTareaReconciliationTest`)
- [x] Generar `walkthrough` y cerrar memoria
