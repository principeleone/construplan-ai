package com.construplan.ia.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.construplan.empleado.model.entity.RegistroDiario;
import com.construplan.empleado.repository.RegistroDiarioRepository;
import com.construplan.ia.model.AnomalySeverity;
import com.construplan.ia.model.dto.AnomalyAuditReportDto;
import com.construplan.ia.model.dto.AnomalyFindingDto;
import com.construplan.ia.model.dto.AttendancePatternsDto;
import com.construplan.ia.model.dto.WeeklyPayrollProjectionDto;
import com.construplan.oficina.model.entity.Planilla;
import com.construplan.oficina.repository.PlanillaRepository;

import lombok.RequiredArgsConstructor;

/**
 * Orquesta la auditoría estadística + generación de resumen explicativo en español
 * para los módulos de Oficina Técnica y Validación de Campo.
 */
@Service
@RequiredArgsConstructor
public class AnomalyAuditService {

    private final RegistroDiarioRepository registroDiarioRepository;
    private final PlanillaRepository planillaRepository;
    private final StatisticalAnomalyDetector detector;
    private final ForecastAndPatternService forecastAndPatternService;
    private final OllamaSummaryService ollamaSummaryService;

    @Transactional(readOnly = true)
    public AnomalyAuditReportDto generateAuditReport(LocalDate startDate, LocalDate endDate, boolean requestAiSummary) {
        LocalDate effectiveEnd = endDate != null ? endDate : LocalDate.now();
        LocalDate effectiveStart = startDate != null ? startDate : effectiveEnd.minusDays(14);
        if (effectiveStart.isAfter(effectiveEnd)) {
            LocalDate swap = effectiveStart;
            effectiveStart = effectiveEnd;
            effectiveEnd = swap;
        }

        List<RegistroDiario> records = registroDiarioRepository.findAllInDateRangeWithDetails(effectiveStart, effectiveEnd);
        List<Planilla> payrolls = planillaRepository.findByFechaInicioBetweenWithDetails(effectiveStart, effectiveEnd);

        LocalDate today = LocalDate.now();
        List<AnomalyFindingDto> findings = new ArrayList<>();
        findings.addAll(detector.detectAttendanceAnomalies(records, today));
        findings.addAll(detector.detectPayrollAnomalies(payrolls));
        List<AnomalyFindingDto> sortedFindings = detector.sortFindings(findings);

        WeeklyPayrollProjectionDto payrollProjection = forecastAndPatternService.calculateWeeklyPayrollProjection(today);
        AttendancePatternsDto attendancePatterns = forecastAndPatternService.analyzeAttendancePatterns(records, today);

        long highCount = sortedFindings.stream().filter(f -> f.getSeverity() == AnomalySeverity.ALTA).count();
        long mediumCount = sortedFindings.stream().filter(f -> f.getSeverity() == AnomalySeverity.MEDIA).count();
        long lowCount = sortedFindings.stream().filter(f -> f.getSeverity() == AnomalySeverity.BAJA).count();

        OllamaSummaryService.SummaryResult summaryResult = ollamaSummaryService.summarizeFindings(
                effectiveStart,
                effectiveEnd,
                records.size(),
                payrolls.size(),
                sortedFindings,
                payrollProjection,
                attendancePatterns,
                requestAiSummary);

        return AnomalyAuditReportDto.builder()
                .startDate(effectiveStart)
                .endDate(effectiveEnd)
                .totalRecordsAnalyzed(records.size())
                .totalPayrollsAnalyzed(payrolls.size())
                .highCount(highCount)
                .mediumCount(mediumCount)
                .lowCount(lowCount)
                .aiGenerated(summaryResult.aiGenerated())
                .aiProvider(summaryResult.provider())
                .executiveSummary(summaryResult.summaryText())
                .findings(sortedFindings)
                .payrollProjection(payrollProjection)
                .attendancePatterns(attendancePatterns)
                .build();
    }

    /**
     * Analiza los registros pendientes de Campo usando los últimos 30 días como base estadística.
     */
    @Transactional(readOnly = true)
    public Map<Integer, List<AnomalyFindingDto>> analyzePendingFieldRecords(List<RegistroDiario> pendingRecords) {
        if (pendingRecords == null || pendingRecords.isEmpty()) {
            return Map.of();
        }

        LocalDate today = LocalDate.now();
        List<RegistroDiario> historical = registroDiarioRepository.findAllInDateRangeWithDetails(today.minusDays(30), today);

        Set<Integer> pendingIds = pendingRecords.stream()
                .map(RegistroDiario::getIdRegistro)
                .collect(Collectors.toSet());

        Map<Integer, RegistroDiario> combined = historical.stream()
                .collect(Collectors.toMap(RegistroDiario::getIdRegistro, r -> r, (a, b) -> a));
        for (RegistroDiario pending : pendingRecords) {
            combined.putIfAbsent(pending.getIdRegistro(), pending);
        }

        List<AnomalyFindingDto> allFindings = detector.detectAttendanceAnomalies(
                new ArrayList<>(combined.values()), today);

        List<AnomalyFindingDto> onlyPendingFindings = allFindings.stream()
                .filter(f -> f.getTargetId() != null && pendingIds.contains(f.getTargetId()))
                .toList();

        return detector.indexByRecordId(onlyPendingFindings);
    }

    /**
     * Evalúa una planilla individual frente a las planillas de su mismo periodo reciente.
     */
    @Transactional(readOnly = true)
    public List<AnomalyFindingDto> analyzeSinglePayroll(Planilla payroll) {
        if (payroll == null || payroll.getFechaInicio() == null) {
            return List.of();
        }
        LocalDate start = payroll.getFechaInicio().minusDays(21);
        LocalDate end = payroll.getFechaInicio().plusDays(7);
        List<Planilla> cohort = planillaRepository.findByFechaInicioBetweenWithDetails(start, end);
        if (cohort.stream().noneMatch(p -> p.getIdPlanilla() == payroll.getIdPlanilla())) {
            cohort = new ArrayList<>(cohort);
            cohort.add(payroll);
        }

        return detector.detectPayrollAnomalies(cohort).stream()
                .filter(f -> Integer.valueOf(payroll.getIdPlanilla()).equals(f.getTargetId()))
                .toList();
    }
}
