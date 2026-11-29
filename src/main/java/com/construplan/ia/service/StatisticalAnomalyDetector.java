package com.construplan.ia.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.construplan.campo.model.entity.AsignacionTarea;
import com.construplan.empleado.model.entity.Empleado;
import com.construplan.empleado.model.entity.RegistroDiario;
import com.construplan.ia.model.AnomalyCategory;
import com.construplan.ia.model.AnomalySeverity;
import com.construplan.ia.model.dto.AnomalyFindingDto;
import com.construplan.oficina.model.entity.AjustePlanilla;
import com.construplan.oficina.model.entity.Planilla;
import com.construplan.oficina.model.entity.TipoAjuste;

/**
 * Motor estadístico determinístico para detectar anomalías en registros diarios
 * de asistencia y planillas semanales mediante reglas de dominio, Z-score y percentiles.
 */
@Service
public class StatisticalAnomalyDetector {

    private static final DateTimeFormatter TIME_HM = DateTimeFormatter.ofPattern("HH:mm");
    private static final double MAX_NORMAL_SHIFT_HOURS = 13.0;
    private static final double MIN_NORMAL_SHIFT_HOURS = 1.0;

    public List<AnomalyFindingDto> detectAttendanceAnomalies(List<RegistroDiario> records, LocalDate referenceToday) {
        if (records == null || records.isEmpty()) {
            return List.of();
        }

        List<Double> validDurations = records.stream()
                .filter(r -> r.getHoraInicio() != null && r.getHoraFin() != null && r.getHorasTrabajadas() > 0)
                .map(RegistroDiario::getHorasTrabajadas)
                .toList();

        DoubleSummaryStats durationStats = computeStats(validDurations);
        Map<String, List<RegistroDiario>> repeatedScheduleGroups = groupRepeatedSchedules(records);

        List<AnomalyFindingDto> findings = new ArrayList<>();
        for (RegistroDiario record : records) {
            evaluateForgottenExit(record, referenceToday, findings);
            evaluateShiftDuration(record, durationStats, findings);
            evaluateProductionMismatch(record, findings);
        }

        evaluateRepeatedSchedules(repeatedScheduleGroups, findings);
        return sortFindings(findings);
    }

    public List<AnomalyFindingDto> detectPayrollAnomalies(List<Planilla> payrolls) {
        if (payrolls == null || payrolls.isEmpty()) {
            return List.of();
        }

        List<Double> extraHoursSeries = payrolls.stream()
                .map(p -> p.getTotalHorasExtra() != null ? p.getTotalHorasExtra().doubleValue() : 0.0)
                .toList();
        DoubleSummaryStats extraStats = computeStats(extraHoursSeries);
        double extraP90 = computePercentile(extraHoursSeries, 0.90);

        List<Double> discountSeries = payrolls.stream()
                .map(this::sumDiscounts)
                .toList();
        DoubleSummaryStats discountStats = computeStats(discountSeries);

        List<AnomalyFindingDto> findings = new ArrayList<>();
        for (Planilla payroll : payrolls) {
            evaluateOvertimeSpike(payroll, extraStats, extraP90, findings);
            evaluateDiscountAnomaly(payroll, discountStats, findings);
        }

        return sortFindings(findings);
    }

    public Map<Integer, List<AnomalyFindingDto>> indexByRecordId(List<AnomalyFindingDto> findings) {
        if (findings == null || findings.isEmpty()) {
            return Map.of();
        }
        return findings.stream()
                .filter(f -> "REGISTRO".equals(f.getTargetType()) && f.getTargetId() != null)
                .collect(Collectors.groupingBy(AnomalyFindingDto::getTargetId));
    }

