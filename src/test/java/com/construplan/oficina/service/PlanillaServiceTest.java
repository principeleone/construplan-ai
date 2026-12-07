package com.construplan.oficina.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.construplan.admin.service.SystemConfigurationService;
import com.construplan.campo.model.entity.AsignacionTarea;
import com.construplan.empleado.model.entity.Empleado;
import com.construplan.empleado.model.entity.EstadoRegistro;
import com.construplan.empleado.model.entity.RegistroDiario;
import com.construplan.empleado.repository.EmpleadoRepository;
import com.construplan.empleado.repository.RegistroDiarioRepository;
import com.construplan.oficina.model.entity.AjustePlanilla;
import com.construplan.oficina.model.entity.EstadoPlanilla;
import com.construplan.oficina.model.entity.PeriodoPago;
import com.construplan.oficina.model.entity.Planilla;
import com.construplan.oficina.model.entity.Sueldo;
import com.construplan.oficina.model.entity.TipoAjuste;
import com.construplan.oficina.repository.AjustePlanillaRepository;
import com.construplan.oficina.repository.PlanillaDetalleRepository;
import com.construplan.oficina.repository.PlanillaRepository;
import com.construplan.oficina.repository.SueldoRepository;

@ExtendWith(MockitoExtension.class)
class PlanillaServiceTest {

    @Mock
    private PlanillaRepository planillaRepository;
    @Mock
    private PlanillaDetalleRepository planillaDetalleRepository;
    @Mock
    private AjustePlanillaRepository ajustePlanillaRepository;
    @Mock
    private EmpleadoRepository empleadoRepository;
    @Mock
    private SueldoRepository sueldoRepository;
    @Mock
    private RegistroDiarioRepository registroDiarioRepository;
    @Mock
    private SystemConfigurationService systemConfigurationService;

    @InjectMocks
    private PlanillaService planillaService;

    @Test
    void generatesWeeklyPayrollFromApprovedRecordsAndDynamicConfig() {
        LocalDate monday = LocalDate.of(2026, 11, 30);
        Empleado emp = Empleado.builder().idEmpleado(1).nombres("Pedro").apellidos("Gomez").dni("12345678").build();
        AsignacionTarea assign = AsignacionTarea.builder().idAsignacion(5).empleado(emp).fecha(monday).build();
        RegistroDiario approved = RegistroDiario.builder()
                .idRegistro(10)
                .asignacion(assign)
                .empleado(emp)
                .fecha(monday)
                .horasBase(BigDecimal.valueOf(8.0))
                .horasExtra(BigDecimal.valueOf(2.0))
                .estado(EstadoRegistro.APROBADO)
                .build();

        Sueldo salary = Sueldo.builder()
                .empleado(emp)
                .periodo(PeriodoPago.DIARIO)
                .sueldo(BigDecimal.valueOf(80.00)) // S/ 10/hora para jornada de 8h
                .build();

        when(planillaRepository.existsByEmpleado_IdEmpleadoAndFechaInicioAndFechaFin(1, monday, monday.plusDays(5)))
                .thenReturn(false);
        when(empleadoRepository.findById(1)).thenReturn(Optional.of(emp));
        when(registroDiarioRepository.findAprobadosByEmpleadoAndRango(1, monday, monday.plusDays(5)))
                .thenReturn(List.of(approved));
        when(sueldoRepository.findSueldoActivoByEmpleadoAndFecha(1, monday)).thenReturn(Optional.of(salary));
        when(systemConfigurationService.getJornadaEstandar()).thenReturn(BigDecimal.valueOf(8.0));
        when(systemConfigurationService.getMultiplicadorHorasExtras()).thenReturn(BigDecimal.valueOf(1.25));
        when(planillaRepository.save(any(Planilla.class))).thenAnswer(inv -> inv.getArgument(0));

        Planilla result = planillaService.generateWeeklyPayroll(1, monday);

        // 8h * 10 + 2h * 10 * 1.25 = 80 + 25 = 105.00
        assertEquals(0, BigDecimal.valueOf(8.00).compareTo(result.getTotalHorasBase()));
        assertEquals(0, BigDecimal.valueOf(2.00).compareTo(result.getTotalHorasExtra()));
        assertEquals(0, BigDecimal.valueOf(105.00).compareTo(result.getTotalPago()));
        assertEquals(EstadoPlanilla.GENERADA, result.getEstado());
    }

    @Test
    void blocksAdjustmentWhenPayrollIsAlreadyPaid() {
        Planilla paidPayroll = Planilla.builder()
                .idPlanilla(77)
                .estado(EstadoPlanilla.PAGADA)
                .ajustes(new ArrayList<>())
                .detalles(new ArrayList<>())
                .build();

        when(planillaRepository.findById(eq(77))).thenReturn(Optional.of(paidPayroll));

        assertThrows(IllegalStateException.class, () ->
                planillaService.addAdjustment(77, TipoAjuste.DESCUENTO, BigDecimal.valueOf(50), "Falta"));
    }

    @Test
    void appliesDiscountAdjustmentAndRecalculatesNetTotal() {
        Planilla payroll = Planilla.builder()
                .idPlanilla(88)
                .estado(EstadoPlanilla.GENERADA)
                .totalPago(BigDecimal.valueOf(500.00))
                .detalles(List.of(com.construplan.oficina.model.entity.PlanillaDetalle.builder()
                        .pagoDia(BigDecimal.valueOf(500.00)).build()))
                .ajustes(new ArrayList<>())
                .build();

        when(planillaRepository.findById(88)).thenReturn(Optional.of(payroll));
        when(planillaRepository.save(any(Planilla.class))).thenAnswer(inv -> inv.getArgument(0));
        when(ajustePlanillaRepository.save(any(AjustePlanilla.class))).thenAnswer(inv -> inv.getArgument(0));

        planillaService.addAdjustment(88, TipoAjuste.DESCUENTO, BigDecimal.valueOf(120.00), "Adelanto de material");

        assertEquals(0, BigDecimal.valueOf(380.00).compareTo(payroll.getTotalPago()));
    }
}
