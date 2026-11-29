package com.construplan.portero.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.construplan.admin.model.entity.Usuario;
import com.construplan.admin.repository.UsuarioRepository;
import com.construplan.empleado.model.entity.Empleado;
import com.construplan.empleado.model.entity.RegistroDiario;
import com.construplan.portero.model.dto.FieldAlertDto;
import com.construplan.portero.model.entity.FieldAlert;
import com.construplan.portero.model.entity.FieldAlertStatus;
import com.construplan.portero.repository.FieldAlertRepository;

import lombok.RequiredArgsConstructor;

/**
 * Coordina la emisión y atención de alertas hacia el Ingeniero de Campo
 * cuando un trabajador marca asistencia en portería sin tarea asignada.
 */
@Service
@RequiredArgsConstructor
public class FieldAlertService {

    private final FieldAlertRepository fieldAlertRepository;
    private final UsuarioRepository usuarioRepository;

    /**
     * Genera una alerta dirigida al Ingeniero de Campo evitando duplicados pendientes
     * para el mismo empleado en la misma fecha.
     */
    @Transactional
    public boolean createMissingTaskAlert(Empleado employee, RegistroDiario record, Usuario porter, LocalDate date) {
        boolean alreadyExists = fieldAlertRepository.existsByEmployee_IdEmpleadoAndDateAndStatus(
                employee.getIdEmpleado(), date, FieldAlertStatus.PENDIENTE);
        if (alreadyExists) {
            return true;
        }

        String alertMessage = String.format(
                "El empleado %s (DNI: %s) registró su ingreso sin tarea asignada para el %s. Se le mostró el aviso para acercarse a su MONITOR a cargo y recibir asignación.",
                employee.getNombreCompleto(),
                employee.getDni(),
                date);

        FieldAlert alert = FieldAlert.builder()
                .employee(employee)
                .dailyRecord(record)
                .reportedBy(porter)
                .date(date)
                .message(alertMessage)
                .status(FieldAlertStatus.PENDIENTE)
                .build();

        fieldAlertRepository.save(alert);
        return true;
    }

    public List<FieldAlert> getPendingAlerts() {
        return fieldAlertRepository.findByStatusOrderByCreatedAtDesc(FieldAlertStatus.PENDIENTE);
    }

    public List<FieldAlert> getAllAlerts() {
        return fieldAlertRepository.findAllWithDetailsOrderByCreatedAtDesc();
    }

    public long countPendingAlerts() {
        return fieldAlertRepository.countByStatus(FieldAlertStatus.PENDIENTE);
    }

    public List<FieldAlertDto> getPendingAlertDtos() {
        return getPendingAlerts().stream()
                .map(this::toDto)
                .toList();
    }

    /**
     * Marca una alerta específica como atendida por el Ingeniero de Campo o Admin.
     */
    @Transactional
    public FieldAlertDto markAsAttended(int alertId, String username) {
        FieldAlert alert = fieldAlertRepository.findById(alertId)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró la alerta con ID: " + alertId));

        if (alert.getStatus() == FieldAlertStatus.ATENDIDA) {
            return toDto(alert);
        }

        Usuario user = usuarioRepository.findByUsername(username).orElse(null);
        alert.setStatus(FieldAlertStatus.ATENDIDA);
        alert.setAttendedBy(user);
        alert.setAttendedAt(LocalDateTime.now());

        return toDto(fieldAlertRepository.save(alert));
    }

    /**
     * Cierra automáticamente las alertas pendientes cuando Campo registra la asignación del día.
     */
    @Transactional
    public void resolvePendingAlertsForEmployeeAndDate(int employeeId, LocalDate date, Usuario attendedBy) {
        List<FieldAlert> pendingAlerts = fieldAlertRepository
                .findByEmployee_IdEmpleadoAndDateAndStatus(employeeId, date, FieldAlertStatus.PENDIENTE);

        if (pendingAlerts.isEmpty()) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        for (FieldAlert alert : pendingAlerts) {
            alert.setStatus(FieldAlertStatus.ATENDIDA);
            alert.setAttendedBy(attendedBy);
            alert.setAttendedAt(now);
            fieldAlertRepository.save(alert);
        }
    }

    private FieldAlertDto toDto(FieldAlert alert) {
        return FieldAlertDto.builder()
                .id(alert.getId())
                .employeeId(alert.getEmployee().getIdEmpleado())
                .employeeName(alert.getEmployee().getNombreCompleto())
                .employeeDni(alert.getEmployee().getDni())
                .recordId(alert.getDailyRecord() != null ? alert.getDailyRecord().getIdRegistro() : null)
                .date(alert.getDate())
                .createdAt(alert.getCreatedAt())
                .reportedBy(alert.getReportedBy() != null ? alert.getReportedBy().getUsername() : "Sistema")
                .message(alert.getMessage())
                .status(alert.getStatus().name())
                .build();
    }
}
