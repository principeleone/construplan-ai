package com.construplan.ia.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.construplan.admin.model.entity.Proyecto;
import com.construplan.admin.service.SystemConfigurationService;
import com.construplan.campo.model.entity.AsignacionTarea;
import com.construplan.empleado.model.entity.Empleado;
import com.construplan.empleado.model.entity.RegistroDiario;
import com.construplan.empleado.repository.RegistroDiarioRepository;
import com.construplan.ia.model.dto.AttendancePatternsDto;
import com.construplan.ia.model.dto.WeeklyPayrollProjectionDto;
import com.construplan.oficina.model.entity.PeriodoPago;
import com.construplan.oficina.model.entity.Planilla;
import com.construplan.oficina.model.entity.Sueldo;
import com.construplan.oficina.repository.PlanillaRepository;
import com.construplan.oficina.repository.SueldoRepository;

@ExtendWith(MockitoExtension.class)
class ForecastAndPatternServiceTest {

    @Mock
    private RegistroDiarioRepository registroDiarioRepository;
    @Mock
    private PlanillaRepository planillaRepository;
    @Mock
    private SueldoRepository sueldoRepository;
    @Mock
    private SystemConfigurationService systemConfigurationService;

    private ForecastAndPatternService service;

    @BeforeEach
    void setUp() {
        service = new ForecastAndPatternService(
                registroDiarioRepository,
                planillaRepository,
                sueldoRepository,
                systemConfigurationService);
    }

    @Test
    void projectsWeeklyPayrollCostFromElapsedWorkDays() {
        // Miércoles (día 3 de la semana Lun-Sáb -> factor de proyección = 6/3 = 2.0)
        LocalDate wednesday = LocalDate.of(2026, 12, 2);
        LocalDate monday = LocalDate.of(2026, 11, 30);

        Empleado emp = Empleado.builder().idEmpleado(1).nombres("Juan").apellidos("Perez").dni("12345678").build();
        Sueldo dailySalary = Sueldo.builder()
                .empleado(emp)
                .periodo(PeriodoPago.DIARIO)
                .sueldo(BigDecimal.valueOf(80)) // S/ 10 por hora para jornada de 8h
                .build();

        RegistroDiario r1 = RegistroDiario.builder()
                .idRegistro(1)
                .empleado(emp)
                .fecha(monday)
                .horasBase(BigDecimal.valueOf(8.0))
                .horasExtra(BigDecimal.ZERO)
                .build();
        RegistroDiario r2 = RegistroDiario.builder()
                .idRegistro(2)
                .empleado(emp)
                .fecha(monday.plusDays(1))
                .horasBase(BigDecimal.valueOf(8.0))
                .horasExtra(BigDecimal.valueOf(2.0))
                .build();

        Planilla pastWeek = Planilla.builder()
                .idPlanilla(10)
                .fechaInicio(monday.minusWeeks(1))
                .totalPago(BigDecimal.valueOf(200))
                .build();

        when(registroDiarioRepository.findAllInDateRangeWithDetails(any(), any())).thenReturn(List.of(r1, r2));
        when(sueldoRepository.findSueldoActivoByEmpleadoAndFecha(eq(1), any())).thenReturn(Optional.of(dailySalary));
        when(systemConfigurationService.getJornadaEstandar()).thenReturn(BigDecimal.valueOf(8));
        when(systemConfigurationService.getMultiplicadorHorasExtras()).thenReturn(BigDecimal.valueOf(1.25));
        when(planillaRepository.findByFechaInicioBetweenWithDetails(any(), any())).thenReturn(List.of(pastWeek));

        WeeklyPayrollProjectionDto projection = service.calculateWeeklyPayrollProjection(wednesday);

        // Acumulado: r1 (80) + r2 (80 + 2*10*1.25 = 105) = 185.00; proyectado x2 = 370.00
        assertEquals(3, projection.getElapsedWorkDays());
        assertEquals(0, BigDecimal.valueOf(185.00).compareTo(projection.getAccumulatedCostToDate()));
        assertEquals(0, BigDecimal.valueOf(370.00).compareTo(projection.getProjectedWeeklyCost()));
        assertEquals(0, BigDecimal.valueOf(200.00).compareTo(projection.getHistoricalWeeklyAverage()));
        assertEquals("POR_ENCIMA", projection.getTrendLabel());
    }

    @Test
    void detectsDayAndProjectAttendancePatterns() {
        LocalDate today = LocalDate.of(2026, 12, 5);
        LocalDate monday = LocalDate.of(2026, 11, 30);
        LocalDate tuesday = LocalDate.of(2026, 12, 1);

        Proyecto project = Proyecto.builder().idProyecto(1).nombre("Torre Sur").build();
        AsignacionTarea assigned = AsignacionTarea.builder()
                .idAsignacion(5)
                .proyecto(project)
                .fecha(tuesday)
                .horaMetaCompletada(LocalTime.of(16, 30))
                .build();

        RegistroDiario mondayUnassigned = RegistroDiario.builder()
                .idRegistro(1)
                .fecha(monday)
                .horaInicio(LocalTime.of(7, 30))
                .horasExtra(BigDecimal.ZERO)
                .build();

        RegistroDiario tuesdayAssigned = RegistroDiario.builder()
                .idRegistro(2)
                .asignacion(assigned)
                .fecha(tuesday)
                .horaInicio(LocalTime.of(7, 30))
                .horaFin(LocalTime.of(19, 0))
                .horasExtra(BigDecimal.valueOf(3.5))
                .build();

        AttendancePatternsDto patterns = service.analyzeAttendancePatterns(
                List.of(mondayUnassigned, tuesdayAssigned),
                today);

        assertEquals(2, patterns.getTotalRecords());
        assertEquals(1, patterns.getTotalWithoutTask());
        assertEquals(1, patterns.getTotalForgottenExits());
        assertTrue(patterns.getPeakOvertimeDay().startsWith("Martes"));
        assertTrue(patterns.getPeakIncidentDay().startsWith("Lunes"));
        assertEquals(2, patterns.getByProject().size());
    }
}
