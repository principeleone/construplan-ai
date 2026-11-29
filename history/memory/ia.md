# Auditoría y Detección de Anomalías con IA — Business Rules

- **Hybrid Architecture**: Anomaly detection runs deterministically in Java (`StatisticalAnomalyDetector` using domain thresholds + Z-score + P90 percentiles) and `GeminiSummaryService` generates a prioritized executive summary in Spanish via Google Gemini REST API (`RestClient`), falling back automatically to a local deterministic Spanish summary when `GEMINI_API_KEY` is absent or unavailable.
- **Non-Blocking Advisory Policy**: All anomaly flags (`ALTA`, `MEDIA`, `BAJA`) are strictly informational in both Oficina (`/oficina/auditoria-ia`, `/oficina/planillas/detalle/{id}`) and Campo (`/campo/validacion-registros`). They never block approvals or payroll payment (`PAGADA`).
- **Covered Anomaly Rules**:
  - Attendance: `SALIDA_OLVIDADA`, `JORNADA_ATIPICA` (>13h, <1h, or Z-score >= 1.5), `MARCACION_REPETITIVA` (>=3 identical HH:mm in/out entries), `INCOHERENCIA_PRODUCCION` (meta completed without entry, or worked hours diverging sharply from `Meta.horasEquivalentes`).
  - Payroll: `PICO_HORAS_EXTRA` (>15h, Z-score >= 2.0, or >P90 and >8h), `DESCUENTO_ANOMALO` (discounts >=20% or >=30% of gross, or Z-score >= 2.0).
