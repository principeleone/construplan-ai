package com.construplan.portero.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.construplan.admin.model.entity.Proyecto;
import com.construplan.admin.model.entity.Usuario;
import com.construplan.admin.repository.UsuarioRepository;
import com.construplan.admin.service.SystemConfigurationService;
import com.construplan.campo.model.entity.AsignacionTarea;
import com.construplan.campo.model.entity.Meta;
import com.construplan.campo.model.entity.Tarea;
import com.construplan.campo.repository.AsignacionTareaRepository;
import com.construplan.empleado.model.entity.Categoria;
import com.construplan.empleado.model.entity.Empleado;
import com.construplan.empleado.model.entity.EstadoRegistro;
import com.construplan.empleado.model.entity.RegistroDiario;
import com.construplan.empleado.repository.EmpleadoRepository;
import com.construplan.empleado.repository.RegistroDiarioRepository;
import com.construplan.model.entity.Rol;
import com.construplan.portero.exception.GateAccessException;
import com.construplan.portero.model.dto.GateScanRequest;
import com.construplan.portero.model.dto.GateScanResponse;

@ExtendWith(MockitoExtension.class)
class GateAccessServiceTest {

    @Mock
    private EmpleadoRepository empleadoRepository;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private AsignacionTareaRepository asignacionTareaRepository;
    @Mock
    private RegistroDiarioRepository registroDiarioRepository;
    @Mock
    private SystemConfigurationService systemConfigurationService;
    @Mock
    private FieldAlertService fieldAlertService;

    private QrCodeService qrCodeService;
    private GateAccessService gateAccessService;

    private Empleado activeEmployee;
    private Usuario porterUser;

    @BeforeEach
    void setUp() {
        qrCodeService = new QrCodeService(empleadoRepository);
        gateAccessService = new GateAccessService(
                empleadoRepository,
                usuarioRepository,
                asignacionTareaRepository,
                registroDiarioRepository,
                systemConfigurationService,
                qrCodeService,
                fieldAlertService);

        activeEmployee = Empleado.builder()
                .idEmpleado(15)
                .nombres("Carlos")
                .apellidos("Mendoza")
                .dni("45678912")
                .categoria(Categoria.OPERARIO)
                .codigoQr("token-uuid-15")
                .activo(true)
                .build();

        porterUser = Usuario.builder()
                .id(3)
                .username("portero1")
                .rol(Rol.PORTERO)
                .activo(true)
                .build();
    }

    @Test
    void registersEntryWithAssignedTaskWithoutAlert() {
        Proyecto project = Proyecto.builder().idProyecto(1).nombre("Edificio Central").build();
        Tarea task = Tarea.builder().idTarea(2).nombre("Encofrado").unidadMedida("m2").build();
        Meta meta = Meta.builder().idMeta(4).tarea(task).horasEquivalentes(BigDecimal.valueOf(8)).build();
        AsignacionTarea assignment = AsignacionTarea.builder()
                .idAsignacion(50)
                .empleado(activeEmployee)
                .proyecto(project)
                .meta(meta)
                .fecha(LocalDate.now())
                .build();

        when(empleadoRepository.findByCodigoQr("token-uuid-15")).thenReturn(Optional.of(activeEmployee));
        when(usuarioRepository.findByUsername("portero1")).thenReturn(Optional.of(porterUser));
        when(asignacionTareaRepository.findByEmpleadoAndFechaRange(eq(15), any(), any())).thenReturn(List.of(assignment));
        when(registroDiarioRepository.findByEmpleadoIdAndFecha(eq(15), any())).thenReturn(Optional.empty());
        when(registroDiarioRepository.save(any(RegistroDiario.class))).thenAnswer(inv -> {
            RegistroDiario r = inv.getArgument(0);
            r.setIdRegistro(101);
            return r;
        });

        GateScanResponse response = gateAccessService.processScan(
                GateScanRequest.builder().qrCode("CP2:token-uuid-15").mode("AUTO").source("QR_PORTERO").build(),
                "portero1");

        assertTrue(response.isSuccess());
        assertEquals("ENTRADA", response.getAction());
        assertTrue(response.isHasAssignedTask());
        assertFalse(response.isAlertSentToFieldEngineer());
        assertNull(response.getWarningMessage());
        assertEquals("Edificio Central", response.getProjectName());
        assertEquals("Encofrado", response.getTaskName());
        verify(fieldAlertService, never()).createMissingTaskAlert(any(), any(), any(), any());
    }

