package com.construplan.campo.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import com.construplan.admin.model.entity.Proyecto;
import com.construplan.admin.model.entity.Usuario;
import com.construplan.admin.repository.ProyectoRepository;
import com.construplan.admin.repository.UsuarioRepository;
import com.construplan.campo.model.entity.AsignacionTarea;
import com.construplan.campo.model.entity.Meta;
import com.construplan.campo.model.entity.Modalidad;
import com.construplan.campo.repository.AsignacionTareaRepository;
import com.construplan.campo.repository.MetaRepository;
import com.construplan.empleado.model.entity.Empleado;
import com.construplan.empleado.model.entity.RegistroDiario;
import com.construplan.empleado.repository.EmpleadoRepository;
import com.construplan.empleado.repository.RegistroDiarioRepository;
import com.construplan.model.entity.Rol;
import com.construplan.portero.service.FieldAlertService;

@ExtendWith(MockitoExtension.class)
class AsignacionTareaReconciliationTest {

    @Mock
    private AsignacionTareaRepository asignacionRepository;
    @Mock
    private EmpleadoRepository empleadoRepository;
    @Mock
    private MetaRepository metaRepository;
    @Mock
    private ProyectoRepository proyectoRepository;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private RegistroDiarioRepository registroDiarioRepository;
    @Mock
    private FieldAlertService fieldAlertService;

    @InjectMocks
    private AsignacionTareaService asignacionTareaService;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void reconcilesUnassignedGateRecordAndResolvesAlertsOnAssignmentCreation() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("campo1", "pass"));

        LocalDate today = LocalDate.now();
        Empleado employee = Empleado.builder().idEmpleado(10).nombres("Luis").apellidos("Quispe").dni("87654321").activo(true).build();
        Meta meta = Meta.builder().idMeta(2).build();
        Proyecto project = Proyecto.builder().idProyecto(3).nombre("Obra Norte").build();
        Usuario fieldUser = Usuario.builder().id(5).username("campo1").rol(Rol.CAMPO).activo(true).build();
        RegistroDiario orphanRecord = RegistroDiario.builder().idRegistro(88).empleado(employee).fecha(today).build();

        when(empleadoRepository.findById(10)).thenReturn(Optional.of(employee));
        when(metaRepository.findById(2)).thenReturn(Optional.of(meta));
        when(proyectoRepository.findById(3)).thenReturn(Optional.of(project));
        when(usuarioRepository.findByUsername("campo1")).thenReturn(Optional.of(fieldUser));
        when(asignacionRepository.save(any(AsignacionTarea.class))).thenAnswer(inv -> {
            AsignacionTarea a = inv.getArgument(0);
            a.setIdAsignacion(999);
            return a;
        });
        when(registroDiarioRepository.findUnassignedByEmployeeAndDate(10, today)).thenReturn(List.of(orphanRecord));

        boolean result = asignacionTareaService.crearAsignacion(10, 2, 3, today, Modalidad.JORNAL);

        assertTrue(result);
        assertNotNull(orphanRecord.getAsignacion());
        assertEquals(999, orphanRecord.getAsignacion().getIdAsignacion());
        verify(registroDiarioRepository).save(orphanRecord);
        verify(fieldAlertService).resolvePendingAlertsForEmployeeAndDate(10, today, fieldUser);
    }
}
