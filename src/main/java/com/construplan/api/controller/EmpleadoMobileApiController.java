package com.construplan.api.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.construplan.api.dto.EmployeeQrDto;
import com.construplan.empleado.model.entity.Empleado;
import com.construplan.empleado.service.EmpleadoService;
import com.construplan.portero.service.QrCodeService;

import lombok.RequiredArgsConstructor;

/**
 * Permite que un empleado autenticado obtenga su payload QR desde la app iOS para mostrarlo en portería.
 */
@RestController
@RequestMapping("/api/v1/empleado")
@RequiredArgsConstructor
public class EmpleadoMobileApiController {

    private final EmpleadoService empleadoService;
    private final QrCodeService qrCodeService;

    @GetMapping("/qr")
    public ResponseEntity<EmployeeQrDto> getMyQr(Authentication authentication) {
        Empleado employee = empleadoService.buscarPorUsername(authentication.getName());
        employee = qrCodeService.ensureEmployeeQrCode(employee);

        return ResponseEntity.ok(EmployeeQrDto.builder()
                .employeeId(employee.getIdEmpleado())
                .fullName(employee.getNombreCompleto())
                .dni(employee.getDni())
                .category(employee.getCategoria() != null ? employee.getCategoria().name() : null)
                .qrToken(employee.getCodigoQr())
                .qrPayload(employee.getQrPayload())
                .build());
    }
}