    public List<AnomalyFindingDto> sortFindings(List<AnomalyFindingDto> findings) {
        return findings.stream()
                .sorted(Comparator
                        .comparing((AnomalyFindingDto f) -> severityWeight(f.getSeverity()))
                        .thenComparing(AnomalyFindingDto::getDate, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    private void evaluateForgottenExit(RegistroDiario record, LocalDate referenceToday, List<AnomalyFindingDto> findings) {
        LocalDate effectiveDate = record.getFechaEfectiva();
        if (record.getHoraInicio() == null || record.getHoraFin() != null || effectiveDate == null) {
            return;
        }
        if (!effectiveDate.isBefore(referenceToday)) {
            return;
        }

        findings.add(baseRecordFinding(record)
                .code("SALIDA_OLVIDADA")
                .category(AnomalyCategory.SALIDA_OLVIDADA)
                .severity(AnomalySeverity.ALTA)
                .title("Salida no registrada de fecha anterior")
                .detail("Registra entrada a las " + record.getHoraInicio().format(TIME_HM)
                        + " sin marcación de salida el " + effectiveDate + ".")
                .metricValue("Sin salida")
                .recommendedAction("Verificar con el trabajador o portero y regularizar la hora de salida antes de aprobar.")
                .build());
    }

    private void evaluateShiftDuration(RegistroDiario record, DoubleSummaryStats stats, List<AnomalyFindingDto> findings) {
        if (record.getHoraInicio() == null || record.getHoraFin() == null) {
            return;
        }

        double hours = record.getHorasTrabajadas();
        double zScore = stats.stdDev > 0.25 && stats.count >= 4 ? (hours - stats.mean) / stats.stdDev : 0.0;

        if (hours > MAX_NORMAL_SHIFT_HOURS || (stats.count >= 4 && zScore >= 2.0)) {
            findings.add(baseRecordFinding(record)
                    .code("JORNADA_EXTENDIDA")
                    .category(AnomalyCategory.JORNADA_ATIPICA)
                    .severity(AnomalySeverity.ALTA)
                    .title("Jornada excesivamente extensa")
                    .detail(String.format("Marcó %.2f horas (%s a %s), superando el umbral esperado.",
                            hours, record.getHoraInicio().format(TIME_HM), record.getHoraFin().format(TIME_HM)))
                    .metricValue(String.format("%.2f h", hours))
                    .zScore(round2(zScore))
                    .recommendedAction("Confirmar autorización de horas extra con el Ingeniero de Campo.")
                    .build());
            return;
        }

        if ((hours > 0 && hours < MIN_NORMAL_SHIFT_HOURS) || (stats.count >= 4 && zScore >= 1.5)) {
            findings.add(baseRecordFinding(record)
                    .code("JORNADA_ATIPICA")
                    .category(AnomalyCategory.JORNADA_ATIPICA)
                    .severity(AnomalySeverity.MEDIA)
                    .title("Duración de jornada fuera del patrón habitual")
                    .detail(String.format("Jornada registrada de %.2f horas frente a un promedio de %.2f h.",
                            hours, stats.mean))
                    .metricValue(String.format("%.2f h", hours))
                    .zScore(round2(zScore))
                    .recommendedAction("Revisar si corresponde a permiso parcial o error de marcación.")
                    .build());
        }
    }

    private void evaluateProductionMismatch(RegistroDiario record, List<AnomalyFindingDto> findings) {
        AsignacionTarea assignment = record.getAsignacion();
        if (assignment == null) {
            return;
        }

        if (assignment.getHoraMetaCompletada() != null && record.getHoraInicio() == null) {
            findings.add(baseRecordFinding(record)
                    .code("META_SIN_ENTRADA")
                    .category(AnomalyCategory.INCOHERENCIA_PRODUCCION)
                    .severity(AnomalySeverity.ALTA)
                    .title("Meta completada sin ingreso registrado")
                    .detail("La meta figura completada a las " + assignment.getHoraMetaCompletada().format(TIME_HM)
                            + ", pero no existe hora de entrada.")
                    .metricValue("Sin entrada")
                    .recommendedAction("Validar asistencia física antes de aprobar horas para planilla.")
                    .build());
            return;
        }

        if (assignment.getMeta() == null || assignment.getMeta().getHorasEquivalentes() == null
                || record.getHoraInicio() == null || record.getHoraFin() == null) {
            return;
        }

        double metaHours = assignment.getMeta().getHorasEquivalentes().doubleValue();
        double workedHours = record.getHorasTrabajadas();
        if (metaHours <= 0 || workedHours <= 0) {
            return;
        }

        if (workedHours > metaHours * 1.6) {
            findings.add(baseRecordFinding(record)
                    .code("EXCESO_HORAS_VS_META")
                    .category(AnomalyCategory.INCOHERENCIA_PRODUCCION)
                    .severity(AnomalySeverity.MEDIA)
                    .title("Horas trabajadas muy superiores a la meta")
                    .detail(String.format("Trabajó %.2f h para una meta equivalente a %.2f h.", workedHours, metaHours))
                    .metricValue(String.format("%.2f h / %.2f h", workedHours, metaHours))
                    .recommendedAction("Consultar con Campo si hubo reprocesos o dificultad en obra.")
                    .build());
        } else if (assignment.getHoraMetaCompletada() != null && workedHours < metaHours * 0.4) {
            findings.add(baseRecordFinding(record)
                    .code("META_RAPIDA_ATIPICA")
                    .category(AnomalyCategory.INCOHERENCIA_PRODUCCION)
                    .severity(AnomalySeverity.BAJA)
                    .title("Meta completada en menos del 40% del tiempo estimado")
                    .detail(String.format("Completó meta de %.2f h equivalentes en %.2f h.", metaHours, workedHours))
                    .metricValue(String.format("%.2f h / %.2f h", workedHours, metaHours))
                    .recommendedAction("Verificar si el avance físico registrado corresponde a la jornada.")
                    .build());
        }
    }

    private Map<String, List<RegistroDiario>> groupRepeatedSchedules(List<RegistroDiario> records) {
        Map<String, List<RegistroDiario>> groups = new HashMap<>();
        for (RegistroDiario record : records) {
            Empleado employee = record.getEmpleadoEfectivo();
            if (employee == null || record.getHoraInicio() == null || record.getHoraFin() == null) {
                continue;
            }
            String key = employee.getIdEmpleado() + "|"
                    + record.getHoraInicio().format(TIME_HM) + "|"
                    + record.getHoraFin().format(TIME_HM);
            groups.computeIfAbsent(key, k -> new ArrayList<>()).add(record);
        }
        return groups;
    }

    private void evaluateRepeatedSchedules(Map<String, List<RegistroDiario>> groups, List<AnomalyFindingDto> findings) {
        for (List<RegistroDiario> group : groups.values()) {
            if (group.size() < 3) {
                continue;
            }
            // Se marca cada registro involucrado para que Campo vea la alerta directamente en la fila
            for (RegistroDiario record : group) {
                findings.add(baseRecordFinding(record)
                        .code("HORARIO_REPETITIVO")
                        .category(AnomalyCategory.MARCACION_REPETITIVA)
                        .severity(AnomalySeverity.MEDIA)
                        .title("Patrón de marcación idéntica repetitiva")
                        .detail(String.format("Se repite exactamente %s - %s en %d días del periodo.",
                                record.getHoraInicio().format(TIME_HM),
                                record.getHoraFin().format(TIME_HM),
                                group.size()))
                        .metricValue(group.size() + " días iguales")
                        .recommendedAction("Verificar que las marcaciones correspondan a lectura real en garita.")
                        .build());
            }
        }
    }

    private void evaluateOvertimeSpike(
            Planilla payroll,
            DoubleSummaryStats extraStats,
            double extraP90,
            List<AnomalyFindingDto> findings) {

        double extraHours = payroll.getTotalHorasExtra() != null ? payroll.getTotalHorasExtra().doubleValue() : 0.0;
        if (extraHours <= 0) {
            return;
        }

        double zScore = extraStats.stdDev > 0.25 && extraStats.count >= 4
                ? (extraHours - extraStats.mean) / extraStats.stdDev
                : 0.0;

        if (extraHours > 15.0 || (extraStats.count >= 4 && zScore >= 2.0)) {
            findings.add(basePayrollFinding(payroll)
                    .code("PICO_HORAS_EXTRA_ALTO")
                    .category(AnomalyCategory.PICO_HORAS_EXTRA)
                    .severity(AnomalySeverity.ALTA)
                    .title("Pico crítico de horas extra semanales")
                    .detail(String.format("Acumula %.2f h extra en la semana (promedio equipo: %.2f h, P90: %.2f h).",
                            extraHours, extraStats.mean, extraP90))
                    .metricValue(String.format("%.2f h extra", extraHours))
                    .zScore(round2(zScore))
                    .recommendedAction("Auditar detalle diario de horas extra antes de marcar como PAGADA.")
                    .build());
        } else if (extraHours >= extraP90 && extraHours > 8.0) {
            findings.add(basePayrollFinding(payroll)
                    .code("PICO_HORAS_EXTRA_P90")
                    .category(AnomalyCategory.PICO_HORAS_EXTRA)
                    .severity(AnomalySeverity.MEDIA)
                    .title("Horas extra por encima del percentil 90")
                    .detail(String.format("Registra %.2f h extra semanales (P90 del periodo: %.2f h).",
                            extraHours, extraP90))
                    .metricValue(String.format("%.2f h extra", extraHours))
                    .zScore(round2(zScore))
                    .recommendedAction("Validar con Campo si las horas adicionales estuvieron programadas.")
                    .build());
        }
    }

    private void evaluateDiscountAnomaly(
            Planilla payroll,
            DoubleSummaryStats discountStats,
            List<AnomalyFindingDto> findings) {

        double totalDiscounts = sumDiscounts(payroll);
        if (totalDiscounts <= 0) {
            return;
        }

        double netPay = payroll.getTotalPago() != null ? payroll.getTotalPago().doubleValue() : 0.0;
        double grossApprox = netPay + totalDiscounts;
        double ratio = grossApprox > 0 ? totalDiscounts / grossApprox : 0.0;
        double zScore = discountStats.stdDev > 1.0 && discountStats.count >= 4
                ? (totalDiscounts - discountStats.mean) / discountStats.stdDev
                : 0.0;

        if (ratio >= 0.30 || (discountStats.count >= 4 && zScore >= 2.0)) {
            findings.add(basePayrollFinding(payroll)
                    .code("DESCUENTO_CRITICO")
                    .category(AnomalyCategory.DESCUENTO_ANOMALO)
                    .severity(AnomalySeverity.ALTA)
                    .title("Descuento elevado respecto al ingreso semanal")
                    .detail(String.format("Descuentos por S/ %.2f representan el %.0f%% del bruto estimado.",
                            totalDiscounts, ratio * 100))
                    .metricValue(String.format("S/ %.2f (%.0f%%)", totalDiscounts, ratio * 100))
                    .zScore(round2(zScore))
                    .recommendedAction("Confirmar sustento documental de los descuentos aplicados.")
                    .build());
        } else if (ratio >= 0.20) {
            findings.add(basePayrollFinding(payroll)
                    .code("DESCUENTO_MODERADO")
                    .category(AnomalyCategory.DESCUENTO_ANOMALO)
                    .severity(AnomalySeverity.MEDIA)
                    .title("Descuento superior al 20% en planilla")
                    .detail(String.format("Descuentos acumulados de S/ %.2f (%.0f%% del bruto).",
                            totalDiscounts, ratio * 100))
                    .metricValue(String.format("S/ %.2f (%.0f%%)", totalDiscounts, ratio * 100))
                    .zScore(round2(zScore))
                    .recommendedAction("Revisar motivo de los ajustes antes del cierre semanal.")
                    .build());
        }
    }

    private double sumDiscounts(Planilla payroll) {
        if (payroll.getAjustes() == null || payroll.getAjustes().isEmpty()) {
            return 0.0;
        }
        return payroll.getAjustes().stream()
                .filter(a -> a.getTipo() == TipoAjuste.DESCUENTO && a.getMonto() != null)
                .map(AjustePlanilla::getMonto)
                .mapToDouble(BigDecimal::doubleValue)
                .sum();
    }

    private AnomalyFindingDto.AnomalyFindingDtoBuilder baseRecordFinding(RegistroDiario record) {
        Empleado employee = record.getEmpleadoEfectivo();
        return AnomalyFindingDto.builder()
                .targetType("REGISTRO")
                .targetId(record.getIdRegistro())
                .employeeId(employee != null ? employee.getIdEmpleado() : null)
                .employeeName(employee != null ? employee.getNombreCompleto() : "Empleado")
                .employeeDni(employee != null ? employee.getDni() : "—")
                .projectName(record.getNombreProyectoEfectivo())
                .date(record.getFechaEfectiva());
    }

    private AnomalyFindingDto.AnomalyFindingDtoBuilder basePayrollFinding(Planilla payroll) {
        Empleado employee = payroll.getEmpleado();
        return AnomalyFindingDto.builder()
                .targetType("PLANILLA")
                .targetId(payroll.getIdPlanilla())
                .employeeId(employee != null ? employee.getIdEmpleado() : null)
                .employeeName(employee != null ? employee.getNombreCompleto() : "Empleado")
                .employeeDni(employee != null ? employee.getDni() : "—")
                .projectName("Planilla Semanal")
                .date(payroll.getFechaInicio());
    }

    private DoubleSummaryStats computeStats(List<Double> values) {
        if (values == null || values.isEmpty()) {
            return new DoubleSummaryStats(0, 0.0, 0.0);
        }
        int n = values.size();
        double mean = values.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        double variance = values.stream()
                .mapToDouble(v -> Math.pow(v - mean, 2))
                .average()
                .orElse(0.0);
        return new DoubleSummaryStats(n, mean, Math.sqrt(variance));
    }

    private double computePercentile(List<Double> values, double percentile) {
        if (values == null || values.isEmpty()) {
            return 0.0;
        }
        List<Double> sorted = new ArrayList<>(values);
        Collections.sort(sorted);
        int index = (int) Math.ceil(percentile * sorted.size()) - 1;
        index = Math.max(0, Math.min(index, sorted.size() - 1));
        return sorted.get(index);
    }

    private int severityWeight(AnomalySeverity severity) {
        if (severity == AnomalySeverity.ALTA) return 0;
        if (severity == AnomalySeverity.MEDIA) return 1;
        return 2;
    }

    private Double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private record DoubleSummaryStats(int count, double mean, double stdDev) {}
}
