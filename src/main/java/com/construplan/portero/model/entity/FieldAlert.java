package com.construplan.portero.model.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.construplan.admin.model.entity.Usuario;
import com.construplan.empleado.model.entity.Empleado;
import com.construplan.empleado.model.entity.RegistroDiario;

import jakarta.persistence.*;
import lombok.*;

/**
 * Representa una alerta operativa dirigida al Ingeniero de Campo cuando
 * portería registra la asistencia de un empleado sin tarea asignada para el día.
 */
@Entity
@Table(name = "alerta_campo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FieldAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_alerta")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado employee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_registro", nullable = true)
    private RegistroDiario dailyRecord;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_portero", nullable = true)
    private Usuario reportedBy;

    @Column(name = "fecha", nullable = false)
    private LocalDate date;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "mensaje", length = 300, nullable = false)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", length = 20, nullable = false)
    @Builder.Default
    private FieldAlertStatus status = FieldAlertStatus.PENDIENTE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_atendido_por", nullable = true)
    private Usuario attendedBy;

    @Column(name = "fecha_atencion")
    private LocalDateTime attendedAt;

    @PrePersist
    protected void onCreate() {
        // Asegura marca de tiempo consistente aun cuando se cree fuera de servicio
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.status == null) {
            this.status = FieldAlertStatus.PENDIENTE;
        }
    }
}
