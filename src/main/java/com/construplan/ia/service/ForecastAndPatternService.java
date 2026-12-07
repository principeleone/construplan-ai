package com.construplan.ia.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.construplan.admin.service.SystemConfigurationService;
import com.construplan.empleado.model.entity.Empleado;
import com.construplan.empleado.model.entity.RegistroDiario;
import com.construplan.empleado.repository.RegistroDiarioRepository;
import com.construplan.ia.model.dto.AttendanceDayPatternDto;
import com.construplan.ia.model.dto.AttendancePatternsDto;
import com.construplan.ia.model.dto.ProjectPatternDto;
import com.construplan.ia.model.dto.WeeklyPayrollProjectionDto;
import com.construplan.oficina.model.entity.PeriodoPago;
import com.construplan.oficina.model.entity.Planilla;
import com.construplan.oficina.model.entity.Sueldo;
import com.construplan.oficina.repository.PlanillaRepository;
import com.construplan.oficina.repository.SueldoRepository;

import lombok.RequiredArgsConstructor;

/**
 * Calcula proyecciones de costo de planilla semanal y patrones de asistencia
 * por día de la semana y por proyecto usando datos reales del repositorio.
 */
@Service
@RequiredArgsConstructor
public class ForecastAndPatternService {

    private static final int WORK_DAYS_PER_WEEK = 6; // Lunes a Sábado

    private final RegistroDiarioRepository registroDiarioRepository;
    private final PlanillaRepository planillaRepository;
    private final SueldoRepository sueldoRepository;
    private final SystemConfigurationService systemConfigurationService;

