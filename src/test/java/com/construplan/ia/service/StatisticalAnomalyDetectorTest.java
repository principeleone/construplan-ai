package com.construplan.ia.service;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.construplan.admin.model.entity.Proyecto;
import com.construplan.campo.model.entity.AsignacionTarea;
import com.construplan.campo.model.entity.Meta;
import com.construplan.campo.model.entity.Tarea;
import com.construplan.empleado.model.entity.Empleado;
import com.construplan.empleado.model.entity.RegistroDiario;
import com.construplan.ia.model.AnomalyCategory;
import com.construplan.ia.model.AnomalySeverity;
import com.construplan.ia.model.dto.AnomalyFindingDto;
import com.construplan.oficina.model.entity.AjustePlanilla;
import com.construplan.oficina.model.entity.Planilla;
import com.construplan.oficina.model.entity.TipoAjuste;

class StatisticalAnomalyDetectorTest {

    private final StatisticalAnomalyDetector detector = new StatisticalAnomalyDetector();

    @Test
    void detectsForgottenExitExtendedShiftRepetitiveMarksAndProductionMismatch() {
        LocalDate today = LocalDate.of(2026, 11, 28);
        Empleado emp = Empleado.builder().idEmpleado(1).nombres("Ana").apellidos("Torres").dni("12345678").build();
        Proyecto project = Proyecto.builder().idProyecto(1).nombre("Torre A").build();
        Tarea task = Tarea.builder().idTarea(1).nombre("Tarrajeo").unidadMedida("m2").build();
        Meta meta = Meta.builder().idMeta(1).tarea(task).horasEquivalentes(BigDecimal.valueOf(8.0)).build();

        RegistroDiario forgottenExit = RegistroDiario.builder()
                .idRegistro(1)
                .empleado(emp)
                .fecha(today.minusDays(1))
                .horaInicio(LocalTime.of(7, 30))
                .build();

        AsignacionTarea excessAssignment = AsignacionTarea.builder()
                .idAsignacion(10)
                .empleado(emp)
                .proyecto(project)
                .meta(meta)
                .fecha(today.minusDays(2))
                .build();

        RegistroDiario extendedShift = RegistroDiario.builder()
                .idRegistro(2)
                .asignacion(excessAssignment)
                .empleado(emp)
                .fecha(today.minusDays(2))
                .horaInicio(LocalTime.of(7, 0))
                .horaFin(LocalTime.of(21, 30)) // 14.5 horas (>13h y >1.6x meta de 8h)
                .build();

        RegistroDiario rep1 = RegistroDiario.builder().idRegistro(3).empleado(emp).fecha(today.minusDays(3))
                .horaInicio(LocalTime.of(8, 0)).horaFin(LocalTime.of(17, 0)).build();
        RegistroDiario rep2 = RegistroDiario.builder().idRegistro(4).empleado(emp).fecha(today.minusDays(4))
                .horaInicio(LocalTime.of(8, 0)).horaFin(LocalTime.of(17, 0)).build();
        RegistroDiario rep3 = RegistroDiario.builder().idRegistro(5).empleado(emp).fecha(today.minusDays(5))
                .horaInicio(LocalTime.of(8, 0)).horaFin(LocalTime.of(17, 0)).build();

        List<AnomalyFindingDto> findings = detector.detectAttendanceAnomalies(
                List.of(forgottenExit, extendedShift, rep1, rep2, rep3),
                today);

        assertTrue(findings.stream().anyMatch(f -> f.getCategory() == AnomalyCategory.SALIDA_OLVIDADA
                && f.getSeverity() == AnomalySeverity.ALTA));
        assertTrue(findings.stream().anyMatch(f -> f.getCategory() == AnomalyCategory.JORNADA_ATIPICA
                && f.getSeverity() == AnomalySeverity.ALTA));
        assertTrue(findings.stream().anyMatch(f -> f.getCategory() == AnomalyCategory.INCOHERENCIA_PRODUCCION));
        assertEquals(3, findings.stream().filter(f -> f.getCategory() == AnomalyCategory.MARCACION_REPETITIVA).count());
    }

    @Test
    void detectsOvertimeSpikeAndAnomalousDiscountInPayrolls() {
        LocalDate weekStart = LocalDate.of(2026, 11, 23);
        Empleado e1 = Empleado.builder().idEmpleado(1).nombres("Luis").apellidos("Vega").dni("11111111").build();
        Empleado e2 = Empleado.builder().idEmpleado(2).nombres("Mario").apellidos("Diaz").dni("22222222").build();
        Empleado e3 = Empleado.builder().idEmpleado(3).nombres("Rosa").apellidos("Cruz").dni("33333333").build();
        Empleado e4 = Empleado.builder().idEmpleado(4).nombres("Pedro").apellidos("Soto").dni("44444444").build();

        Planilla pNormal1 = Planilla.builder().idPlanilla(1).empleado(e1).fechaInicio(weekStart)
                .totalHorasExtra(BigDecimal.valueOf(2.0)).totalPago(BigDecimal.valueOf(800)).build();
        Planilla pNormal2 = Planilla.builder().idPlanilla(2).empleado(e2).fechaInicio(weekStart)
                .totalHorasExtra(BigDecimal.valueOf(1.5)).totalPago(BigDecimal.valueOf(800)).build();
        Planilla pNormal3 = Planilla.builder().idPlanilla(3).empleado(e3).fechaInicio(weekStart)
                .totalHorasExtra(BigDecimal.valueOf(2.5)).totalPago(BigDecimal.valueOf(800)).build();

        AjustePlanilla bigDiscount = AjustePlanilla.builder()
                .idAjuste(9)
                .tipo(TipoAjuste.DESCUENTO)
                .monto(BigDecimal.valueOf(450))
                .motivo("Daño de herramienta")
                .build();

        Planilla pAnomalous = Planilla.builder()
                .idPlanilla(4)
                .empleado(e4)
                .fechaInicio(weekStart)
                .totalHorasExtra(BigDecimal.valueOf(18.0))
                .totalPago(BigDecimal.valueOf(750))
                .ajustes(List.of(bigDiscount))
                .build();

        List<AnomalyFindingDto> findings = detector.detectPayrollAnomalies(
                List.of(pNormal1, pNormal2, pNormal3, pAnomalous));

        assertTrue(findings.stream().anyMatch(f -> f.getCategory() == AnomalyCategory.PICO_HORAS_EXTRA
                && f.getSeverity() == AnomalySeverity.ALTA
                && Integer.valueOf(4).equals(f.getTargetId())));
        assertTrue(findings.stream().anyMatch(f -> f.getCategory() == AnomalyCategory.DESCUENTO_ANOMALO
                && f.getSeverity() == AnomalySeverity.ALTA
                && Integer.valueOf(4).equals(f.getTargetId())));
    }
}