    @Test
    void registersEntryWithoutTaskAndNotifiesFieldEngineerAndMonitorMessage() {
        when(empleadoRepository.findByCodigoQr("token-uuid-15")).thenReturn(Optional.of(activeEmployee));
        when(usuarioRepository.findByUsername("portero1")).thenReturn(Optional.of(porterUser));
        when(asignacionTareaRepository.findByEmpleadoAndFechaRange(eq(15), any(), any())).thenReturn(List.of());
        when(registroDiarioRepository.findByEmpleadoIdAndFecha(eq(15), any())).thenReturn(Optional.empty());
        when(registroDiarioRepository.save(any(RegistroDiario.class))).thenAnswer(inv -> {
            RegistroDiario r = inv.getArgument(0);
            r.setIdRegistro(202);
            return r;
        });
        when(fieldAlertService.createMissingTaskAlert(eq(activeEmployee), any(), eq(porterUser), any())).thenReturn(true);

        GateScanResponse response = gateAccessService.processScan(
                GateScanRequest.builder().qrCode("CP2:token-uuid-15").mode("AUTO").source("IOS_QR").build(),
                "portero1");

        assertTrue(response.isSuccess());
        assertEquals("ENTRADA", response.getAction());
        assertFalse(response.isHasAssignedTask());
        assertTrue(response.isAlertSentToFieldEngineer());
        assertNotNull(response.getWarningMessage());
        assertTrue(response.getWarningMessage().contains("acércate a tu MONITOR a cargo para que se te asigne tu tarea"));

        ArgumentCaptor<RegistroDiario> captor = ArgumentCaptor.forClass(RegistroDiario.class);
        verify(registroDiarioRepository).save(captor.capture());
        assertNull(captor.getValue().getAsignacion());
        assertEquals(activeEmployee, captor.getValue().getEmpleado());
        assertEquals(LocalDate.now(), captor.getValue().getFecha());
        assertEquals("IOS_QR", captor.getValue().getMetodoRegistro());
        verify(fieldAlertService).createMissingTaskAlert(eq(activeEmployee), any(), eq(porterUser), any());
    }

    @Test
    void rejectsImmediateSecondScanWithinCooldown() {
        RegistroDiario justEntered = RegistroDiario.builder()
                .idRegistro(303)
                .empleado(activeEmployee)
                .fecha(LocalDate.now())
                .horaInicio(LocalTime.now().minusSeconds(10))
                .estado(EstadoRegistro.PENDIENTE)
                .build();

        when(empleadoRepository.findByCodigoQr("token-uuid-15")).thenReturn(Optional.of(activeEmployee));
        when(usuarioRepository.findByUsername("portero1")).thenReturn(Optional.of(porterUser));
        when(asignacionTareaRepository.findByEmpleadoAndFechaRange(eq(15), any(), any())).thenReturn(List.of());
        when(registroDiarioRepository.findByEmpleadoIdAndFecha(eq(15), any())).thenReturn(Optional.of(justEntered));

        GateAccessException ex = assertThrows(GateAccessException.class, () -> gateAccessService.processScan(
                GateScanRequest.builder().qrCode("CP2:token-uuid-15").mode("AUTO").build(),
                "portero1"));

        assertEquals("DEBOUNCE_ACTIVE", ex.getErrorCode());
        verify(registroDiarioRepository, never()).save(any());
    }

    @Test
    void registersExitAndCalculatesBaseAndExtraHours() {
        RegistroDiario activeShift = RegistroDiario.builder()
                .idRegistro(404)
                .empleado(activeEmployee)
                .fecha(LocalDate.now())
                .horaInicio(LocalTime.now().minusHours(10))
                .estado(EstadoRegistro.PENDIENTE)
                .build();

        when(empleadoRepository.findByDni("45678912")).thenReturn(Optional.of(activeEmployee));
        when(usuarioRepository.findByUsername("portero1")).thenReturn(Optional.of(porterUser));
        when(asignacionTareaRepository.findByEmpleadoAndFechaRange(eq(15), any(), any())).thenReturn(List.of());
        when(registroDiarioRepository.findByEmpleadoIdAndFecha(eq(15), any())).thenReturn(Optional.of(activeShift));
        when(systemConfigurationService.getJornadaEstandar()).thenReturn(BigDecimal.valueOf(8.5));
        when(registroDiarioRepository.save(any(RegistroDiario.class))).thenAnswer(inv -> inv.getArgument(0));

        GateScanResponse response = gateAccessService.processScan(
                GateScanRequest.builder().dni("45678912").mode("AUTO").build(),
                "portero1");

        assertTrue(response.isSuccess());
        assertEquals("SALIDA", response.getAction());
        assertEquals(0, BigDecimal.valueOf(8.50).compareTo(response.getBaseHours()));
        assertTrue(response.getExtraHours().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    void rejectsInactiveEmployee() {
        activeEmployee.setActivo(false);
        when(empleadoRepository.findByCodigoQr("token-uuid-15")).thenReturn(Optional.of(activeEmployee));

        GateAccessException ex = assertThrows(GateAccessException.class, () -> gateAccessService.processScan(
                GateScanRequest.builder().qrCode("CP2:token-uuid-15").build(),
                "portero1"));

        assertEquals("EMPLOYEE_INACTIVE", ex.getErrorCode());
    }
}
