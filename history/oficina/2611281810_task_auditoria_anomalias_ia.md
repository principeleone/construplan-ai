---
module: oficina
type: task
status: done
related_task: 2611281810
created: 2611281810
---

# Checklist: Mensaje Portero + Auditoría IA en Oficina y Campo

- [x] Inicializar memoria `ia.md`, actualizar `portero.md` e `_index.md` y crear artefactos en `history/oficina/`
- [x] Actualizar mensaje dirigido al trabajador ("acércate a tu MONITOR a cargo para que se te asigne tu tarea") en servicio, vistas y contrato iOS
- [x] Agregar propiedades Gemini y consultas `RegistroDiarioRepository` / `PlanillaRepository`
- [x] Implementar `com.construplan.ia` (`StatisticalAnomalyDetector`, `GeminiSummaryService`, `AnomalyAuditService`)
- [x] Integrar en `OficinaAuditController`, `OficinaController`, `PlanillaController`, `ValidacionRegistrosController` y vistas Thymeleaf
- [x] Crear/actualizar pruebas unitarias y ejecutar suite completa
- [x] Generar `walkthrough` y cerrar artefactos
