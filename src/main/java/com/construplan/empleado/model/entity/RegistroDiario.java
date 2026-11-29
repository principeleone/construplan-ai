package com.construplan.empleado.model.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import com.construplan.admin.model.entity.Usuario;
import com.construplan.campo.model.entity.AsignacionTarea;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "registro_diario")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegistroDiario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_registro")
    private int idRegistro;

    // Nullable para permitir asistencia en portería aun cuando Campo no haya asignado tarea todavía
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_asignacion", nullable = true)
    private AsignacionTarea asignacion;

    // Respaldo directo del empleado y fecha cuando el registro ingresa sin asignación previa
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_empleado", nullable = true)
    private Empleado empleado;

    @Column(name = "fecha")
    private LocalDate fecha;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_registrado_por", nullable = true)
    private Usuario registradoPor;

    @Column(name = "metodo_registro", length = 30)
    private String metodoRegistro;

    @Column(name = "hora_inicio")
    private LocalTime horaInicio;

    @Column(name = "hora_fin")
    private LocalTime horaFin;

    @Column(name = "produccion_real", precision = 10, scale = 2)
    private BigDecimal produccionReal;

    @Column(name = "horas_base", precision = 4, scale = 2)
    private BigDecimal horasBase;

    @Column(name = "horas_extra", precision = 4, scale = 2)
    private BigDecimal horasExtra;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado")
    @Builder.Default
    private EstadoRegistro estado = EstadoRegistro.PENDIENTE;

    // Método de utilidad para calcular las horas trabajadas entre inicio y fin
    public double getHorasTrabajadas() {
        if (horaInicio == null || horaFin == null) {
            return 0.0;
        }
        long duracionMinutos = java.time.Duration.between(horaInicio, horaFin).toMinutes();
        return (double) duracionMinutos / 60.0;
    }

    // Resuelve el empleado de forma segura exista o no una asignación vinculada
    public Empleado getEmpleadoEfectivo() {
        if (asignacion != null && asignacion.getEmpleado() != null) {
            return asignacion.getEmpleado();
        }
        return empleado;
    }

    // Resuelve la fecha efectiva del registro incluso cuando ingresó sin tarea asignada
    public LocalDate getFechaEfectiva() {
        if (asignacion != null && asignacion.getFecha() != null) {
            return asignacion.getFecha();
        }
        return fecha;
    }

    public boolean isTieneAsignacion() {
        return asignacion != null;
    }

    public String getNombreProyectoEfectivo() {
        if (asignacion != null && asignacion.getProyecto() != null) {
            return asignacion.getProyecto().getNombre();
        }
        return "Sin proyecto asignado";
    }

    public String getNombreTareaEfectiva() {
        if (asignacion != null && asignacion.getTarea() != null) {
            return asignacion.getTarea().getNombre();
        }
        return "Sin tarea asignada";
    }
}
