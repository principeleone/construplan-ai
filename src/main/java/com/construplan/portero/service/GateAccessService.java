package com.construplan.portero.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.construplan.admin.model.entity.Usuario;
import com.construplan.admin.repository.UsuarioRepository;
import com.construplan.admin.service.SystemConfigurationService;
import com.construplan.campo.model.entity.AsignacionTarea;
import com.construplan.campo.repository.AsignacionTareaRepository;
import com.construplan.empleado.model.entity.Empleado;
import com.construplan.empleado.model.entity.EstadoRegistro;
import com.construplan.empleado.model.entity.RegistroDiario;
import com.construplan.empleado.repository.EmpleadoRepository;
import com.construplan.empleado.repository.RegistroDiarioRepository;
import com.construplan.portero.exception.GateAccessException;
import com.construplan.portero.model.dto.DailyAttendanceItemDto;
import com.construplan.portero.model.dto.GateEmployeeSummaryDto;
import com.construplan.portero.model.dto.GateScanRequest;
import com.construplan.portero.model.dto.GateScanResponse;
import com.construplan.portero.model.dto.TodayAttendanceSummaryDto;

import lombok.RequiredArgsConstructor;

/**
 * Servicio central de control de acceso en portería.
 * Unifica la lógica de entrada/salida por QR y DNI tanto para el escáner web como para la API iOS.
 */
@Service
@RequiredArgsConstructor
public class GateAccessService {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final String ACTION_AUTO = "AUTO";
    private static final String ACTION_ENTRY = "ENTRADA";
    private static final String ACTION_EXIT = "SALIDA";
    private static final String NO_TASK_WARNING =
            "No tienes una tarea asignada para hoy. Por favor, acércate a tu MONITOR a cargo para que se te asigne tu tarea. Se ha enviado un aviso al Ingeniero de Campo.";

    private final EmpleadoRepository empleadoRepository;
    private final UsuarioRepository usuarioRepository;
    private final AsignacionTareaRepository asignacionTareaRepository;
    private final RegistroDiarioRepository registroDiarioRepository;
    private final SystemConfigurationService systemConfigurationService;
    private final QrCodeService qrCodeService;
    private final FieldAlertService fieldAlertService;

    @Value("${construplan.portero.scan-cooldown-seconds:120}")
    private long scanCooldownSeconds = 120L;

    /**
     * Procesa un escaneo QR o ingreso manual por DNI registrando la entrada o salida del día.
     */
    @Transactional
    public GateScanResponse processScan(GateScanRequest request, String porterUsername) {
        if (request == null) {
            throw new GateAccessException("INVALID_REQUEST", HttpStatus.BAD_REQUEST, "Solicitud de escaneo vacía.");
        }

        Empleado employee = resolveEmployee(request);
        if (!employee.isActivo()) {
            throw new GateAccessException(
                    "EMPLOYEE_INACTIVE",
                    HttpStatus.FORBIDDEN,
                    "El empleado " + employee.getNombreCompleto() + " se encuentra inactivo en el sistema.");
        }

        Usuario porter = resolvePorter(porterUsername);
        LocalDate today = LocalDate.now();
        String requestedMode = normalizeMode(request.getMode());
        String registrationMethod = resolveMethod(request);

        Optional<AsignacionTarea> todayAssignment = asignacionTareaRepository
                .findByEmpleadoAndFechaRange(employee.getIdEmpleado(), today, today)
                .stream()
                .findFirst();

        Optional<RegistroDiario> existingRecord = registroDiarioRepository
                .findByEmpleadoIdAndFecha(employee.getIdEmpleado(), today);

        String actionToExecute = resolveAction(requestedMode, existingRecord.orElse(null));

        if (ACTION_ENTRY.equals(actionToExecute)) {
            return registerEntry(employee, todayAssignment.orElse(null), existingRecord.orElse(null), porter, today, registrationMethod);
        }
        return registerExit(employee, todayAssignment.orElse(null), existingRecord.orElse(null), porter, today);
    }