    @Transactional(readOnly = true)
    public WeeklyPayrollProjectionDto calculateWeeklyPayrollProjection(LocalDate referenceDate) {
        LocalDate effectiveRef = referenceDate != null ? referenceDate : LocalDate.now();
        LocalDate weekStart = effectiveRef.with(DayOfWeek.MONDAY);
        LocalDate weekEnd = weekStart.plusDays(5);

        int elapsedWorkDays = resolveElapsedWorkDays(effectiveRef, weekStart);

        List<RegistroDiario> currentWeekRecords = registroDiarioRepository
                .findAllInDateRangeWithDetails(weekStart, weekEnd);

        BigDecimal accumulatedBaseHours = BigDecimal.ZERO;
        BigDecimal accumulatedExtraHours = BigDecimal.ZERO;
        BigDecimal accumulatedCost = BigDecimal.ZERO;

        for (RegistroDiario record : currentWeekRecords) {
            BigDecimal baseHours = record.getHorasBase() != null ? record.getHorasBase() : BigDecimal.ZERO;
            BigDecimal extraHours = record.getHorasExtra() != null ? record.getHorasExtra() : BigDecimal.ZERO;
            accumulatedBaseHours = accumulatedBaseHours.add(baseHours);
            accumulatedExtraHours = accumulatedExtraHours.add(extraHours);

            Empleado employee = record.getEmpleadoEfectivo();
            LocalDate recordDate = record.getFechaEfectiva();
            if (employee == null || recordDate == null) {
                continue;
            }

            Optional<Sueldo> salaryOpt = sueldoRepository
                    .findSueldoActivoByEmpleadoAndFecha(employee.getIdEmpleado(), recordDate);
            if (salaryOpt.isEmpty()) {
                continue;
            }

            BigDecimal dailyCost = computeDailyRecordCost(salaryOpt.get(), baseHours, extraHours);
            accumulatedCost = accumulatedCost.add(dailyCost);
        }

        Set<Integer> uniqueEmployees = currentWeekRecords.stream()
                .map(RegistroDiario::getEmpleadoEfectivo)
                .filter(e -> e != null && e.getIdEmpleado() != null)
                .map(Empleado::getIdEmpleado)
                .collect(Collectors.toSet());

        BigDecimal projectionFactor = BigDecimal.valueOf(WORK_DAYS_PER_WEEK)
                .divide(BigDecimal.valueOf(elapsedWorkDays), 4, RoundingMode.HALF_UP);

        BigDecimal projectedWeeklyCost = accumulatedCost.multiply(projectionFactor).setScale(2, RoundingMode.HALF_UP);
        BigDecimal projectedExtraHours = accumulatedExtraHours.multiply(projectionFactor).setScale(2, RoundingMode.HALF_UP);

        BigDecimal historicalAvg = computeHistoricalWeeklyAverage(weekStart);

        double variationPct = 0.0;
        String trendLabel = "EN_RANGO";
        if (historicalAvg.compareTo(BigDecimal.ZERO) > 0) {
            variationPct = projectedWeeklyCost.subtract(historicalAvg)
                    .divide(historicalAvg, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .doubleValue();
            variationPct = Math.round(variationPct * 10.0) / 10.0;
            if (variationPct >= 10.0) {
                trendLabel = "POR_ENCIMA";
            } else if (variationPct <= -10.0) {
                trendLabel = "POR_DEBAJO";
            }
        }

        return WeeklyPayrollProjectionDto.builder()
                .weekStart(weekStart)
                .weekEnd(weekEnd)
                .elapsedWorkDays(elapsedWorkDays)
                .totalWorkDays(WORK_DAYS_PER_WEEK)
                .activeEmployeesWithRecords(uniqueEmployees.size())
                .accumulatedBaseHours(accumulatedBaseHours.setScale(2, RoundingMode.HALF_UP))
                .accumulatedExtraHours(accumulatedExtraHours.setScale(2, RoundingMode.HALF_UP))
                .projectedExtraHours(projectedExtraHours)
                .accumulatedCostToDate(accumulatedCost.setScale(2, RoundingMode.HALF_UP))
                .projectedWeeklyCost(projectedWeeklyCost)
                .historicalWeeklyAverage(historicalAvg)
                .variationPercentage(variationPct)
                .trendLabel(trendLabel)
                .build();
    }

    public AttendancePatternsDto analyzeAttendancePatterns(List<RegistroDiario> records, LocalDate referenceToday) {
        if (records == null || records.isEmpty()) {
            return AttendancePatternsDto.builder()
                    .totalRecords(0)
                    .totalWithoutTask(0)
                    .totalForgottenExits(0)
                    .peakOvertimeDay("—")
                    .peakIncidentDay("—")
                    .byDayOfWeek(List.of())
                    .byProject(List.of())
                    .build();
        }

        Map<DayOfWeek, List<RegistroDiario>> groupedByDay = new LinkedHashMap<>();
        for (DayOfWeek day : DayOfWeek.values()) {
            groupedByDay.put(day, new ArrayList<>());
        }

        Map<String, List<RegistroDiario>> groupedByProject = new LinkedHashMap<>();
        int totalWithoutTask = 0;
        int totalForgottenExits = 0;

        for (RegistroDiario record : records) {
            LocalDate date = record.getFechaEfectiva();
            if (date != null) {
                groupedByDay.get(date.getDayOfWeek()).add(record);
            }
            groupedByProject.computeIfAbsent(record.getNombreProyectoEfectivo(), k -> new ArrayList<>()).add(record);

            if (!record.isTieneAsignacion()) {
                totalWithoutTask++;
            }
            if (isForgottenExit(record, referenceToday)) {
                totalForgottenExits++;
            }
        }

        List<AttendanceDayPatternDto> dayPatterns = new ArrayList<>();
        for (Map.Entry<DayOfWeek, List<RegistroDiario>> entry : groupedByDay.entrySet()) {
            List<RegistroDiario> dayRecords = entry.getValue();
            if (dayRecords.isEmpty()) {
                continue;
            }
            int forgotten = (int) dayRecords.stream().filter(r -> isForgottenExit(r, referenceToday)).count();
            int withoutTask = (int) dayRecords.stream().filter(r -> !r.isTieneAsignacion()).count();
            double extra = round2(dayRecords.stream()
                    .mapToDouble(r -> r.getHorasExtra() != null ? r.getHorasExtra().doubleValue() : 0.0)
                    .sum());

            dayPatterns.add(AttendanceDayPatternDto.builder()
                    .dayName(translateDayName(entry.getKey()))
                    .totalRecords(dayRecords.size())
                    .forgottenExits(forgotten)
                    .withoutTaskCount(withoutTask)
                    .overtimeHours(extra)
                    .build());
        }

        String peakOvertimeDay = dayPatterns.stream()
                .filter(d -> d.getOvertimeHours() > 0)
                .max(Comparator.comparingDouble(AttendanceDayPatternDto::getOvertimeHours))
                .map(d -> d.getDayName() + " (" + d.getOvertimeHours() + " h)")
                .orElse("Sin horas extra");

        String peakIncidentDay = dayPatterns.stream()
                .filter(d -> d.getForgottenExits() + d.getWithoutTaskCount() > 0)
                .max(Comparator.comparingInt(d -> d.getForgottenExits() + d.getWithoutTaskCount()))
                .map(d -> d.getDayName() + " (" + (d.getForgottenExits() + d.getWithoutTaskCount()) + " incidencias)")
                .orElse("Sin incidencias");

        List<ProjectPatternDto> projectPatterns = groupedByProject.entrySet().stream()
                .map(entry -> {
                    List<RegistroDiario> list = entry.getValue();
                    double extra = round2(list.stream()
                            .mapToDouble(r -> r.getHorasExtra() != null ? r.getHorasExtra().doubleValue() : 0.0)
                            .sum());
                    int withoutTask = (int) list.stream().filter(r -> !r.isTieneAsignacion()).count();
                    int assignedCount = (int) list.stream().filter(RegistroDiario::isTieneAsignacion).count();
                    int completedGoals = (int) list.stream()
                            .filter(r -> r.getAsignacion() != null && r.getAsignacion().getHoraMetaCompletada() != null)
                            .count();
                    double rate = assignedCount > 0 ? round2(completedGoals * 100.0 / assignedCount) : 0.0;

                    return ProjectPatternDto.builder()
                            .projectName(entry.getKey())
                            .totalRecords(list.size())
                            .overtimeHours(extra)
                            .withoutTaskCount(withoutTask)
                            .completedGoals(completedGoals)
                            .goalCompletionRate(rate)
                            .build();
                })
                .sorted(Comparator.comparingInt(ProjectPatternDto::getTotalRecords).reversed())
                .toList();

        return AttendancePatternsDto.builder()
                .totalRecords(records.size())
                .totalWithoutTask(totalWithoutTask)
                .totalForgottenExits(totalForgottenExits)
                .peakOvertimeDay(peakOvertimeDay)
                .peakIncidentDay(peakIncidentDay)
                .byDayOfWeek(dayPatterns)
                .byProject(projectPatterns)
                .build();
    }

    private BigDecimal computeDailyRecordCost(Sueldo salary, BigDecimal baseHours, BigDecimal extraHours) {
        BigDecimal dailyRate = calculateDailyRate(salary);
        BigDecimal standardHours = systemConfigurationService.getJornadaEstandar();
        BigDecimal hourlyRate = dailyRate.divide(standardHours, 4, RoundingMode.HALF_UP);
        BigDecimal basePay = baseHours.multiply(hourlyRate);
        BigDecimal extraPay = extraHours.multiply(hourlyRate).multiply(systemConfigurationService.getMultiplicadorHorasExtras());
        return basePay.add(extraPay);
    }

    private BigDecimal calculateDailyRate(Sueldo salary) {
        PeriodoPago period = salary.getPeriodo();
        BigDecimal amount = salary.getSueldo();
        if (period == PeriodoPago.SEMANAL) {
            return amount.divide(systemConfigurationService.getDivisorSemanal(), 4, RoundingMode.HALF_UP);
        }
        if (period == PeriodoPago.MENSUAL) {
            return amount.divide(systemConfigurationService.getDivisorMensual(), 4, RoundingMode.HALF_UP);
        }
        return amount;
    }

    private BigDecimal computeHistoricalWeeklyAverage(LocalDate currentWeekStart) {
        List<Planilla> pastPayrolls = planillaRepository.findByFechaInicioBetweenWithDetails(
                currentWeekStart.minusWeeks(4),
                currentWeekStart.minusDays(1));

        if (pastPayrolls.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        Map<LocalDate, BigDecimal> totalByWeek = pastPayrolls.stream()
                .collect(Collectors.groupingBy(
                        Planilla::getFechaInicio,
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                p -> p.getTotalPago() != null ? p.getTotalPago() : BigDecimal.ZERO,
                                BigDecimal::add)));

        BigDecimal sum = totalByWeek.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(totalByWeek.size()), 2, RoundingMode.HALF_UP);
    }

    private int resolveElapsedWorkDays(LocalDate referenceDate, LocalDate weekStart) {
        int raw = (int) (referenceDate.toEpochDay() - weekStart.toEpochDay()) + 1;
        return Math.max(1, Math.min(WORK_DAYS_PER_WEEK, raw));
    }

    private boolean isForgottenExit(RegistroDiario record, LocalDate referenceToday) {
        LocalDate date = record.getFechaEfectiva();
        return record.getHoraInicio() != null
                && record.getHoraFin() == null
                && date != null
                && date.isBefore(referenceToday);
    }

    private String translateDayName(DayOfWeek day) {
        return switch (day) {
            case MONDAY -> "Lunes";
            case TUESDAY -> "Martes";
            case WEDNESDAY -> "Miércoles";
            case THURSDAY -> "Jueves";
            case FRIDAY -> "Viernes";
            case SATURDAY -> "Sábado";
            case SUNDAY -> "Domingo";
        };
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
