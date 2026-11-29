---
module: oficina
type: walkthrough
status: done
related_task: 2611281810
created: 2611281810
---

# Walkthrough: Mensaje Portero + Auditoría de Anomalías con IA (Oficina y Campo)

## 1. Ajuste de Mensaje en Portería
- En [GateAccessService.java](file:///c:/Users/eduar/Desktop/CIBERTEC/VI%20CICLO/PROYECTO%20INTEGRADOR/ConstruPlan2/src/main/java/com/construplan/portero/service/GateAccessService.java#L48-L49), [escaner.html](file:///c:/Users/eduar/Desktop/CIBERTEC/VI%20CICLO/PROYECTO%20INTEGRADOR/ConstruPlan2/src/main/resources/templates/portero/escaner.html), [asistencia-hoy.html](file:///c:/Users/eduar/Desktop/CIBERTEC/VI%20CICLO/PROYECTO%20INTEGRADOR/ConstruPlan2/src/main/resources/templates/portero/asistencia-hoy.html) y [IOS_API_CONTRACT.md](file:///c:/Users/eduar/Desktop/CIBERTEC/VI%20CICLO/PROYECTO%20INTEGRADOR/ConstruPlan2/docs/IOS_API_CONTRACT.md), el mensaje cuando el empleado no tiene tarea quedó dirigido al trabajador:
  > *"No tienes una tarea asignada para hoy. Por favor, acércate a tu MONITOR a cargo para que se te asigne tu tarea. Se ha enviado un aviso al Ingeniero de Campo."*

## 2. Módulo de Auditoría y Detección de Anomalías (`com.construplan.ia`)
- **Motor estadístico** en [StatisticalAnomalyDetector.java](file:///c:/Users/eduar/Desktop/CIBERTEC/VI%20CICLO/PROYECTO%20INTEGRADOR/ConstruPlan2/src/main/java/com/construplan/ia/service/StatisticalAnomalyDetector.java):
  - **Asistencias**: detecta `SALIDA_OLVIDADA`, `JORNADA_ATIPICA` (`> 13 h`, `< 1 h` y Z-score `>= 1.5` / `>= 2.0`), `MARCACION_REPETITIVA` (3+ días con idéntico horario `HH:mm`) e `INCOHERENCIA_PRODUCCION` (`horaMetaCompletada` sin entrada o desviación marcada respecto a `Meta.horasEquivalentes`).
  - **Planillas**: detecta `PICO_HORAS_EXTRA` (umbral, Z-score `>= 2.0` y percentil `P90`) y `DESCUENTO_ANOMALO` (descuentos `>= 20%` / `>= 30%` o Z-score `>= 2.0`).
- **Resumen ejecutivo IA** en [GeminiSummaryService.java](file:///c:/Users/eduar/Desktop/CIBERTEC/VI%20CICLO/PROYECTO%20INTEGRADOR/ConstruPlan2/src/main/java/com/construplan/ia/service/GeminiSummaryService.java): invoca Google Gemini API (`RestClient`) cuando `GEMINI_API_KEY` está configurada, con respaldo automático local en español si no existe clave o hay error de red.
- **Integración informativa (no bloqueante)**:
  - **Oficina**: panel dedicado `/oficina/auditoria-ia` ([OficinaAuditController.java](file:///c:/Users/eduar/Desktop/CIBERTEC/VI%20CICLO/PROYECTO%20INTEGRADOR/ConstruPlan2/src/main/java/com/construplan/oficina/controller/OficinaAuditController.java)), KPI de alertas `ALTA` en [OficinaController.java](file:///c:/Users/eduar/Desktop/CIBERTEC/VI%20CICLO/PROYECTO%20INTEGRADOR/ConstruPlan2/src/main/java/com/construplan/oficina/controller/OficinaController.java) y alertas informativas en [PlanillaController.java](file:///c:/Users/eduar/Desktop/CIBERTEC/VI%20CICLO/PROYECTO%20INTEGRADOR/ConstruPlan2/src/main/java/com/construplan/oficina/controller/PlanillaController.java) (`/oficina/planillas/detalle/{id}`).
  - **Campo**: semáforo `ALTA`/`MEDIA`/`BAJA` por fila en [ValidacionRegistrosController.java](file:///c:/Users/eduar/Desktop/CIBERTEC/VI%20CICLO/PROYECTO%20INTEGRADOR/ConstruPlan2/src/main/java/com/construplan/campo/controller/ValidacionRegistrosController.java) ([validacion-registros.html](file:///c:/Users/eduar/Desktop/CIBERTEC/VI%20CICLO/PROYECTO%20INTEGRADOR/ConstruPlan2/src/main/resources/templates/campo/validacion-registros.html)).

## 3. Cómo Probar y Configurar Gemini
1. **Con Gemini real (opcional)**: definir la variable de entorno `GEMINI_API_KEY=<tu-clave>` (y opcionalmente `GEMINI_MODEL=gemini-2.5-flash`) antes de iniciar Spring Boot. Sin clave, el sistema usa automáticamente el *Motor Estadístico Local* sin fallar.
2. **En la web**:
   - Rol `OFICINA`: abrir **Auditoría IA** en el navbar (`/oficina/auditoria-ia`) o entrar al detalle de una planilla.
   - Rol `CAMPO`: abrir **Validaciones** (`/campo/validacion-registros`) para ver el semáforo informativo en cada fila pendiente.
3. **Pruebas unitarias ejecutadas**: `JwtServiceTest`, `GateAccessServiceTest`, `AsignacionTareaReconciliationTest`, `UsuarioServiceTest`, `StatisticalAnomalyDetectorTest` y `GeminiSummaryServiceTest` — **15/15 aprobadas (`BUILD SUCCESS`)**.