    /**
     * Devuelve el resumen y listado de asistencias del día actual para monitoreo en garita.
     */
    @Transactional(readOnly = true)
    public TodayAttendanceSummaryDto getTodayAttendanceSummary() {
        LocalDate today = LocalDate.now();
        List<RegistroDiario> todayRecords = registroDiarioRepository.findByDateForGate(today);

        long inShift = todayRecords.stream()
                .filter(r -> r.getHoraInicio() != null && r.getHoraFin() == null)
                .count();
        long completed = todayRecords.stream()
                .filter(r -> r.getHoraInicio() != null && r.getHoraFin() != null)
                .count();
        long withoutTask = todayRecords.stream()
                .filter(r -> !r.isTieneAsignacion())
                .count();

        List<DailyAttendanceItemDto> items = todayRecords.stream()
                .map(this::toDailyItemDto)
                .toList();

        return TodayAttendanceSummaryDto.builder()
                .date(today)
                .totalRegistered(todayRecords.size())
                .inShift(inShift)
                .completed(completed)
                .withoutTask(withoutTask)
                .records(items)
                .build();
    }

    private Empleado resolveEmployee(GateScanRequest request) {
        if (request.getQrCode() != null && !request.getQrCode().isBlank()) {
            String token = qrCodeService.extractToken(request.getQrCode());
            return empleadoRepository.findByCodigoQr(token)
                    .orElseThrow(() -> new GateAccessException(
                            "EMPLOYEE_NOT_FOUND",
                            HttpStatus.NOT_FOUND,
                            "Código QR no reconocido. Verifique el fotocheck del trabajador."));
        }

        if (request.getDni() != null && !request.getDni().isBlank()) {
            String dni = request.getDni().trim();
            return empleadoRepository.findByDni(dni)
                    .orElseThrow(() -> new GateAccessException(
                            "EMPLOYEE_NOT_FOUND",
                            HttpStatus.NOT_FOUND,
                            "No existe ningún empleado registrado con el DNI " + dni + "."));
        }

        throw new GateAccessException(
                "INVALID_QR",
                HttpStatus.BAD_REQUEST,
                "Debe escanear un código QR o ingresar el DNI del empleado.");
    }

    private Usuario resolvePorter(String porterUsername) {
        if (porterUsername == null || porterUsername.isBlank()) {
            return null;
        }
        return usuarioRepository.findByUsername(porterUsername).orElse(null);
    }

    private String normalizeMode(String mode) {
        if (mode == null || mode.isBlank()) {
            return ACTION_AUTO;
        }
        String normalized = mode.trim().toUpperCase();
        if (!ACTION_AUTO.equals(normalized) && !ACTION_ENTRY.equals(normalized) && !ACTION_EXIT.equals(normalized)) {
            throw new GateAccessException(
                    "INVALID_MODE",
                    HttpStatus.BAD_REQUEST,
                    "Modo de marcación no válido. Use AUTO, ENTRADA o SALIDA.");
        }
        return normalized;
    }

    private String resolveMethod(GateScanRequest request) {
        if (request.getSource() != null && !request.getSource().isBlank()) {
            return request.getSource().trim().toUpperCase();
        }
        if (request.getDni() != null && !request.getDni().isBlank()
                && (request.getQrCode() == null || request.getQrCode().isBlank())) {
            return "MANUAL_PORTERO";
        }
        return "QR_PORTERO";
    }

