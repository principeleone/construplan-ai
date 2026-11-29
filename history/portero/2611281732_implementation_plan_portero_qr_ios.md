---
module: portero
type: implementation_plan
status: done
related_task: 2611281732
created: 2611281732
---

# Plan de Implementación: Módulo Portero QR + Alertas a Campo + API iOS v1

1. **Base de datos y configuración**: Script `migration_portero_qr.sql` (compatible con `ddl-auto=validate`) y propiedades JWT/cooldown en `application.properties`.
2. **Entidades y Repositorios**: Nuevo rol `PORTERO` en `Rol`, campo `codigoQr` en `Empleado`, soporte de asistencia sin asignación en `RegistroDiario` y consultas JPQL `LEFT JOIN` explícitas.
3. **Módulo `com.construplan.portero`**: Entidad `FieldAlert` (`alerta_campo`), `QrCodeService`, `FieldAlertService`, `GateAccessService`, conciliación automática en `AsignacionTareaService` y controladores web para Portero y Campo.
4. **API REST v1 para iOS (`com.construplan.api`)**: Seguridad dual en `SecurityConfig` (stateless JWT HS256 para `/api/v1/**` + sesión web), endpoints de login, scan QR, resumen diario, alertas de campo y QR del empleado, más `docs/IOS_API_CONTRACT.md`.
5. **Vistas Thymeleaf**: Escáner web (`html5-qrcode`), monitor del día, bandeja de alertas en Campo con asignación rápida, fotocheck imprimible y tarjeta QR en perfil del empleado.
6. **Pruebas y verificación**: Pruebas unitarias con JUnit 5 y Mockito para `JwtService`, `GateAccessService` y conciliación de asignaciones.
