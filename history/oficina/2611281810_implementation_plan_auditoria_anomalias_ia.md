---
module: oficina
type: implementation_plan
status: done
related_task: 2611281810
created: 2611281810
---

# Plan: Ajuste de Mensaje Portero (MONITOR) + Auditoría de Anomalías con IA (Gemini + Estadística)

1. Ajustar el mensaje de trabajador sin tarea en `GateAccessService`, `FieldAlertService`, vistas de portería y contrato iOS para dirigirlo al empleado: *"Por favor, acércate a tu MONITOR a cargo para que se te asigne tu tarea."*
2. Configurar propiedades de Google Gemini (`RestClient`, sin nuevas dependencias) con respaldo local automático en `application.properties` y añadir consultas optimizadas en `RegistroDiarioRepository` y `PlanillaRepository`.
3. Implementar `com.construplan.ia`: DTOs, `StatisticalAnomalyDetector` (reglas + Z-score + P90), `GeminiSummaryService` (con fallback) y `AnomalyAuditService`.
4. Integrar alertas informativas (semáforo `ALTA`/`MEDIA`/`BAJA`, sin bloqueo) en `OficinaAuditController` (`/oficina/auditoria-ia`), `OficinaController`, `PlanillaController` y `ValidacionRegistrosController`, con sus vistas Thymeleaf.
5. Cubrir con pruebas unitarias en `StatisticalAnomalyDetectorTest` y `GeminiSummaryServiceTest` y actualizar `GateAccessServiceTest`.