    private String resolveAction(String requestedMode, RegistroDiario existingRecord) {
        if (ACTION_ENTRY.equals(requestedMode)) {
            if (existingRecord != null && existingRecord.getHoraInicio() != null) {
                throw new GateAccessException(
                        "ALREADY_COMPLETED",
                        HttpStatus.CONFLICT,
                        "El empleado ya registró su entrada el día de hoy a las " + formatTime(existingRecord.getHoraInicio()) + ".");
            }
            return ACTION_ENTRY;
        }

        if (ACTION_EXIT.equals(requestedMode)) {
            if (existingRecord == null || existingRecord.getHoraInicio() == null) {
                throw new GateAccessException(
                        "NO_ENTRY_FOUND",
                        HttpStatus.BAD_REQUEST,
                        "El empleado no tiene un ingreso registrado hoy. Debe registrar su entrada primero.");
            }
            if (existingRecord.getHoraFin() != null) {
                throw new GateAccessException(
                        "ALREADY_COMPLETED",
                        HttpStatus.CONFLICT,
                        "El empleado ya completó su jornada de hoy (salida a las " + formatTime(existingRecord.getHoraFin()) + ").");
            }
            return ACTION_EXIT;
        }

        // Modo AUTO: decide según el estado actual de la jornada de hoy
        if (existingRecord == null || existingRecord.getHoraInicio() == null) {
            return ACTION_ENTRY;
        }
        if (existingRecord.getHoraFin() == null) {
            return ACTION_EXIT;
        }
        throw new GateAccessException(
                "ALREADY_COMPLETED",
                HttpStatus.CONFLICT,
                "El empleado ya registró entrada (" + formatTime(existingRecord.getHoraInicio())
                        + ") y salida (" + formatTime(existingRecord.getHoraFin()) + ") el día de hoy.");
    }

    private GateScanResponse registerEntry(
            Empleado employee,
            AsignacionTarea assignment,
            RegistroDiario existingRecord,
            Usuario porter,
            LocalDate today,
            String method) {

        LocalTime now = LocalTime.now();

        RegistroDiario record = existingRecord != null
                ? existingRecord
                : RegistroDiario.builder()
                        .estado(EstadoRegistro.PENDIENTE)
                        .build();

        record.setAsignacion(assignment);
        record.setEmpleado(employee);
        record.setFecha(today);
        record.setHoraInicio(now);
        record.setRegistradoPor(porter);
        record.setMetodoRegistro(method);

        RegistroDiario savedRecord = registroDiarioRepository.save(record);

        boolean hasAssignedTask = assignment != null;
        boolean alertSent = false;
        String warningMessage = null;

        if (!hasAssignedTask) {
            // Registra alerta operativa para que Campo asigne tarea cuanto antes
            alertSent = fieldAlertService.createMissingTaskAlert(employee, savedRecord, porter, today);
            warningMessage = NO_TASK_WARNING;
        }

        return GateScanResponse.builder()
                .success(true)
                .action(ACTION_ENTRY)
                .recordId(savedRecord.getIdRegistro())
                .timestamp(formatTime(now))
                .date(today)
                .employee(toEmployeeSummary(employee))
                .hasAssignedTask(hasAssignedTask)
                .projectName(savedRecord.getNombreProyectoEfectivo())
                .taskName(savedRecord.getNombreTareaEfectiva())
                .alertSentToFieldEngineer(alertSent)
                .message("Ingreso registrado correctamente a las " + formatTime(now) + ".")
                .warningMessage(warningMessage)
                .build();
    }

    private GateScanResponse registerExit(
            Empleado employee,
            AsignacionTarea assignment,
            RegistroDiario existingRecord,
            Usuario porter,
            LocalDate today) {

        LocalTime now = LocalTime.now();
        long secondsSinceEntry = Duration.between(existingRecord.getHoraInicio(), now).toSeconds();

        // Evita que un doble escaneo accidental en el lector cierre el turno recién iniciado
        if (secondsSinceEntry >= 0 && secondsSinceEntry < scanCooldownSeconds) {
            throw new GateAccessException(
                    "DEBOUNCE_ACTIVE",
                    HttpStatus.CONFLICT,
                    "El ingreso acaba de ser registrado a las " + formatTime(existingRecord.getHoraInicio())
                            + ". Espere unos minutos antes de marcar salida.");
        }

        if (existingRecord.getAsignacion() == null && assignment != null) {
            existingRecord.setAsignacion(assignment);
        }
        if (existingRecord.getEmpleado() == null) {
            existingRecord.setEmpleado(employee);
        }
        if (existingRecord.getFecha() == null) {
            existingRecord.setFecha(today);
        }
        if (porter != null && existingRecord.getRegistradoPor() == null) {
            existingRecord.setRegistradoPor(porter);
        }

        existingRecord.setHoraFin(now);

        double totalHours = Math.max(0.0, existingRecord.getHorasTrabajadas());
        double standardHours = systemConfigurationService.getJornadaEstandar().doubleValue();
        BigDecimal baseHours = BigDecimal.valueOf(Math.min(totalHours, standardHours)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal extraHours = BigDecimal.valueOf(Math.max(0.0, totalHours - standardHours)).setScale(2, RoundingMode.HALF_UP);

        existingRecord.setHorasBase(baseHours);
        existingRecord.setHorasExtra(extraHours);

        RegistroDiario savedRecord = registroDiarioRepository.save(existingRecord);

        boolean hasAssignedTask = savedRecord.isTieneAsignacion();
        boolean alertSent = false;
        String warningMessage = null;

        if (!hasAssignedTask) {
            alertSent = fieldAlertService.createMissingTaskAlert(employee, savedRecord, porter, today);
            warningMessage = NO_TASK_WARNING;
        }

        return GateScanResponse.builder()
                .success(true)
                .action(ACTION_EXIT)
                .recordId(savedRecord.getIdRegistro())
                .timestamp(formatTime(now))
                .date(today)
                .employee(toEmployeeSummary(employee))
                .hasAssignedTask(hasAssignedTask)
                .projectName(savedRecord.getNombreProyectoEfectivo())
                .taskName(savedRecord.getNombreTareaEfectiva())
                .baseHours(baseHours)
                .extraHours(extraHours)
                .alertSentToFieldEngineer(alertSent)
                .message("Salida registrada correctamente a las " + formatTime(now) + ".")
                .warningMessage(warningMessage)
                .build();
    }

    private GateEmployeeSummaryDto toEmployeeSummary(Empleado employee) {
        return GateEmployeeSummaryDto.builder()
                .id(employee.getIdEmpleado())
                .fullName(employee.getNombreCompleto())
                .dni(employee.getDni())
                .category(employee.getCategoria() != null ? employee.getCategoria().name() : "SIN CATEGORÍA")
                .build();
    }

    private DailyAttendanceItemDto toDailyItemDto(RegistroDiario record) {
        Empleado employee = record.getEmpleadoEfectivo();
        String statusLabel = record.getHoraFin() != null ? "COMPLETADO" : "EN_TURNO";

        return DailyAttendanceItemDto.builder()
                .recordId(record.getIdRegistro())
                .employeeId(employee != null ? employee.getIdEmpleado() : null)
                .employeeName(employee != null ? employee.getNombreCompleto() : "Empleado")
                .dni(employee != null ? employee.getDni() : "—")
                .category(employee != null && employee.getCategoria() != null ? employee.getCategoria().name() : "—")
                .entryTime(formatTime(record.getHoraInicio()))
                .exitTime(formatTime(record.getHoraFin()))
                .baseHours(record.getHorasBase())
                .extraHours(record.getHorasExtra())
                .status(statusLabel)
                .hasAssignedTask(record.isTieneAsignacion())
                .projectName(record.getNombreProyectoEfectivo())
                .taskName(record.getNombreTareaEfectiva())
                .method(record.getMetodoRegistro() != null ? record.getMetodoRegistro() : "WEB")
                .build();
    }

    private String formatTime(LocalTime time) {
        return time != null ? time.format(TIME_FORMATTER) : null;
    }
}
